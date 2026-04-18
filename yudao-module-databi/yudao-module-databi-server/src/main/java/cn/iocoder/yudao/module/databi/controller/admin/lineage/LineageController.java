package cn.iocoder.yudao.module.databi.controller.admin.lineage;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.databi.controller.admin.lineage.vo.LineageRespVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 数据血缘")
@RestController
@RequestMapping("/databi/lineage")
@Validated
public class LineageController {

    @GetMapping("/trace")
    @Operation(summary = "追溯数据血缘")
    @Parameters({
            @Parameter(name = "resourceType", description = "资源类型", required = true, example = "dataset"),
            @Parameter(name = "resourceId", description = "资源编号", required = true, example = "1024"),
            @Parameter(name = "direction", description = "追溯方向(upstream/downstream/both)", example = "both")
    })
    @PreAuthorize("@ss.hasPermission('databi:lineage:query')")
    public CommonResult<LineageRespVO> trace(@RequestParam("resourceType") String resourceType,
                                             @RequestParam("resourceId") Long resourceId,
                                             @RequestParam(value = "direction", defaultValue = "both") String direction) {
        // TODO: 实现数据血缘追溯逻辑
        // 1. 根据资源类型和编号，找到该资源
        // 2. 根据方向，向上/向下追溯关联关系
        // 3. 构建节点和边的图结构返回
        LineageRespVO respVO = new LineageRespVO();
        return success(respVO);
    }

}
