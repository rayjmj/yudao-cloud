package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.dept.DeptListReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseOrgMappingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseRoleMappingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.DeptDO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.dal.mysql.dataease.DataEaseOrgMappingMapper;
import cn.iocoder.yudao.module.system.dal.mysql.dataease.DataEaseRoleMappingMapper;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseMappingService;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseMappingCheckRespDTO;
import cn.iocoder.yudao.module.system.service.dept.DeptService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DataEaseMappingServiceImpl implements DataEaseMappingService {

    private static final String DEFAULT_DATAEASE_ORG_ID = "1";

    @Resource
    private DeptService deptService;
    @Resource
    private RoleService roleService;
    @Resource
    private DataEaseProperties dataEaseProperties;
    @Resource
    private DataEaseOrgMappingMapper dataEaseOrgMappingMapper;
    @Resource
    private DataEaseRoleMappingMapper dataEaseRoleMappingMapper;

    @Override
    public DataEaseMappingCheckRespDTO checkMapping() {
        List<DeptDO> depts = deptService.getDeptList(new DeptListReqVO());
        List<RoleDO> roles = roleService.getRoleList();

        Set<Long> deptIds = depts.stream().map(DeptDO::getId).collect(Collectors.toSet());
        Set<Long> mappedDeptIds = dataEaseOrgMappingMapper.selectListByYudaoDeptIds(deptIds).stream()
                .map(m -> m.getYudaoDeptId()).collect(Collectors.toSet());
        List<Long> unmappedDept = deptIds.stream()
                .filter(id -> !mappedDeptIds.contains(id))
                .sorted()
                .collect(Collectors.toList());

        Set<Long> roleIds = roles.stream().map(RoleDO::getId).collect(Collectors.toSet());
        Set<Long> mappedRoleIds = dataEaseRoleMappingMapper.selectListByYudaoRoleIds(roleIds).stream()
                .map(m -> m.getYudaoRoleId()).collect(Collectors.toSet());
        List<Long> unmappedRole = roleIds.stream()
                .filter(id -> !mappedRoleIds.contains(id))
                .sorted()
                .collect(Collectors.toList());

        DataEaseMappingCheckRespDTO resp = new DataEaseMappingCheckRespDTO();
        resp.setDeptTotal(deptIds.size());
        resp.setDeptMapped(mappedDeptIds.size());
        resp.setDeptUnmapped(unmappedDept.size());
        resp.setRoleTotal(roleIds.size());
        resp.setRoleMapped(mappedRoleIds.size());
        resp.setRoleUnmapped(unmappedRole.size());
        resp.setSampleUnmappedDeptIds(unmappedDept.stream().limit(20).collect(Collectors.toList()));
        resp.setSampleUnmappedRoleIds(unmappedRole.stream().limit(20).collect(Collectors.toList()));
        return resp;
    }

    @Override
    public List<DataEaseOrgMappingDO> getOrgMappings() {
        return dataEaseOrgMappingMapper.selectList();
    }

    @Override
    public Long saveOrgMapping(Long id, Long yudaoDeptId, String dataeaseOrgId) {
        DataEaseOrgMappingDO exists = dataEaseOrgMappingMapper.selectOne(DataEaseOrgMappingDO::getYudaoDeptId, yudaoDeptId);
        if (id == null && exists != null) {
            id = exists.getId();
        }
        if (id == null) {
            DataEaseOrgMappingDO insert = DataEaseOrgMappingDO.builder()
                    .yudaoDeptId(yudaoDeptId)
                    .dataeaseOrgId(dataeaseOrgId)
                    .build();
            dataEaseOrgMappingMapper.insert(insert);
            return insert.getId();
        }
        DataEaseOrgMappingDO update = new DataEaseOrgMappingDO();
        update.setId(id);
        update.setYudaoDeptId(yudaoDeptId);
        update.setDataeaseOrgId(dataeaseOrgId);
        dataEaseOrgMappingMapper.updateById(update);
        return id;
    }

    @Override
    public void deleteOrgMapping(Long id) {
        dataEaseOrgMappingMapper.deleteById(id);
    }

    @Override
    public List<DataEaseRoleMappingDO> getRoleMappings() {
        return dataEaseRoleMappingMapper.selectList();
    }

    @Override
    public Long saveRoleMapping(Long id, Long yudaoRoleId, String dataeaseRoleId) {
        DataEaseRoleMappingDO exists = dataEaseRoleMappingMapper.selectOne(DataEaseRoleMappingDO::getYudaoRoleId, yudaoRoleId);
        if (id == null && exists != null) {
            id = exists.getId();
        }
        if (id == null) {
            DataEaseRoleMappingDO insert = DataEaseRoleMappingDO.builder()
                    .yudaoRoleId(yudaoRoleId)
                    .dataeaseRoleId(dataeaseRoleId)
                    .build();
            dataEaseRoleMappingMapper.insert(insert);
            return insert.getId();
        }
        DataEaseRoleMappingDO update = new DataEaseRoleMappingDO();
        update.setId(id);
        update.setYudaoRoleId(yudaoRoleId);
        update.setDataeaseRoleId(dataeaseRoleId);
        dataEaseRoleMappingMapper.updateById(update);
        return id;
    }

    @Override
    public void deleteRoleMapping(Long id) {
        dataEaseRoleMappingMapper.deleteById(id);
    }

    @Override
    public DataEaseMappingCheckRespDTO autoGenerateMappings() {
        List<DeptDO> depts = deptService.getDeptList(new DeptListReqVO());
        List<RoleDO> roles = roleService.getRoleList();

        String adminRoleId = StrUtil.blankToDefault(dataEaseProperties.getAdminRoleId(), "1");
        String userRoleId = StrUtil.blankToDefault(dataEaseProperties.getUserRoleId(), "2");

        int orgCount = 0, roleCount = 0;
        for (DeptDO dept : depts) {
            saveOrgMapping(null, dept.getId(), DEFAULT_DATAEASE_ORG_ID);
            orgCount++;
        }
        for (RoleDO role : roles) {
            String deRoleId = isAdminRole(role.getCode()) ? adminRoleId : userRoleId;
            saveRoleMapping(null, role.getId(), deRoleId);
            roleCount++;
        }
        log.info("[DataEaseMapping] autoGenerateMappings: {} org mappings, {} role mappings", orgCount, roleCount);
        return checkMapping();
    }

    private boolean isAdminRole(String code) {
        if (StrUtil.isBlank(code)) return false;
        String c = code.toLowerCase();
        return c.contains("super_admin") || c.contains("tenant_admin") || c.contains("admin");
    }
}
