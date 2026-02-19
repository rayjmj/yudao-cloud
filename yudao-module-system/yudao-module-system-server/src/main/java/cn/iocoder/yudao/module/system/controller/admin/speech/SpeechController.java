package cn.iocoder.yudao.module.system.controller.admin.speech;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.service.speech.SpeechService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/** 通过 URL 识别请求 */
@Data
class RecognizeByUrlReqVO {
    private String url;
}

/**
 * 管理后台 - 语音转文字（讯飞）
 *
 * @author yudao
 */
@Tag(name = "管理后台 - 语音转文字")
@RestController
@RequestMapping("/system/speech")
@Validated
public class SpeechController {

    @Resource
    private SpeechService speechService;

    @PostMapping("/recognize")
    @Operation(summary = "语音转文字（上传文件）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<SpeechRecognizeRespVO> recognize(@RequestParam("file") MultipartFile file) {
        String text = speechService.recognize(file);
        return success(new SpeechRecognizeRespVO(text != null ? text : ""));
    }

    @PostMapping("/recognize-by-url")
    @Operation(summary = "语音转文字（通过 URL，用于聊天室语音消息）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<SpeechRecognizeRespVO> recognizeByUrl(@Valid @RequestBody RecognizeByUrlReqVO req) {
        String url = req != null ? req.getUrl() : null;
        if (url == null || url.isBlank()) {
            return success(new SpeechRecognizeRespVO(""));
        }
        String text = speechService.recognizeByUrl(url);
        return success(new SpeechRecognizeRespVO(text != null ? text : ""));
    }

    @lombok.Data
    public static class SpeechRecognizeRespVO {
        private final String text;

        public SpeechRecognizeRespVO(String text) {
            this.text = text;
        }
    }
}
