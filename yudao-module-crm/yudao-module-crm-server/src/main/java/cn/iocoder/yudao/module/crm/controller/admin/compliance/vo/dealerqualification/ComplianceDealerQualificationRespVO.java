package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 经销商资质 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ComplianceDealerQualificationRespVO {

    @Schema(description = "主键编号", example = "1")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "经销商编号", example = "300")
    private Long dealerId;

    @Schema(description = "经销商名称", example = "某某医疗科技有限公司")
    @ExcelProperty("经销商名称")
    private String dealerName;

    @Schema(description = "资质类型（1-营业执照 2-经营许可证 3-GSP证书）", example = "1")
    @ExcelProperty("资质类型")
    private Integer qualType;

    @Schema(description = "资质编号", example = "91110000123456789X")
    @ExcelProperty("资质编号")
    private String qualNo;

    @Schema(description = "有效期开始日期", example = "2023-01-01")
    @ExcelProperty("有效期开始")
    private LocalDate validFrom;

    @Schema(description = "有效期截止日期", example = "2028-01-01")
    @ExcelProperty("有效期截止")
    private LocalDate validTo;

    @Schema(description = "资质文件地址", example = "https://example.com/license.pdf")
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
