package cn.iocoder.yudao.module.system.controller.admin.agreement.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 系统协议分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class AgreementPageReqVO extends PageParam {

    @Schema(description = "协议标题，模糊匹配", example = "软件许可")
    private String title;

    @Schema(description = "协议类型", example = "software_agreement")
    private String type;
}
