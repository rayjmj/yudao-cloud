package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 学术活动分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class MarketingAcademicEventPageReqVO extends PageParam {

    @Schema(description = "活动名称", example = "2026年全国年会")
    private String name;

    @Schema(description = "类型：1-全国年会 2-区域沙龙 3-科室会 4-手术演示", example = "1")
    private Integer eventType;

    @Schema(description = "状态：0-筹备中 1-进行中 2-已结束 3-已取消", example = "0")
    private Integer status;

}
