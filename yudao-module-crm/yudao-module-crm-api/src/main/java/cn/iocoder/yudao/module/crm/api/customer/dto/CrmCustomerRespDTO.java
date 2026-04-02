package cn.iocoder.yudao.module.crm.api.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * CRM 客户 Response DTO — 供其他模块（如 ERP）跨模块引用
 */
@Schema(description = "RPC 服务 - CRM 客户 Response DTO")
@Data
public class CrmCustomerRespDTO {

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "目立康中国")
    private String name;

    @Schema(description = "手机", example = "13800138000")
    private String mobile;

    @Schema(description = "电话", example = "021-88888888")
    private String telephone;

    @Schema(description = "邮箱", example = "contact@menicon.cn")
    private String email;

    @Schema(description = "所在地编号", example = "310100")
    private Integer areaId;

    @Schema(description = "详细地址", example = "上海市浦东新区xx路xx号")
    private String detailAddress;

    @Schema(description = "所属行业", example = "1")
    private Integer industryId;

    @Schema(description = "客户等级", example = "1")
    private Integer level;

    @Schema(description = "客户来源", example = "1")
    private Integer source;

    @Schema(description = "负责人用户编号", example = "1")
    private Long ownerUserId;

    @Schema(description = "成交状态", example = "true")
    private Boolean dealStatus;

    @Schema(description = "备注", example = "重要客户")
    private String remark;

}
