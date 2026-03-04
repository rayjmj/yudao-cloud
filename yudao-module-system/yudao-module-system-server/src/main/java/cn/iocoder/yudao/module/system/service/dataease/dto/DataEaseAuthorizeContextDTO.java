package cn.iocoder.yudao.module.system.service.dataease.dto;

import lombok.Data;

/**
 * DataEase 授权上下文
 */
@Data
public class DataEaseAuthorizeContextDTO {
    private String authorizeUrl;
    private String state;
    private String nonce;
}
