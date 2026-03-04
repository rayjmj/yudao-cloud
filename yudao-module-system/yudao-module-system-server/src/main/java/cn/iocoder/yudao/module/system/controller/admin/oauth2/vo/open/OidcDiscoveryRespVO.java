package cn.iocoder.yudao.module.system.controller.admin.oauth2.vo.open;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * OIDC Discovery 响应 VO
 */
@Schema(description = "OIDC Discovery 响应")
@Data
public class OidcDiscoveryRespVO {

    @Schema(description = "issuer", example = "http://localhost:48081/admin-api/system/oauth2")
    private String issuer;

    @JsonProperty("authorization_endpoint")
    @Schema(description = "authorization_endpoint")
    private String authorizationEndpoint;

    @JsonProperty("token_endpoint")
    @Schema(description = "token_endpoint")
    private String tokenEndpoint;

    @JsonProperty("userinfo_endpoint")
    @Schema(description = "userinfo_endpoint")
    private String userinfoEndpoint;

    @JsonProperty("scopes_supported")
    @Schema(description = "scopes_supported")
    private List<String> scopesSupported;

    @JsonProperty("response_types_supported")
    @Schema(description = "response_types_supported")
    private List<String> responseTypesSupported;

    @JsonProperty("grant_types_supported")
    @Schema(description = "grant_types_supported")
    private List<String> grantTypesSupported;

    @JsonProperty("subject_types_supported")
    @Schema(description = "subject_types_supported")
    private List<String> subjectTypesSupported;

    @JsonProperty("id_token_signing_alg_values_supported")
    @Schema(description = "id_token_signing_alg_values_supported")
    private List<String> idTokenSigningAlgValuesSupported;
}
