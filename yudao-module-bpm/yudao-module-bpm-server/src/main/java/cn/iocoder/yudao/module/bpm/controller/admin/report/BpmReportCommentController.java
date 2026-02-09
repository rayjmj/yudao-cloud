package cn.iocoder.yudao.module.bpm.controller.admin.report;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportCommentCreateReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportCommentRespVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportCommentDO;
import cn.iocoder.yudao.module.bpm.service.report.BpmReportCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 汇报评论")
@RestController
@RequestMapping("/bpm/report-comment")
@Validated
public class BpmReportCommentController {

    @Resource
    private BpmReportCommentService reportCommentService;

    @PostMapping("/create")
    @Operation(summary = "发表评论")
    public CommonResult<Long> createComment(@Valid @RequestBody BpmReportCommentCreateReqVO createReqVO) {
        return success(reportCommentService.createComment(getLoginUserId(), createReqVO));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除评论")
    @Parameter(name = "id", description = "评论编号", required = true)
    public CommonResult<Boolean> deleteComment(@RequestParam("id") Long id) {
        reportCommentService.deleteComment(getLoginUserId(), id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获取汇报的评论列表")
    @Parameter(name = "reportId", description = "汇报编号", required = true)
    public CommonResult<List<BpmReportCommentRespVO>> getCommentList(@RequestParam("reportId") Long reportId) {
        List<BpmReportCommentDO> comments = reportCommentService.getCommentListByReportId(reportId);
        List<BpmReportCommentRespVO> respList = BeanUtils.toBean(comments, BpmReportCommentRespVO.class);

        // 构建树形结构
        Map<Long, BpmReportCommentRespVO> map = respList.stream()
                .collect(Collectors.toMap(BpmReportCommentRespVO::getId, v -> v));
        List<BpmReportCommentRespVO> tree = new ArrayList<>();
        for (BpmReportCommentRespVO item : respList) {
            if (item.getParentId() == null || item.getParentId() == 0L) {
                tree.add(item);
            } else {
                BpmReportCommentRespVO parent = map.get(item.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(item);
                } else {
                    tree.add(item); // 父评论不存在时，作为顶级评论
                }
            }
        }
        return success(tree);
    }

}
