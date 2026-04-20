package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 创建报表分享 Request VO")
@Data
public class LreportShareCreateReqVO {

    @Schema(description = "密码（不填=无密码）")
    private String password;

    @Schema(description = "过期时间（不填=永不过期）")
    private LocalDateTime expireTime;

    @Schema(description = "固定参数（后端强制注入，前端不可修改）")
    private Map<String, Object> fixedParams;
}
