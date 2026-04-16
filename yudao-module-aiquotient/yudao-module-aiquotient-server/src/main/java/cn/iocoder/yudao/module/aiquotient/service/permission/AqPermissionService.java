package cn.iocoder.yudao.module.aiquotient.service.permission;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo.AqPermissionPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo.AqPermissionSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.permission.AqPermissionDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 智能问数 权限规则 Service 接口
 */
public interface AqPermissionService {

    /**
     * 创建权限规则
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPermission(@Valid AqPermissionSaveReqVO createReqVO);

    /**
     * 更新权限规则
     *
     * @param updateReqVO 更新信息
     */
    void updatePermission(@Valid AqPermissionSaveReqVO updateReqVO);

    /**
     * 删除权限规则
     *
     * @param id 编号
     */
    void deletePermission(Long id);

    /**
     * 获得权限规则
     *
     * @param id 编号
     * @return 权限规则
     */
    AqPermissionDO getPermission(Long id);

    /**
     * 获得权限规则分页
     *
     * @param pageReqVO 分页查询
     * @return 权限规则分页
     */
    PageResult<AqPermissionDO> getPermissionPage(AqPermissionPageReqVO pageReqVO);

    /**
     * 获得数据源的权限规则列表
     *
     * @param datasourceId 数据源编号
     * @return 权限规则列表
     */
    List<AqPermissionDO> getPermissionListByDatasourceId(Long datasourceId);

}
