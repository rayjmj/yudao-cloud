package cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数自定义提示词分页 Request VO")
@Data
public class AqCustomPromptPageReqVO extends PageParam {

    @Schema(description = "数据源编号", example = "1")
    private Long datasourceId;

    @Schema(description = "提示词名称", example = "SQL优化提示")
    private String name;

    @Schema(description = "类型: 0=SQL生成 1=数据分析 2=数据预测", example = "0")
    private Integer type;

    @Schema(description = "状态: 0=启用 1=禁用", example = "0")
    private Integer status;

}
