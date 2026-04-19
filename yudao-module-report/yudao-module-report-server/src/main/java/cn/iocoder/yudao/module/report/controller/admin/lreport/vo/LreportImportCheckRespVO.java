package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "报表导入冲突检测 RespVO")
@Data
public class LreportImportCheckRespVO {

    @Schema(description = "是否存在冲突（同名报表已存在）")
    private boolean conflict;

    @Schema(description = "冲突报表ID（conflict=true 时有值）")
    private Long conflictTemplateId;

    @Schema(description = "冲突报表当前版本号")
    private Integer conflictVersion;

    @Schema(description = "冲突报表可见性")
    private String conflictVisibility;

    public static LreportImportCheckRespVO noConflict() {
        LreportImportCheckRespVO vo = new LreportImportCheckRespVO();
        vo.setConflict(false);
        return vo;
    }

    public static LreportImportCheckRespVO withConflict(Long id, Integer version, String visibility) {
        LreportImportCheckRespVO vo = new LreportImportCheckRespVO();
        vo.setConflict(true);
        vo.setConflictTemplateId(id);
        vo.setConflictVersion(version);
        vo.setConflictVisibility(visibility);
        return vo;
    }
}
