package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - DataEase 仪表板列表响应 VO")
@Data
public class DataEaseDashboardListRespVO {

    @Schema(description = "DataEase 是否可用（false 时 list 为空，前端可隐藏选择器，仅支持手动填 path/dvId）")
    private Boolean dataeaseAvailable = true;

    @Schema(description = "仪表板/大屏树形列表，DataEase 不可用时为空")
    private List<DataEaseDashboardItemVO> list = List.of();
}
