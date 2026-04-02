package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - 样品铺货记录新增/修改 Request VO")
@Data
public class MarketingDemoRecordSaveReqVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "样品库存编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long demoStockId;

    @Schema(description = "医院")
    private Long customerId;

    @Schema(description = "医师")
    private Long doctorId;

    @Schema(description = "铺货/借出日期")
    private LocalDate lendDate;

    @Schema(description = "归还日期")
    private LocalDate returnDate;

    @Schema(description = "状态：0-在用 1-已归还 2-已转采购 3-遗失")
    private Integer status;

}
