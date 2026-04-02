package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 医师培训分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class MarketingTrainingPageReqVO extends PageParam {

    @Schema(description = "培训课程名称")
    private String name;

    @Schema(description = "类型：1-OK镜验配 2-RGP验配 3-护理指导 4-其他")
    private Integer trainingType;

}
