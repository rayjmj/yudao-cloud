package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "经销商 Response VO")
@Data
public class CrmDealerRespVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "经销商编号")
    private String dealerNo;

    @Schema(description = "经销商名称")
    private String name;

    @Schema(description = "级别")
    private Integer level;

    @Schema(description = "上级经销商ID")
    private Long parentId;

    @Schema(description = "授权区域")
    private String regionIds;

    @Schema(description = "联系人")
    private String contactPerson;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "许可证号")
    private String licenseNo;

    @Schema(description = "许可证到期日")
    private LocalDate licenseExpireDate;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
