package cn.iocoder.yudao.module.system.controller.admin.dataease;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseMappingCheckRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseOrgMappingItemVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseOrgMappingSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseRoleMappingItemVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseRoleMappingSaveReqVO;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseMappingService;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseMappingCheckRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataEase 映射")
@RestController
@RequestMapping("/system/dataease/mapping")
@Validated
public class DataEaseMappingController {

    @Resource
    private DataEaseMappingService dataEaseMappingService;

    @GetMapping("/check")
    @Operation(summary = "检查 DataEase 映射完整性")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<DataEaseMappingCheckRespVO> check() {
        DataEaseMappingCheckRespDTO dto = dataEaseMappingService.checkMapping();
        DataEaseMappingCheckRespVO vo = new DataEaseMappingCheckRespVO();
        vo.setDeptTotal(dto.getDeptTotal());
        vo.setDeptMapped(dto.getDeptMapped());
        vo.setDeptUnmapped(dto.getDeptUnmapped());
        vo.setRoleTotal(dto.getRoleTotal());
        vo.setRoleMapped(dto.getRoleMapped());
        vo.setRoleUnmapped(dto.getRoleUnmapped());
        vo.setSampleUnmappedDeptIds(dto.getSampleUnmappedDeptIds());
        vo.setSampleUnmappedRoleIds(dto.getSampleUnmappedRoleIds());
        return success(vo);
    }

    @GetMapping("/org/list")
    @Operation(summary = "获得组织映射列表")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<List<DataEaseOrgMappingItemVO>> getOrgMappingList() {
        List<DataEaseOrgMappingItemVO> list = dataEaseMappingService.getOrgMappings().stream().map(item -> {
            DataEaseOrgMappingItemVO vo = new DataEaseOrgMappingItemVO();
            vo.setId(item.getId());
            vo.setYudaoDeptId(item.getYudaoDeptId());
            vo.setDataeaseOrgId(item.getDataeaseOrgId());
            return vo;
        }).toList();
        return success(list);
    }

    @PostMapping("/org/save")
    @Operation(summary = "保存组织映射")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<Long> saveOrgMapping(@Valid @RequestBody DataEaseOrgMappingSaveReqVO reqVO) {
        return success(dataEaseMappingService.saveOrgMapping(reqVO.getId(), reqVO.getYudaoDeptId(), reqVO.getDataeaseOrgId()));
    }

    @DeleteMapping("/org/delete")
    @Operation(summary = "删除组织映射")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<Boolean> deleteOrgMapping(@RequestParam("id") Long id) {
        dataEaseMappingService.deleteOrgMapping(id);
        return success(true);
    }

    @GetMapping("/role/list")
    @Operation(summary = "获得角色映射列表")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<List<DataEaseRoleMappingItemVO>> getRoleMappingList() {
        List<DataEaseRoleMappingItemVO> list = dataEaseMappingService.getRoleMappings().stream().map(item -> {
            DataEaseRoleMappingItemVO vo = new DataEaseRoleMappingItemVO();
            vo.setId(item.getId());
            vo.setYudaoRoleId(item.getYudaoRoleId());
            vo.setDataeaseRoleId(item.getDataeaseRoleId());
            return vo;
        }).toList();
        return success(list);
    }

    @PostMapping("/role/save")
    @Operation(summary = "保存角色映射")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<Long> saveRoleMapping(@Valid @RequestBody DataEaseRoleMappingSaveReqVO reqVO) {
        return success(dataEaseMappingService.saveRoleMapping(reqVO.getId(), reqVO.getYudaoRoleId(), reqVO.getDataeaseRoleId()));
    }

    @DeleteMapping("/role/delete")
    @Operation(summary = "删除角色映射")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<Boolean> deleteRoleMapping(@RequestParam("id") Long id) {
        dataEaseMappingService.deleteRoleMapping(id);
        return success(true);
    }

    @PostMapping("/auto-generate")
    @Operation(summary = "自动生成映射")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<DataEaseMappingCheckRespVO> autoGenerateMappings() {
        DataEaseMappingCheckRespDTO dto = dataEaseMappingService.autoGenerateMappings();
        DataEaseMappingCheckRespVO vo = new DataEaseMappingCheckRespVO();
        vo.setDeptTotal(dto.getDeptTotal());
        vo.setDeptMapped(dto.getDeptMapped());
        vo.setDeptUnmapped(dto.getDeptUnmapped());
        vo.setRoleTotal(dto.getRoleTotal());
        vo.setRoleMapped(dto.getRoleMapped());
        vo.setRoleUnmapped(dto.getRoleUnmapped());
        vo.setSampleUnmappedDeptIds(dto.getSampleUnmappedDeptIds());
        vo.setSampleUnmappedRoleIds(dto.getSampleUnmappedRoleIds());
        return success(vo);
    }
}
