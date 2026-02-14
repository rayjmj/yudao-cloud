package cn.iocoder.yudao.module.infra.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrNewsSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrNewsDO;
import cn.iocoder.yudao.module.infra.service.hr.HrNewsService;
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

@Tag(name = "管理后台 - HR 新闻")
@RestController
@RequestMapping("/hr/news")
@Validated
public class HrNewsController {

    @Resource
    private HrNewsService hrNewsService;

    @PostMapping("/create")
    @Operation(summary = "创建新闻")
    @PreAuthorize("@ss.hasPermission('hr:news:create')")
    public CommonResult<Long> createNews(@Valid @RequestBody HrNewsSaveReqVO createReqVO) {
        return success(hrNewsService.createNews(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新新闻")
    @PreAuthorize("@ss.hasPermission('hr:news:update')")
    public CommonResult<Boolean> updateNews(@Valid @RequestBody HrNewsSaveReqVO updateReqVO) {
        hrNewsService.updateNews(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除新闻")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:news:delete')")
    public CommonResult<Boolean> deleteNews(@RequestParam("id") Long id) {
        hrNewsService.deleteNews(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除新闻")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('hr:news:delete')")
    public CommonResult<Boolean> deleteNewsList(@RequestParam("ids") List<Long> ids) {
        hrNewsService.deleteNewsList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得新闻")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:news:query')")
    public CommonResult<HrNewsRespVO> getNews(@RequestParam("id") Long id) {
        HrNewsDO news = hrNewsService.getNews(id);
        return success(BeanUtils.toBean(news, HrNewsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得新闻分页")
    @PreAuthorize("@ss.hasPermission('hr:news:query')")
    public CommonResult<PageResult<HrNewsRespVO>> getNewsPage(@Valid HrNewsPageReqVO pageReqVO) {
        PageResult<HrNewsDO> pageResult = hrNewsService.getNewsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, HrNewsRespVO.class));
    }

    @GetMapping("/page-open")
    @Operation(summary = "获得新闻分页（仅开启状态，供 App 端使用）")
    @PreAuthorize("@ss.hasPermission('hr:news:query')")
    public CommonResult<PageResult<HrNewsRespVO>> getNewsPageOpen(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title) {
        HrNewsPageReqVO req = new HrNewsPageReqVO();
        req.setPageNo(pageNo);
        req.setPageSize(pageSize);
        req.setTitle(title);
        req.setStatus(1);
        PageResult<HrNewsDO> pageResult = hrNewsService.getNewsPage(req);
        return success(BeanUtils.toBean(pageResult, HrNewsRespVO.class));
    }
}
