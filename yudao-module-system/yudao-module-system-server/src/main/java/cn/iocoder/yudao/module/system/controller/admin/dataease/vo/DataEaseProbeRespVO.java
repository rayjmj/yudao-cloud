package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - DataEase API 探测结果")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataEaseProbeRespVO {
    private String url;
    private Integer httpStatus;
    private String responseBody;
    private Boolean success;
    private String hint;
    /** 探测 create 时使用的测试账号 */
    private String account;
}
