package cn.iocoder.yudao.module.infra.api.file;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.infra.api.file.dto.RecordingStorageS3ConfigDTO;
import cn.iocoder.yudao.module.infra.service.file.FileConfigService;
import cn.iocoder.yudao.module.infra.framework.file.core.client.s3.S3FileClientConfig;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 文件配置 API 实现
 *
 * @author yudao
 */
@RestController
@Validated
public class FileConfigApiImpl implements FileConfigApi {

    @Resource
    private FileConfigService fileConfigService;

    @Override
    public CommonResult<RecordingStorageS3ConfigDTO> getMasterS3ConfigForRecording() {
        Optional<S3FileClientConfig> opt = fileConfigService.getMasterS3Config();
        if (opt.isEmpty()) {
            return success(null);
        }
        S3FileClientConfig s3 = opt.get();
        RecordingStorageS3ConfigDTO dto = new RecordingStorageS3ConfigDTO();
        dto.setAccessKey(s3.getAccessKey());
        dto.setAccessSecret(s3.getAccessSecret());
        dto.setBucket(s3.getBucket());
        dto.setEndpoint(buildEndpoint(s3.getEndpoint()));
        // LiveKit 部分云厂商需要 region，可从 endpoint 推导，如 oss-cn-hangzhou -> cn-hangzhou
        dto.setRegion(deriveRegion(s3.getEndpoint()));
        return success(dto);
    }

    /**
     * 补全 endpoint 协议（与 S3FileClient.buildEndpoint 一致）
     */
    private static String buildEndpoint(String endpoint) {
        if (StrUtil.isEmpty(endpoint)) {
            return "";
        }
        if (HttpUtil.isHttp(endpoint) || HttpUtil.isHttps(endpoint)) {
            return endpoint;
        }
        return "https://" + endpoint;
    }

    /**
     * 从 endpoint 推导 region（阿里云 oss-cn-hangzhou.aliyuncs.com -> cn-hangzhou）
     */
    private static String deriveRegion(String endpoint) {
        if (StrUtil.isEmpty(endpoint)) {
            return "";
        }
        // 阿里云：oss-cn-hangzhou.aliyuncs.com
        if (endpoint.contains("aliyuncs.com")) {
            int start = endpoint.indexOf("oss-");
            if (start >= 0) {
                int end = endpoint.indexOf(".", start);
                if (end > start) {
                    return endpoint.substring(start + 4, end);
                }
            }
        }
        // 腾讯云：cos.ap-shanghai.myqcloud.com
        if (endpoint.contains("myqcloud.com")) {
            int idx = endpoint.indexOf("cos.");
            if (idx >= 0) {
                int end = endpoint.indexOf(".", idx + 4);
                if (end > idx) {
                    return endpoint.substring(idx + 4, end);
                }
            }
        }
        return "";
    }

}
