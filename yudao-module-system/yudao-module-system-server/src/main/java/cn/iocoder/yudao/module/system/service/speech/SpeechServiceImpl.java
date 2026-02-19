package cn.iocoder.yudao.module.system.service.speech;

import cn.iocoder.yudao.module.system.framework.speech.config.XfyunProperties;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * 语音转文字服务实现
 * <p>
 * 支持格式：WAV（16k/8k 单声道）、M4A（需服务器安装 ffmpeg 转 PCM）
 *
 * @author yudao
 */
@Service
@Slf4j
public class SpeechServiceImpl implements SpeechService {

    @Resource
    private XfyunSpeechService xfyunSpeechService;

    @Resource
    private XfyunProperties xfyunProperties;

    @Override
    public String recognizeByUrl(String audioUrl) {
        if (audioUrl == null || audioUrl.isBlank()) return null;
        if (!Boolean.TRUE.equals(xfyunProperties.getEnabled())) {
            log.warn("[Speech] 讯飞语音识别未启用");
            return null;
        }
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(audioUrl))
                    .GET()
                    .build();
            HttpResponse<byte[]> res = client.send(req, HttpResponse.BodyHandlers.ofByteArray());
            if (res.statusCode() != 200 || res.body() == null || res.body().length == 0) {
                return null;
            }
            byte[] bytes = res.body();
            String contentType = res.headers().firstValue("Content-Type").orElse("");
            byte[] pcm16k = null;
            if (contentType.toLowerCase().contains("wav")) {
                pcm16k = wavToPcm16k(bytes);
            } else if (contentType.toLowerCase().contains("m4a") || contentType.toLowerCase().contains("mp4") || audioUrl.contains(".m4a")) {
                pcm16k = convertToPcm16kWithFfmpeg(bytes);
            } else {
                pcm16k = wavToPcm16k(bytes);
                if (pcm16k == null) {
                    pcm16k = convertToPcm16kWithFfmpeg(bytes);
                }
            }
            if (pcm16k == null || pcm16k.length == 0) return null;
            return xfyunSpeechService.recognizePcm16k(pcm16k);
        } catch (Exception e) {
            log.error("[Speech] URL 语音识别失败: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public String recognize(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (!Boolean.TRUE.equals(xfyunProperties.getEnabled())) {
            log.warn("[Speech] 讯飞语音识别未启用");
            return null;
        }
        try {
            String name = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
            byte[] pcm16k;
            if (name.endsWith(".wav")) {
                pcm16k = wavToPcm16k(file.getBytes());
            } else if (name.endsWith(".m4a") || name.endsWith(".mp4") || name.endsWith(".aac")) {
                pcm16k = convertToPcm16kWithFfmpeg(file.getBytes());
            } else {
                // 尝试作为 wav 解析
                pcm16k = wavToPcm16k(file.getBytes());
            }
            if (pcm16k == null || pcm16k.length == 0) {
                return null;
            }
            return xfyunSpeechService.recognizePcm16k(pcm16k);
        } catch (Exception e) {
            log.error("[Speech] 语音识别失败", e);
            return null;
        }
    }

    /**
     * WAV 转 PCM 16k（若原采样率非 16k 则简单重采样或直接使用，限 60 秒）
     */
    private byte[] wavToPcm16k(byte[] wav) {
        try {
            if (wav.length < 44) return null;
            // WAV header: RIFF...WAVE fmt chunk...
            int channels = (wav[22] & 0xFF) | ((wav[23] & 0xFF) << 8);
            int sampleRate = (wav[24] & 0xFF) | ((wav[25] & 0xFF) << 8) | ((wav[26] & 0xFF) << 16) | ((wav[27] & 0xFF) << 24);
            int bitsPerSample = (wav[34] & 0xFF) | ((wav[35] & 0xFF) << 8);

            int dataOffset = 12;
            while (dataOffset + 8 <= wav.length) {
                String chunkId = new String(wav, dataOffset, 4);
                int chunkSize = (wav[dataOffset + 4] & 0xFF) | ((wav[dataOffset + 5] & 0xFF) << 8)
                        | ((wav[dataOffset + 6] & 0xFF) << 16) | ((wav[dataOffset + 7] & 0xFF) << 24);
                if ("data".equals(chunkId)) {
                    byte[] data = Arrays.copyOfRange(wav, dataOffset + 8, Math.min(dataOffset + 8 + chunkSize, wav.length));
                    // 16k 60s = 320000 samples * 2 = 640000 bytes
                    int maxLen = 640000;
                    if (data.length > maxLen) {
                        data = Arrays.copyOf(data, maxLen);
                    }
                    if (channels == 1 && sampleRate == 16000 && bitsPerSample == 16) {
                        return data;
                    }
                    if (channels == 2) {
                        // 转单声道：取左声道
                        ByteBuffer in = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                        ByteBuffer out = ByteBuffer.allocate(data.length / 2);
                        while (in.remaining() >= 4) {
                            out.putShort(in.getShort());
                            in.getShort();
                        }
                        return Arrays.copyOf(out.array(), out.position());
                    }
                    if (sampleRate != 16000 && sampleRate > 0) {
                        // 简单降采样：每 sampleRate/16000 个采样取 1 个
                        int ratio = sampleRate / 16000;
                        if (ratio > 1) {
                            ByteBuffer in = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                            ByteBuffer out = ByteBuffer.allocate(data.length / ratio);
                            int count = 0;
                            while (in.remaining() >= 2) {
                                short s = in.getShort();
                                if (count % ratio == 0) {
                                    out.putShort(s);
                                }
                                count++;
                            }
                            return Arrays.copyOf(out.array(), out.position());
                        }
                    }
                    return data;
                }
                dataOffset += 8 + chunkSize;
            }
        } catch (Exception e) {
            log.warn("[Speech] WAV 解析失败", e);
        }
        return null;
    }

    /**
     * 使用 ffmpeg 将 m4a/mp4 转为 PCM 16k（需服务器安装 ffmpeg）
     */
    private byte[] convertToPcm16kWithFfmpeg(byte[] input) {
        Path inputPath = null;
        Path outputPath = null;
        try {
            inputPath = Files.createTempFile("speech_", ".m4a");
            outputPath = Files.createTempFile("speech_", ".pcm");
            Files.write(inputPath, input);

            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg", "-y", "-i", inputPath.toString(), "-ar", "16000", "-ac", "1", "-f", "s16le", outputPath.toString()
            );
            pb.redirectErrorStream(true);
            Process proc = pb.start();
            proc.waitFor(15, TimeUnit.SECONDS);
            if (proc.isAlive()) {
                proc.destroyForcibly();
            }
            if (!Files.exists(outputPath) || Files.size(outputPath) == 0) {
                return null;
            }
            byte[] pcm = Files.readAllBytes(outputPath);
            int maxLen = 640000; // 60s
            if (pcm.length > maxLen) {
                pcm = Arrays.copyOf(pcm, maxLen);
            }
            return pcm;
        } catch (Exception e) {
            log.warn("[Speech] ffmpeg 转换失败，请确保已安装 ffmpeg 并加入 PATH。错误: {}", e.getMessage());
            return null;
        } finally {
            try {
                if (inputPath != null) Files.deleteIfExists(inputPath);
                if (outputPath != null) Files.deleteIfExists(outputPath);
            } catch (Exception ignored) {
            }
        }
    }
}
