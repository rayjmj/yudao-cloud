package cn.iocoder.yudao.module.databi.service.permission;

import cn.iocoder.yudao.module.databi.dal.dataobject.permission.ColumnPermissionDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.permission.DatabiPermissionDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.permission.RowPermissionDO;
import cn.iocoder.yudao.module.databi.dal.mysql.permission.ColumnPermissionMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.permission.DatabiPermissionMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.permission.RowPermissionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 权限 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class DatabiPermissionServiceImpl implements DatabiPermissionService {

    private final DatabiPermissionMapper databiPermissionMapper;
    private final RowPermissionMapper rowPermissionMapper;
    private final ColumnPermissionMapper columnPermissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(List<DatabiPermissionDO> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return;
        }
        // 按资源清除旧权限
        DatabiPermissionDO first = permissions.get(0);
        databiPermissionMapper.delete(new LambdaQueryWrapper<DatabiPermissionDO>()
                .eq(DatabiPermissionDO::getResourceType, first.getResourceType())
                .eq(DatabiPermissionDO::getResourceId, first.getResourceId()));
        // 批量插入
        for (DatabiPermissionDO permission : permissions) {
            databiPermissionMapper.insert(permission);
        }
    }

    @Override
    public List<DatabiPermissionDO> getList(Integer resourceType, Long resourceId) {
        return databiPermissionMapper.selectList(new LambdaQueryWrapper<DatabiPermissionDO>()
                .eq(DatabiPermissionDO::getResourceType, resourceType)
                .eq(DatabiPermissionDO::getResourceId, resourceId)
                .orderByDesc(DatabiPermissionDO::getId));
    }

    @Override
    public void delete(Long id) {
        // 校验存在
        if (databiPermissionMapper.selectById(id) == null) {
            throw exception(PERMISSION_NOT_EXISTS);
        }
        databiPermissionMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRowPermissionBatch(List<RowPermissionDO> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return;
        }
        // 按数据集和授权对象清除旧行权限
        RowPermissionDO first = permissions.get(0);
        rowPermissionMapper.delete(new LambdaQueryWrapper<RowPermissionDO>()
                .eq(RowPermissionDO::getDatasetId, first.getDatasetId())
                .eq(RowPermissionDO::getGrantType, first.getGrantType())
                .eq(RowPermissionDO::getGrantId, first.getGrantId()));
        // 批量插入
        for (RowPermissionDO permission : permissions) {
            rowPermissionMapper.insert(permission);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveColumnPermissionBatch(List<ColumnPermissionDO> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return;
        }
        // 按数据集和授权对象清除旧列权限
        ColumnPermissionDO first = permissions.get(0);
        columnPermissionMapper.delete(new LambdaQueryWrapper<ColumnPermissionDO>()
                .eq(ColumnPermissionDO::getDatasetId, first.getDatasetId())
                .eq(ColumnPermissionDO::getGrantType, first.getGrantType())
                .eq(ColumnPermissionDO::getGrantId, first.getGrantId()));
        // 批量插入
        for (ColumnPermissionDO permission : permissions) {
            columnPermissionMapper.insert(permission);
        }
    }

    @Override
    public boolean checkPermission(Integer resourceType, Long resourceId, Long userId) {
        // 查询用户是否有直接授权
        Long count = databiPermissionMapper.selectCount(new LambdaQueryWrapper<DatabiPermissionDO>()
                .eq(DatabiPermissionDO::getResourceType, resourceType)
                .eq(DatabiPermissionDO::getResourceId, resourceId)
                .eq(DatabiPermissionDO::getGrantType, "user")
                .eq(DatabiPermissionDO::getGrantId, userId));
        if (count > 0) {
            return true;
        }
        // TODO 检查角色/部门级别的授权（需结合系统权限模块）
        // 暂时返回 false，后续结合 AdminUserApi 和 RoleApi 完善
        return false;
    }

}
