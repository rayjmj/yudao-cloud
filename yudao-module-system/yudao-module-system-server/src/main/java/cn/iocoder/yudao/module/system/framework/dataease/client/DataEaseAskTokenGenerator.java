package cn.iocoder.yudao.module.system.framework.dataease.client;

import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import jakarta.annotation.Resource;
import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * DataEase API 认证 Token 生成器
 * <p>
 * 参考 FIT2CLOUD：使用 accessKey + secretKey 生成 x-de-ask-token（JWT + AES 签名）
 */
@Component
public class DataEaseAskTokenGenerator {

    @Resource
    private DataEaseProperties dataEaseProperties;

    /**
     * 生成 x-de-ask-token 及其辅助 header（accessKey、signature）
     */
    public TokenResult generate() {
        String accessKey = dataEaseProperties.getAccessKey();
        String secretKey = dataEaseProperties.getSecretKey();
        if (accessKey == null || accessKey.isBlank() || secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("DataEase accessKey/secretKey 未配置");
        }
        String signature = aesEncrypt(
                accessKey + "|" + UUID.randomUUID() + "|" + System.currentTimeMillis(),
                secretKey,
                accessKey);
        Algorithm algorithm = Algorithm.HMAC256(secretKey);
        String token = JWT.create()
                .withClaim("accessKey", accessKey)
                .withClaim("signature", signature)
                .sign(algorithm);
        return new TokenResult(token, accessKey, signature);
    }

    private static String aesEncrypt(String src, String secretKey, String iv) {
        try {
            byte[] raw = secretKey.getBytes(StandardCharsets.UTF_8);
            SecretKeySpec secretKeySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(src.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("DataEase signature 生成失败", e);
        }
    }

    public record TokenResult(String token, String accessKey, String signature) {}
}
