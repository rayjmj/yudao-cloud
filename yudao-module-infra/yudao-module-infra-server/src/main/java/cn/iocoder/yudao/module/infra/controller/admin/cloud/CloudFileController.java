package cn.iocoder.yudao.module.infra.controller.admin.cloud;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.file.*;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudFileDO;
import cn.iocoder.yudao.module.infra.enums.CloudSpaceTypeEnum;
import cn.iocoder.yudao.module.infra.service.cloud.CloudFileService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 云盘文件")
@RestController
@RequestMapping("/infra/cloud/file")
@Validated
public class CloudFileController {

    @Resource
    private CloudFileService cloudFileService;

    @Resource
    private AdminUserApi adminUserApi;

    @Value("${yudao.cloud.preview.kkfileview-url:}")
    private String kkfileviewUrl;

    /** 后端地址（供 kkFileView Docker 容器回调下载文件用），例如 http://host.docker.internal:48080/admin-api */
    @Value("${yudao.cloud.preview.backend-url:}")
    private String previewBackendUrl;

    /**
     * 获取当前用户的部门ID
     */
    private Long getCurrentUserDeptId() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return null;
        }
        AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
        return user != null ? user.getDeptId() : null;
    }

    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:create')")
    public CommonResult<CloudFileRespVO> uploadFile(@Valid CloudFileUploadReqVO uploadReqVO) throws Exception {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        // 部门空间：如果前端没传 deptId，使用当前用户所属部门
        if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(uploadReqVO.getSpaceType())) {
            if (uploadReqVO.getDeptId() == null) {
                uploadReqVO.setDeptId(getCurrentUserDeptId());
            }
        }
        CloudFileDO file = cloudFileService.uploadFile(uploadReqVO, userId);
        return success(BeanUtils.toBean(file, CloudFileRespVO.class));
    }

    @PostMapping("/direct-upload")
    @Operation(summary = "直接上传文件到云盘")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:create')")
    public CommonResult<CloudFileRespVO> directUploadFile(@Valid CloudFileUploadReqVO uploadReqVO) throws Exception {
        // 复用 upload 逻辑
        return uploadFile(uploadReqVO);
    }

    @PutMapping("/rename")
    @Operation(summary = "重命名文件")
    @Parameters({
            @Parameter(name = "id", description = "文件ID", required = true),
            @Parameter(name = "name", description = "新文件名", required = true)
    })
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:update')")
    public CommonResult<Boolean> renameFile(
            @RequestParam("id") Long id,
            @RequestParam("name") String name) {
        cloudFileService.renameFile(id, name);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除文件（移入回收站）")
    @Parameter(name = "id", description = "文件编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:delete')")
    public CommonResult<Boolean> deleteFile(@RequestParam("id") Long id) {
        cloudFileService.deleteFile(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除文件")
    @Parameter(name = "ids", description = "文件编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:delete')")
    public CommonResult<Boolean> deleteFileList(@RequestParam("ids") List<Long> ids) {
        cloudFileService.deleteFileList(ids);
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除文件")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:delete')")
    public CommonResult<Boolean> batchDeleteFile(@RequestBody CloudFileBatchDeleteReqVO reqVO) {
        cloudFileService.deleteFileList(reqVO.getIds());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取文件信息")
    @Parameter(name = "id", description = "文件编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<CloudFileRespVO> getFile(@RequestParam("id") Long id) {
        CloudFileDO file = cloudFileService.getFile(id);
        return success(BeanUtils.toBean(file, CloudFileRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获取文件夹下的文件列表")
    @Parameter(name = "folderId", description = "文件夹ID")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<List<CloudFileRespVO>> getFileList(
            @RequestParam(value = "folderId", required = false) Long folderId) {
        List<CloudFileDO> files = cloudFileService.getFilesByFolder(folderId);
        return success(BeanUtils.toBean(files, CloudFileRespVO.class));
    }

    @GetMapping("/list-items")
    @Operation(summary = "获取列表项（文件夹+文件）")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<List<CloudListItemRespVO>> getListItems(@Valid CloudListReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        // 部门空间：如果前端没传 deptId，使用当前用户所属部门
        if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(reqVO.getSpaceType())) {
            if (reqVO.getDeptId() == null) {
                reqVO.setDeptId(getCurrentUserDeptId());
            }
        }
        return success(cloudFileService.getListItems(reqVO, userId));
    }

    @PostMapping("/move")
    @Operation(summary = "移动文件")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:update')")
    public CommonResult<Boolean> moveFiles(@Valid @RequestBody CloudFileMoveReqVO moveReqVO) {
        cloudFileService.moveFiles(moveReqVO.getFileIds(), moveReqVO.getTargetFolderId());
        return success(true);
    }

    @PostMapping("/copy")
    @Operation(summary = "复制文件")
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:create')")
    public CommonResult<List<Long>> copyFiles(@Valid @RequestBody CloudFileMoveReqVO copyReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(cloudFileService.copyFiles(copyReqVO.getFileIds(), copyReqVO.getTargetFolderId(), userId));
    }

    @GetMapping("/search")
    @Operation(summary = "搜索文件")
    @Parameters({
            @Parameter(name = "keyword", description = "关键词", required = true),
            @Parameter(name = "spaceType", description = "空间类型", required = true),
            @Parameter(name = "deptId", description = "部门ID（部门空间自动获取用户所属部门）")
    })
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<List<CloudFileRespVO>> searchFiles(
            @RequestParam("keyword") String keyword,
            @RequestParam("spaceType") Integer spaceType,
            @RequestParam(value = "deptId", required = false) Long deptId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        // 部门空间：如果前端没传 deptId，使用当前用户所属部门
        Long effectiveDeptId = null;
        if (CloudSpaceTypeEnum.DEPARTMENT.getType().equals(spaceType)) {
            effectiveDeptId = deptId != null ? deptId : getCurrentUserDeptId();
        }
        List<CloudFileDO> files = cloudFileService.searchFiles(keyword, spaceType, userId, effectiveDeptId);
        return success(BeanUtils.toBean(files, CloudFileRespVO.class));
    }

    @GetMapping("/download-url")
    @Operation(summary = "获取文件下载URL")
    @Parameter(name = "id", description = "文件ID", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<String> getDownloadUrl(@RequestParam("id") Long id) {
        return success(cloudFileService.getDownloadUrl(id));
    }

    @GetMapping("/download-urls")
    @Operation(summary = "批量获取文件下载URL")
    @Parameter(name = "ids", description = "文件ID列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<List<String>> getDownloadUrls(@RequestParam("ids") List<Long> ids) {
        return success(cloudFileService.getDownloadUrls(ids));
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "代理下载文件（解决CDN防盗链问题）")
    @Parameter(name = "id", description = "文件ID", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public void downloadFile(@PathVariable("id") Long id, HttpServletResponse response) {
        CloudFileDO file = cloudFileService.getFile(id);
        if (file == null || file.getUrl() == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        HttpURLConnection connection = null;
        try {
            // 使用预签名URL（解决对象存储鉴权问题）
            String signedUrl = cloudFileService.getDownloadUrl(id);
            URL url = new URL(signedUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(60000);

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                response.setStatus(responseCode);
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
            String filename = file.getName();
            String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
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
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @GetMapping("/preview-url/{id}")
    @Operation(summary = "获取文件预览URL（kkFileView）")
    @Parameter(name = "id", description = "文件ID", required = true)
    @PreAuthorize("@ss.hasPermission('infra:cloud:file:query')")
    public CommonResult<String> getPreviewUrl(@PathVariable("id") Long id) {
        CloudFileDO file = cloudFileService.getFile(id);
        if (file == null || file.getUrl() == null) {
            return success(null);
        }
        if (kkfileviewUrl == null || kkfileviewUrl.isEmpty()) {
            return success(null);
        }
        // 使用后端代理下载地址，避免对象存储鉴权问题
        // kkFileView Docker 容器通过 previewBackendUrl 回调后端下载文件
        String backendBase = (previewBackendUrl != null && !previewBackendUrl.isEmpty())
                ? previewBackendUrl
                : "http://host.docker.internal:48080/admin-api";
        String fileUrl = backendBase + "/infra/cloud/file/preview-download/" + id;
        String fullUrl = fileUrl + "?fullfilename=" + URLEncoder.encode(file.getName(), StandardCharsets.UTF_8);
        // kkFileView 要求 URL 先 Base64 编码再 URL 编码
        String base64Url = Base64.getEncoder().encodeToString(fullUrl.getBytes(StandardCharsets.UTF_8));
        String encodedUrl = URLEncoder.encode(base64Url, StandardCharsets.UTF_8);
        return success(kkfileviewUrl + "/onlinePreview?url=" + encodedUrl);
    }

    @GetMapping("/preview-download/{id}")
    @Operation(summary = "预览用文件下载（kkFileView 专用，无需认证）")
    @Parameter(name = "id", description = "文件ID", required = true)
    @PermitAll
    public void previewDownloadFile(@PathVariable("id") Long id, HttpServletResponse response) {
        CloudFileDO file = cloudFileService.getFile(id);
        if (file == null || file.getUrl() == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // 使用预签名URL（解决对象存储鉴权问题）
        String signedUrl = cloudFileService.getDownloadUrl(id);

        HttpURLConnection connection = null;
        try {
            URL url = new URL(signedUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(120000);

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                response.setStatus(responseCode);
                return;
            }

            String contentType = connection.getContentType();
            response.setContentType(contentType != null ? contentType : "application/octet-stream");

            int contentLength = connection.getContentLength();
            if (contentLength > 0) {
                response.setContentLength(contentLength);
            }

            String encodedFilename = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8).replace("+", "%20");
            response.setHeader("Content-Disposition",
                    "inline; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename);

            try (InputStream inputStream = connection.getInputStream();
                 OutputStream outputStream = response.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

}
