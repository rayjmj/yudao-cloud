package cn.iocoder.yudao.module.system.controller.admin.oauth2.vo.open;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * OIDC Userinfo 响应 VO（标准 claims）
 */
@Schema(description = "OIDC Userinfo 响应")
@Data
public class OidcUserinfoRespVO {

    @Schema(description = "sub - 用户唯一标识", example = "1")
    private String sub;

    @JsonProperty("preferred_username")
    @Schema(description = "preferred_username - 用户名", example = "admin")
    private String preferredUsername;

    @Schema(description = "name - 显示名", example = "管理员")
    private String name;

    @Schema(description = "email - 邮箱")
    private String email;
}
