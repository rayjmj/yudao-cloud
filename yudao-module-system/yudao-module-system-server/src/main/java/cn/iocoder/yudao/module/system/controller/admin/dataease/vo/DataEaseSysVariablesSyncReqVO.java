package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - DataEase 系统变量同步请求 VO")
@Data
public class DataEaseSysVariablesSyncReqVO {

    @Schema(description = "自定义变量列表，为空时使用默认 4 个变量")
    private List<VariableItem> variables;

    @Data
    public static class VariableItem {

        @Schema(description = "变量名", requiredMode = Schema.RequiredMode.REQUIRED, example = "dept_id")
        private String name;

        @Schema(description = "变量类型：text/num/time", example = "num")
        private String type;

        @Schema(description = "默认值", example = "0")
        private String defaultValue;
    }
}
