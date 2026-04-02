package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 注册证 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ComplianceRegistrationCertRespVO {

    @Schema(description = "主键编号", example = "1")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "产品编号", example = "100")
    private Long productId;

    @Schema(description = "产品名称", example = "一次性使用无菌注射器")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "注册证编号", example = "国械注准20231234567")
    @ExcelProperty("注册证编号")
    private String certNo;

    @Schema(description = "注册证名称", example = "一次性使用无菌注射器")
    @ExcelProperty("注册证名称")
    private String certName;

    @Schema(description = "医疗器械分类（1-一类 2-二类 3-三类）", example = "2")
    @ExcelProperty("器械分类")
    private Integer deviceClass;

    @Schema(description = "注册人/备案人", example = "某医疗器械有限公司")
    @ExcelProperty("注册人")
    private String registrant;

    @Schema(description = "生产企业", example = "某制造有限公司")
    @ExcelProperty("生产企业")
    private String manufacturer;

    @Schema(description = "有效期开始日期", example = "2023-01-01")
    @ExcelProperty("有效期开始")
    private LocalDate validFrom;

    @Schema(description = "有效期截止日期", example = "2028-01-01")
    @ExcelProperty("有效期截止")
    private LocalDate validTo;

    @Schema(description = "产品适用范围", example = "适用于临床输液使用")
    @ExcelProperty("适用范围")
    private String scope;

    @Schema(description = "证书文件地址", example = "https://example.com/cert.pdf")
    private String fileUrl;

    @Schema(description = "状态（0-有效 1-即将过期 2-已过期）", example = "0")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
