package cn.iocoder.yudao.module.aiquotient.service.permission;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo.AqPermissionPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo.AqPermissionSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.permission.AqPermissionDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.permission.AqPermissionMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.AQ_PERMISSION_NOT_EXISTS;

/**
 * 智能问数 权限规则 Service 实现类
 */
@Service
@Validated
public class AqPermissionServiceImpl implements AqPermissionService {

    @Resource
    private AqPermissionMapper permissionMapper;

    @Override
    public Long createPermission(AqPermissionSaveReqVO createReqVO) {
        AqPermissionDO permission = BeanUtils.toBean(createReqVO, AqPermissionDO.class);
        permissionMapper.insert(permission);
        return permission.getId();
    }

    @Override
    public void updatePermission(AqPermissionSaveReqVO updateReqVO) {
        // 校验存在
        validatePermissionExists(updateReqVO.getId());
        // 更新
        AqPermissionDO updateObj = BeanUtils.toBean(updateReqVO, AqPermissionDO.class);
        permissionMapper.updateById(updateObj);
    }

    @Override
    public void deletePermission(Long id) {
        // 校验存在
        validatePermissionExists(id);
        // 删除
        permissionMapper.deleteById(id);
    }

    private void validatePermissionExists(Long id) {
        if (permissionMapper.selectById(id) == null) {
            throw exception(AQ_PERMISSION_NOT_EXISTS);
        }
    }

    @Override
    public AqPermissionDO getPermission(Long id) {
        return permissionMapper.selectById(id);
    }

    @Override
    public PageResult<AqPermissionDO> getPermissionPage(AqPermissionPageReqVO pageReqVO) {
        return permissionMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AqPermissionDO> getPermissionListByDatasourceId(Long datasourceId) {
        return permissionMapper.selectListByDatasourceId(datasourceId);
    }

}
