package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 人才库分组 Response VO")
@Data
public class HrTalentPoolRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "分组名称")
    private String name;

    @Schema(description = "父级ID")
    private Long parentId;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "描述")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "子分组列表")
    private List<HrTalentPoolRespVO> children;

}
