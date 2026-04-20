package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 报表分享 Response VO")
@Data
public class LreportShareRespVO {

    @Schema(description = "分享ID")
    private Long id;

    @Schema(description = "报表模板ID")
    private Long templateId;

    @Schema(description = "分享 token")
    private String token;

    @Schema(description = "是否有密码")
    private Boolean hasPassword;

    @Schema(description = "过期时间（null=永不过期）")
    private LocalDateTime expireTime;

    @Schema(description = "固定参数")
    private Map<String, Object> fixedParams;

    @Schema(description = "累计访问次数")
    private Integer viewCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "是否已过期")
    private Boolean expired;
}
