package cn.iocoder.yudao.module.system.service.speech;

import org.springframework.web.multipart.MultipartFile;

/**
 * 语音转文字服务
 *
 * @author yudao
 */
public interface SpeechService {

    /**
     * 语音识别，将音频转为文字
     *
     * @param file 音频文件（支持 wav、m4a/mp4/aac，m4a 需服务器安装 ffmpeg）
     * @return 识别出的文字，失败返回 null
     */
    String recognize(MultipartFile file);

    /**
     * 通过音频 URL 识别（用于聊天室语音消息等）
     *
     * @param audioUrl 音频文件 URL（需公网可访问，如 RC 带 token 的 URL）
     * @return 识别出的文字，失败返回 null
     */
    String recognizeByUrl(String audioUrl);
}
