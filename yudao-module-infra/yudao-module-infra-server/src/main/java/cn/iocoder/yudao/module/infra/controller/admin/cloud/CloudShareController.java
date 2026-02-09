package cn.iocoder.yudao.module.infra.controller.admin.cloud;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share.*;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudShareDO;
import cn.iocoder.yudao.module.infra.service.cloud.CloudShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.List;
import javax.net.ssl.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 云盘分享")
@RestController
@RequestMapping("/infra/cloud/share")
@Validated
public class CloudShareController {

    @Resource
    private CloudShareService cloudShareService;

    @PostMapping("/create")
    @Operation(summary = "创建分享")
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:create')")
    public CommonResult<CloudShareRespVO> createShare(@Valid @RequestBody CloudShareSaveReqVO createReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long shareId = cloudShareService.createShare(createReqVO, userId);
        // 返回完整的分享信息（包含 shareCode）
        CloudShareDO share = cloudShareService.getShare(shareId);
        return success(BeanUtils.toBean(share, CloudShareRespVO.class));
    }

    @PutMapping("/update")
    @Operation(summary = "更新分享")
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:update')")
    public CommonResult<Boolean> updateShare(@Valid @RequestBody CloudShareUpdateReqVO updateReqVO) {
        cloudShareService.updateShareSettings(updateReqVO);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消分享")
    @Parameter(name = "id", description = "分享编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:update')")
    public CommonResult<Boolean> cancelShare(@RequestParam("id") Long id) {
        cloudShareService.cancelShare(id);
        return success(true);
    }

    @PutMapping("/cancel-list")
    @Operation(summary = "批量取消分享")
    @Parameter(name = "ids", description = "分享编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:update')")
    public CommonResult<Boolean> cancelShareList(@RequestParam("ids") List<Long> ids) {
        cloudShareService.cancelShareList(ids);
        return success(true);
    }

    @PutMapping("/batch-cancel")
    @Operation(summary = "批量取消分享")
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:update')")
    public CommonResult<Boolean> batchCancelShare(@RequestBody CloudShareBatchCancelReqVO reqVO) {
        cloudShareService.cancelShareList(reqVO.getIds());
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除分享")
    @Parameter(name = "id", description = "分享编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:delete')")
    public CommonResult<Boolean> deleteShare(@RequestParam("id") Long id) {
        cloudShareService.deleteShare(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取分享信息")
    @Parameter(name = "id", description = "分享编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:query')")
    public CommonResult<CloudShareRespVO> getShare(@RequestParam("id") Long id) {
        CloudShareDO share = cloudShareService.getShare(id);
        return success(BeanUtils.toBean(share, CloudShareRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获取我的分享列表")
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:query')")
    public CommonResult<List<CloudShareRespVO>> getShareList() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        List<CloudShareDO> shares = cloudShareService.getSharesByUser(userId);
        return success(BeanUtils.toBean(shares, CloudShareRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取分享列表")
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:query')")
    public CommonResult<PageResult<CloudShareRespVO>> getSharePage(@Valid CloudSharePageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        PageResult<CloudShareDO> pageResult = cloudShareService.getSharePage(pageReqVO, userId);
        return success(BeanUtils.toBean(pageResult, CloudShareRespVO.class));
    }

    // ========== 分享访问接口（无需登录） ==========

    @PostMapping("/access")
    @PermitAll
    @Operation(summary = "验证分享访问权限（包含密码验证）")
    public CommonResult<CloudShareRespVO> accessShare(@Valid @RequestBody CloudShareAccessReqVO accessReqVO) {
        // 1. 验证密码（无需登录）
        CloudShareDO share = cloudShareService.validateShareAccess(accessReqVO.getShareCode(), accessReqVO.getPassword());
        
        // 2. 如果用户已登录，额外验证用户权限（内部分享场景）
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId != null) {
            cloudShareService.validateShareAccessWithPermission(accessReqVO.getShareCode(), userId);
        }
        
        // 3. 增加查看次数
        cloudShareService.incrementViewCount(share.getId());
        return success(BeanUtils.toBean(share, CloudShareRespVO.class));
    }

    @GetMapping("/by-code")
    @PermitAll
    @Operation(summary = "根据分享码获取分享基本信息（不验证密码，用于判断是否需要密码）")
    @Parameter(name = "code", description = "分享码", required = true)
    public CommonResult<CloudShareRespVO> getShareByCode(@RequestParam("code") String code) {
        // 获取分享基本信息（用于前端判断是否需要密码，无需登录）
        CloudShareDO share = cloudShareService.getShareByCode(code);
        if (share == null) {
            return success(null);
        }
        // 转换为 VO，但只返回基本信息
        CloudShareRespVO respVO = BeanUtils.toBean(share, CloudShareRespVO.class);
        // 如果有密码，只返回是否有密码的标识，不返回实际密码值
        if (share.getPassword() != null && !share.getPassword().isEmpty()) {
            respVO.setPassword("***"); // 用占位符表示有密码
        }
        return success(respVO);
    }

    @PostMapping("/record-download")
    @PermitAll
    @Operation(summary = "记录分享下载")
    @Parameter(name = "id", description = "分享编号", required = true)
    public CommonResult<Boolean> recordDownload(@RequestParam("id") Long id) {
        cloudShareService.incrementDownloadCount(id);
        return success(true);
    }

    @GetMapping("/download")
    @Operation(summary = "获取分享文件下载URL")
    public CommonResult<String> getShareDownloadUrl(
            @RequestParam("shareCode") String shareCode,
            @RequestParam(value = "fileId", required = false) Long fileId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(cloudShareService.getShareDownloadUrlWithPermission(shareCode, fileId, userId));
    }

    @PutMapping("/refresh-code")
    @Operation(summary = "刷新分享码")
    @Parameter(name = "id", description = "分享编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:share:update')")
    public CommonResult<CloudShareRespVO> refreshShareCode(@RequestParam("id") Long id) {
        CloudShareDO share = cloudShareService.refreshShareCode(id);
        return success(BeanUtils.toBean(share, CloudShareRespVO.class));
    }

    @GetMapping("/proxy-download")
    @PermitAll
    @Operation(summary = "代理下载分享文件（解决CDN防盗链问题）")
    @Parameter(name = "shareCode", description = "分享码", required = true)
    public void proxyDownloadShareFile(
            @RequestParam("shareCode") String shareCode,
            @RequestParam(value = "fileId", required = false) Long fileId,
            HttpServletResponse response) throws IOException {
        // 获取下载URL和文件名（不需要登录验证，只验证分享码有效性）
        String downloadUrl;
        String fileName;
        try {
            downloadUrl = cloudShareService.getShareDownloadUrl(shareCode, fileId);
            CloudShareDO share = cloudShareService.getShareByCode(shareCode);
            fileName = share != null ? share.getResourceName() : "download";
        } catch (Exception e) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":403,\"msg\":\"" + e.getMessage() + "\"}");
            return;
        }

        if (downloadUrl == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":404,\"msg\":\"文件不存在\"}");
            return;
        }

        HttpURLConnection connection = null;
        try {
            // 七牛云测试域名不支持 HTTPS，转换为 HTTP
            if (downloadUrl.startsWith("https://") && downloadUrl.contains(".clouddn.com")) {
                downloadUrl = downloadUrl.replace("https://", "http://");
            }
            
            // 请求远程文件
            URL url = new URL(downloadUrl);
            connection = (HttpURLConnection) url.openConnection();
            
            // 如果是 HTTPS 连接，跳过 SSL 证书验证（解决七牛云测试域名证书问题）
            if (connection instanceof HttpsURLConnection) {
                HttpsURLConnection httpsConn = (HttpsURLConnection) connection;
                TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                        public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                    }
                };
                SSLContext sc = SSLContext.getInstance("TLS");
                sc.init(null, trustAllCerts, new SecureRandom());
                httpsConn.setSSLSocketFactory(sc.getSocketFactory());
                httpsConn.setHostnameVerifier((hostname, session) -> true);
            }
            
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(60000);
            // 设置请求头，绕过 CDN 防盗链检查
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            // 不设置 Referer，或设置为空（部分 CDN 允许空 Referer）

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":" + responseCode + ",\"msg\":\"CDN请求失败\",\"url\":\"" + downloadUrl + "\"}");
                return;
            }

            // 设置响应头
            String contentType = connection.getContentType();
            if (contentType != null) {
                response.setContentType(contentType);
            } else {
                response.setContentType("application/octet-stream");
            }

            int contentLength = connection.getContentLength();
            if (contentLength > 0) {
                response.setContentLength(contentLength);
            }

            // 设置下载文件名
            String encodedFilename = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename);

            // 流式传输文件内容
            try (InputStream inputStream = connection.getInputStream();
                 OutputStream outputStream = response.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }

            // 记录下载次数
            CloudShareDO share = cloudShareService.getShareByCode(shareCode);
            if (share != null) {
                cloudShareService.incrementDownloadCount(share.getId());
            }
        } catch (Exception e) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":500,\"msg\":\"下载失败: " + e.getMessage() + "\"}");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

}
