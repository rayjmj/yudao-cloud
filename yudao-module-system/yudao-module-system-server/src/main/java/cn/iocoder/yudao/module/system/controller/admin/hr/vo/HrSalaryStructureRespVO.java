package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Schema(description = "薪资结构 Response VO")
@Data
public class HrSalaryStructureRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "结构名称", example = "标准薪资结构")
    private String name;
    @Schema(description = "适用岗位JSON", example = "[1,2,3]")
    private String applyPostIds;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
