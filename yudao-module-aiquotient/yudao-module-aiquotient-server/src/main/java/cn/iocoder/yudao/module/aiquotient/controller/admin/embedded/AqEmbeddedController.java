package cn.iocoder.yudao.module.aiquotient.controller.admin.embedded;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo.AqEmbeddedPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo.AqEmbeddedRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo.AqEmbeddedSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.embedded.AqEmbeddedAssistantDO;
import cn.iocoder.yudao.module.aiquotient.service.embedded.AqEmbeddedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 智能问数嵌入式助手")
@RestController
@RequestMapping("/aiquotient/embedded")
@Validated
public class AqEmbeddedController {

    @Resource
    private AqEmbeddedService embeddedService;

    @PostMapping("/create")
    @Operation(summary = "创建嵌入式助手")
    @PreAuthorize("@ss.hasPermission('ai:aq-embedded:create')")
    public CommonResult<Long> createEmbedded(@Valid @RequestBody AqEmbeddedSaveReqVO createReqVO) {
        return success(embeddedService.createEmbedded(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新嵌入式助手")
    @PreAuthorize("@ss.hasPermission('ai:aq-embedded:update')")
    public CommonResult<Boolean> updateEmbedded(@Valid @RequestBody AqEmbeddedSaveReqVO updateReqVO) {
        embeddedService.updateEmbedded(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除嵌入式助手")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-embedded:delete')")
    public CommonResult<Boolean> deleteEmbedded(@RequestParam("id") Long id) {
        embeddedService.deleteEmbedded(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得嵌入式助手")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-embedded:query')")
    public CommonResult<AqEmbeddedRespVO> getEmbedded(@RequestParam("id") Long id) {
        AqEmbeddedAssistantDO embedded = embeddedService.getEmbedded(id);
        return success(BeanUtils.toBean(embedded, AqEmbeddedRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得嵌入式助手分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-embedded:query')")
    public CommonResult<PageResult<AqEmbeddedRespVO>> getEmbeddedPage(@Valid AqEmbeddedPageReqVO pageReqVO) {
        PageResult<AqEmbeddedAssistantDO> pageResult = embeddedService.getEmbeddedPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AqEmbeddedRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得嵌入式助手列表")
    @PreAuthorize("@ss.hasPermission('ai:aq-embedded:query')")
    public CommonResult<List<AqEmbeddedRespVO>> getEmbeddedList() {
        List<AqEmbeddedAssistantDO> list = embeddedService.getEmbeddedList();
        return success(BeanUtils.toBean(list, AqEmbeddedRespVO.class));
    }

}
