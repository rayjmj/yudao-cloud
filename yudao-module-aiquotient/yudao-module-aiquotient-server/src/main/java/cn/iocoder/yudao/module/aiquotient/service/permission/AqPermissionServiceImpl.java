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
import java.util.regex.Pattern;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.AQ_PERMISSION_NOT_EXISTS;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.AQ_PERMISSION_FILTER_EXPR_INVALID;

/**
 * 智能问数 权限规则 Service 实现类
 */
@Service
@Validated
public class AqPermissionServiceImpl implements AqPermissionService {

    /**
     * filterExpr 白名单：只允许简单比较表达式，禁止 UNION / 子查询 / 注释 / 分号等危险模式
     * 合法示例：dept_id = 1、user_id = {{userId}}、status IN (0,1)、create_time > '2024-01-01'
     */
    private static final Pattern FILTER_EXPR_DANGEROUS =
            Pattern.compile("(?i)(union|select|insert|update|delete|drop|truncate|exec|execute" +
                    "|--|/\\*|;|0x|char\\s*\\(|xp_|information_schema|sys\\.)");

    @Resource
    private AqPermissionMapper permissionMapper;

    @Override
    public Long createPermission(AqPermissionSaveReqVO createReqVO) {
        validateFilterExpr(createReqVO.getFilterExpr());
        AqPermissionDO permission = BeanUtils.toBean(createReqVO, AqPermissionDO.class);
        permissionMapper.insert(permission);
        return permission.getId();
    }

    @Override
    public void updatePermission(AqPermissionSaveReqVO updateReqVO) {
        validatePermissionExists(updateReqVO.getId());
        validateFilterExpr(updateReqVO.getFilterExpr());
        AqPermissionDO updateObj = BeanUtils.toBean(updateReqVO, AqPermissionDO.class);
        permissionMapper.updateById(updateObj);
    }

    /**
     * 校验 filterExpr 不包含危险 SQL 关键字，防止间接注入
     */
    private void validateFilterExpr(String filterExpr) {
        if (filterExpr == null || filterExpr.isBlank()) return;
        if (FILTER_EXPR_DANGEROUS.matcher(filterExpr).find()) {
            throw exception(AQ_PERMISSION_FILTER_EXPR_INVALID);
        }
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
