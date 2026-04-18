package cn.iocoder.yudao.module.databi.service.dataset;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetFieldDO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * DataBI 数据集 Service 接口
 *
 * @author DataBI
 */
public interface DatasetService {

    /**
     * 创建数据集
     *
     * @param dataset 数据集信息
     * @return 编号
     */
    Long createDataset(@Valid DatasetDO dataset);

    /**
     * 更新数据集
     *
     * @param dataset 更新信息
     */
    void updateDataset(@Valid DatasetDO dataset);

    /**
     * 删除数据集
     *
     * @param id 编号
     */
    void deleteDataset(Long id);

    /**
     * 获得数据集
     *
     * @param id 编号
     * @return 数据集
     */
    DatasetDO getDataset(Long id);

    /**
     * 获得数据集分页
     *
     * @param pageParam 分页参数
     * @return 数据集分页
     */
    PageResult<DatasetDO> getDatasetPage(PageParam pageParam);

    /**
     * 获得数据集列表
     *
     * @return 数据集列表
     */
    List<DatasetDO> getDatasetList();

    /**
     * 批量保存数据集字段
     *
     * @param datasetId 数据集编号
     * @param fields 字段列表
     */
    void saveFieldsBatch(Long datasetId, List<DatasetFieldDO> fields);

    /**
     * 获得数据集字段列表
     *
     * @param datasetId 数据集编号
     * @return 字段列表
     */
    List<DatasetFieldDO> getFields(Long datasetId);

    /**
     * 预览数据集数据
     *
     * @param datasetId 数据集编号
     * @param params SQL 参数
     * @param limit 最大行数
     * @return 数据行列表
     */
    List<Map<String, Object>> previewData(Long datasetId, Map<String, Object> params, int limit);

    /**
     * 同步数据集字段（解析 SQL/Excel 自动发现字段）
     *
     * @param datasetId 数据集编号
     */
    void syncFields(Long datasetId);

    /**
     * 上传 Excel 文件并返回文件 URL
     *
     * @param file Excel 文件
     * @return 文件 URL
     */
    String uploadExcel(MultipartFile file);

}
