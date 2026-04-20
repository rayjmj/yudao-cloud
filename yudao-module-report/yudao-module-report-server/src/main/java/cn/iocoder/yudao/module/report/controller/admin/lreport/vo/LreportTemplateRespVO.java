package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - LuckReport 报表模板 Response VO")
@Data
public class LreportTemplateRespVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "报表名称")
    private String name;

    @Schema(description = "报表路径标识")
    private String path;

    @Schema(description = "当前版本号")
    private Integer version;

    @Schema(description = "可见性：public/private")
    private String visibility;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "创建者用户ID（字符串）")
    private String creator;

    @Schema(description = "创建者昵称")
    private String creatorName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "近7天访问次数")
    private Long recentViewCount;

    @Schema(description = "文件夹ID（null=根目录）")
    private Long folderId;

    public static LreportTemplateRespVO from(LreportTemplateDO d, String creatorName) {
        LreportTemplateRespVO vo = new LreportTemplateRespVO();
        vo.setId(d.getId());
        vo.setName(d.getName());
        vo.setPath(d.getPath());
        vo.setVersion(d.getVersion());
        vo.setVisibility(d.getVisibility());
        vo.setDescription(d.getDescription());
        vo.setCreator(d.getCreator());
        vo.setCreatorName(creatorName);
        vo.setCreateTime(d.getCreateTime());
        vo.setUpdateTime(d.getUpdateTime());
        vo.setFolderId(d.getFolderId());
        return vo;
    }
}
