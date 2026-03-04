package cn.iocoder.yudao.module.system.controller.admin.dataease;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseDashboardItemVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseDashboardListRespVO;
import cn.iocoder.yudao.module.system.service.dataease.impl.DataEaseNativeSyncHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataEase 仪表板列表")
@RestController
@RequestMapping("/system/dataease/dashboard")
@Validated
public class DataEaseDashboardController {

    @Resource
    private DataEaseNativeSyncHelper dataEaseNativeSyncHelper;

    @GetMapping("/list")
    @Operation(summary = "获取仪表板/大屏列表，用于菜单配置时的大屏选择器。DataEase 不可用时返回空列表且 dataeaseAvailable=false")
    @PreAuthorize("@ss.hasPermission('system:menu:query')")
    public CommonResult<DataEaseDashboardListRespVO> getDashboardList() {
        DataEaseNativeSyncHelper.FetchTreeResult result = dataEaseNativeSyncHelper.fetchVisualizationTree();
        DataEaseDashboardListRespVO vo = new DataEaseDashboardListRespVO();
        vo.setDataeaseAvailable(result.apiReachable());
        List<DataEaseDashboardItemVO> list = new ArrayList<>();
        for (Map<String, Object> m : result.list()) {
            DataEaseDashboardItemVO item = new DataEaseDashboardItemVO();
            item.setId((String) m.get("id"));
            item.setName((String) m.get("name"));
            item.setBusiFlag((String) m.getOrDefault("busiFlag", "dashboard"));
            list.add(item);
        }
        vo.setList(list);
        return success(vo);
    }
}
