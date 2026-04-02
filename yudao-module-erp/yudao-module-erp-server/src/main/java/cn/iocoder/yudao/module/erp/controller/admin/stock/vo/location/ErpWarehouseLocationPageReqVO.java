package cn.iocoder.yudao.module.erp.controller.admin.stock.vo.location;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 仓库库位分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpWarehouseLocationPageReqVO extends PageParam {

    @Schema(description = "仓库编号", example = "1")
    private Long warehouseId;

    @Schema(description = "库位编码", example = "WH01")
    private String locationCode;

    @Schema(description = "库位名称", example = "A区")
    private String locationName;

    @Schema(description = "库区编码", example = "A")
    private String areaCode;

    @Schema(description = "温控类型", example = "1")
    private Integer temperature;

    @Schema(description = "开启状态", example = "0")
    @InEnum(CommonStatusEnum.class)
    private Integer status;

}
