package cn.iocoder.yudao.module.aiquotient.service.datasource;

import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourceAccessRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.AqDatasourceAccessSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceAccessDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqDatasourceAccessMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqDatasourceMapper;
import cn.iocoder.yudao.module.system.api.permission.PermissionApi;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AqDatasourceAccessServiceImpl implements AqDatasourceAccessService {

    @Resource
    private AqDatasourceAccessMapper accessMapper;
    @Resource(name = "aqDatasourceMapper")
    private AqDatasourceMapper datasourceMapper;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private PermissionApi permissionApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAccess(AqDatasourceAccessSaveReqVO reqVO) {
        accessMapper.deleteByDatasourceId(reqVO.getDatasourceId());
        AqDatasourceAccessDO access = new AqDatasourceAccessDO();
        access.setDatasourceId(reqVO.getDatasourceId());
        access.setSubjectType(reqVO.getSubjectType());
        if (reqVO.getSubjectIds() != null && !reqVO.getSubjectIds().isEmpty()) {
            access.setSubjectIds(reqVO.getSubjectIds().stream()
                    .map(String::valueOf).collect(Collectors.joining(",")));
        }
        accessMapper.insert(access);
    }

    @Override
    public AqDatasourceAccessRespVO getAccess(Long datasourceId) {
        List<AqDatasourceAccessDO> list = accessMapper.selectListByDatasourceId(datasourceId);
        AqDatasourceAccessRespVO vo = new AqDatasourceAccessRespVO();
        if (list.isEmpty()) {
            vo.setSubjectType(0);
            vo.setSubjectIds(Collections.emptyList());
            return vo;
        }
        AqDatasourceAccessDO access = list.get(0);
        vo.setSubjectType(access.getSubjectType());
        vo.setSubjectIds(parseSubjectIdList(access.getSubjectIds()));
        return vo;
    }

    @Override
    public boolean canAccess(Long datasourceId, Long userId) {
        List<AqDatasourceAccessDO> list = accessMapper.selectListByDatasourceId(datasourceId);
        if (list.isEmpty()) return true;

        AqDatasourceAccessDO access = list.get(0);
        int subjectType = access.getSubjectType() == null ? 0 : access.getSubjectType();
        if (subjectType == 0) return true;

        Set<Long> subjectIdSet = parseSubjectIdSet(access.getSubjectIds());
        if (subjectIdSet.isEmpty()) return true;

        if (subjectType == 1) return subjectIdSet.contains(userId);

        try {
            if (subjectType == 2) {
                // 反向查：拥有这些角色的用户ID集合，判断当前用户是否在其中
                Set<Long> usersWithRole = permissionApi.getUserRoleIdListByRoleIds(subjectIdSet).getCheckedData();
                return usersWithRole != null && usersWithRole.contains(userId);
            }
            if (subjectType == 3) {
                AdminUserRespDTO user = adminUserApi.getUser(userId).getCheckedData();
                return user != null && subjectIdSet.contains(user.getDeptId());
            }
        } catch (Exception e) {
            log.warn("[canAccess] 权限校验失败, userId={}, datasourceId={}: {}", userId, datasourceId, e.getMessage());
            return false;
        }
        return false;
    }

    @Override
    public List<Long> getAccessibleDatasourceIds(Long userId) {
        List<AqDatasourceDO> allDatasources = datasourceMapper.selectList(
                new LambdaQueryWrapper<AqDatasourceDO>()
                        .eq(AqDatasourceDO::getStatus, 0)
                        .eq(AqDatasourceDO::getDeleted, false));

        AdminUserRespDTO user = null;
        try {
            user = adminUserApi.getUser(userId).getCheckedData();
        } catch (Exception e) {
            log.warn("[getAccessibleDatasourceIds] 获取用户信息失败: {}", e.getMessage());
        }
        final AdminUserRespDTO finalUser = user;

        List<Long> result = new ArrayList<>();
        for (AqDatasourceDO ds : allDatasources) {
            if (canAccessWithUser(ds.getId(), userId, finalUser)) {
                result.add(ds.getId());
            }
        }
        return result;
    }

    private boolean canAccessWithUser(Long datasourceId, Long userId, AdminUserRespDTO user) {
        List<AqDatasourceAccessDO> list = accessMapper.selectListByDatasourceId(datasourceId);
        if (list.isEmpty()) return true;

        AqDatasourceAccessDO access = list.get(0);
        int subjectType = access.getSubjectType() == null ? 0 : access.getSubjectType();
        if (subjectType == 0) return true;

        Set<Long> subjectIdSet = parseSubjectIdSet(access.getSubjectIds());
        if (subjectIdSet.isEmpty()) return true;

        if (subjectType == 1) return subjectIdSet.contains(userId);
        if (subjectType == 2) {
            try {
                Set<Long> usersWithRole = permissionApi.getUserRoleIdListByRoleIds(subjectIdSet).getCheckedData();
                return usersWithRole != null && usersWithRole.contains(userId);
            } catch (Exception e) {
                log.warn("[canAccessWithUser] 角色校验失败, userId={}: {}", userId, e.getMessage());
                return false;
            }
        }
        if (subjectType == 3) return user != null && subjectIdSet.contains(user.getDeptId());
        return false;
    }

    private Set<Long> parseSubjectIdSet(String subjectIds) {
        if (subjectIds == null || subjectIds.isBlank()) return Collections.emptySet();
        Set<Long> result = new HashSet<>();
        for (String s : subjectIds.split(",")) {
            try { result.add(Long.parseLong(s.trim())); } catch (NumberFormatException ignored) {}
        }
        return result;
    }

    private List<Long> parseSubjectIdList(String subjectIds) {
        if (subjectIds == null || subjectIds.isBlank()) return Collections.emptyList();
        List<Long> result = new ArrayList<>();
        for (String s : subjectIds.split(",")) {
            try { result.add(Long.parseLong(s.trim())); } catch (NumberFormatException ignored) {}
        }
        return result;
    }

}
