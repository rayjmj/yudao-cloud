package cn.iocoder.yudao.module.infra.api.file;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.infra.api.file.dto.RecordingStorageS3ConfigDTO;
import cn.iocoder.yudao.module.infra.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 文件配置 API
 * <p>
 * 供其他模块获取文件存储配置，如会议录制使用 Web 端「文件配置」主配置。
 * </p>
 *
 * @author yudao
 */
@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - 文件配置")
public interface FileConfigApi {

    String PREFIX = ApiConstants.PREFIX + "/file-config";

    /**
     * 获取主配置的 S3 存储配置（用于会议录制等）
     * <p>
     * 当主配置为 S3 类型（阿里云、腾讯云、MinIO 等）时返回配置，否则返回 null。
     * </p>
     *
     * @return S3 配置，主配置非 S3 时 data 为 null
     */
    @GetMapping(PREFIX + "/master-s3-for-recording")
    @Operation(summary = "获取主配置 S3 存储（用于会议录制）")
    CommonResult<RecordingStorageS3ConfigDTO> getMasterS3ConfigForRecording();

}
