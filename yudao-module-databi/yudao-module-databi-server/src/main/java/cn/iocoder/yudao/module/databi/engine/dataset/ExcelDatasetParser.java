package cn.iocoder.yudao.module.databi.engine.dataset;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.*;

/**
 * DataBI Excel 数据集解析器
 * <p>
 * 使用 EasyExcel 读取 Excel 文件，将数据转换为通用的 List<Map<String, Object>> 格式。
 * 支持从 URL 地址读取文件。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class ExcelDatasetParser {

    /**
     * 解析 Excel 文件，返回全部数据行
     *
     * @param fileUrl Excel 文件 URL 地址
     * @return 数据行列表，每行为 columnName → value 的 Map
     */
    public List<Map<String, Object>> parse(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            throw new IllegalArgumentException("Excel 文件地址不能为空");
        }

        List<Map<String, Object>> result = new ArrayList<>();
        List<String> headers = new ArrayList<>();

        try (InputStream is = openStream(fileUrl)) {
            EasyExcel.read(is, new ReadListener<Map<Integer, String>>() {

                @Override
                public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
                    if (context.readRowHolder().getRowIndex() == 0) {
                        // 第一行作为表头
                        for (int i = 0; i < rowData.size(); i++) {
                            String header = rowData.get(i);
                            headers.add(header != null ? header.trim() : "column_" + i);
                        }
                        return;
                    }

                    // 数据行
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 0; i < headers.size(); i++) {
                        String value = rowData.get(i);
                        row.put(headers.get(i), value);
                    }
                    result.add(row);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    log.info("[DataBI] Excel 解析完成: fileUrl={}, headers={}, rows={}",
                            fileUrl, headers.size(), result.size());
                }
            }).sheet().doRead();

        } catch (Exception e) {
            log.error("[DataBI] Excel 解析失败: fileUrl={}, error={}", fileUrl, e.getMessage(), e);
            throw new RuntimeException("Excel 文件解析失败: " + e.getMessage(), e);
        }

        return result;
    }

    /**
     * 解析 Excel 文件表头字段，自动推断字段类型
     *
     * @param fileUrl Excel 文件 URL 地址
     * @return 字段列表，每项包含 name（字段名）和 type（推断的类型: string/number/date）
     */
    public List<Map<String, String>> parseFields(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            throw new IllegalArgumentException("Excel 文件地址不能为空");
        }

        List<Map<String, String>> fields = new ArrayList<>();
        List<String> headers = new ArrayList<>();
        List<Map<Integer, String>> sampleRows = new ArrayList<>();

        try (InputStream is = openStream(fileUrl)) {
            EasyExcel.read(is, new ReadListener<Map<Integer, String>>() {

                private int rowCount = 0;

                @Override
                public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
                    if (rowCount == 0) {
                        for (int i = 0; i < rowData.size(); i++) {
                            String header = rowData.get(i);
                            headers.add(header != null ? header.trim() : "column_" + i);
                        }
                    } else if (rowCount <= 100) {
                        // 采样前 100 行用于类型推断
                        sampleRows.add(rowData);
                    }
                    rowCount++;
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    // 类型推断
                    for (int i = 0; i < headers.size(); i++) {
                        Map<String, String> field = new LinkedHashMap<>();
                        field.put("name", headers.get(i));
                        field.put("type", inferType(sampleRows, i));
                        fields.add(field);
                    }
                }
            }).sheet().doRead();

        } catch (Exception e) {
            log.error("[DataBI] Excel 字段解析失败: fileUrl={}, error={}", fileUrl, e.getMessage(), e);
            throw new RuntimeException("Excel 文件字段解析失败: " + e.getMessage(), e);
        }

        return fields;
    }

    /**
     * 根据采样数据推断字段类型
     */
    private String inferType(List<Map<Integer, String>> sampleRows, int colIndex) {
        boolean allNumber = true;
        boolean allDate = true;
        int nonNullCount = 0;

        for (Map<Integer, String> row : sampleRows) {
            String value = row.get(colIndex);
            if (value == null || value.isBlank()) {
                continue;
            }
            nonNullCount++;

            // 检查是否为数字
            try {
                Double.parseDouble(value.replace(",", ""));
            } catch (NumberFormatException e) {
                allNumber = false;
            }

            // 简单检查是否像日期格式
            if (!value.matches("\\d{4}[-/]\\d{1,2}[-/]\\d{1,2}.*")) {
                allDate = false;
            }
        }

        if (nonNullCount == 0) {
            return "string";
        }
        if (allNumber) {
            return "number";
        }
        if (allDate) {
            return "date";
        }
        return "string";
    }

    /**
     * 打开文件输入流（支持 http/https URL 和本地文件路径）
     */
    private InputStream openStream(String fileUrl) throws Exception {
        if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://")) {
            URL url = URI.create(fileUrl).toURL();
            return url.openStream();
        }
        // 本地文件
        return java.nio.file.Files.newInputStream(java.nio.file.Path.of(fileUrl));
    }

}
