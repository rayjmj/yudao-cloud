package cn.iocoder.yudao.module.databi.service.permission;

import cn.iocoder.yudao.module.databi.dal.dataobject.permission.ColumnPermissionDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.permission.DatabiPermissionDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.permission.RowPermissionDO;

import java.util.List;

/**
 * DataBI 权限 Service 接口
 *
 * @author DataBI
 */
public interface DatabiPermissionService {

    /**
     * 批量保存权限记录
     *
     * @param permissions 权限列表
     */
    void saveBatch(List<DatabiPermissionDO> permissions);

    /**
     * 获得指定资源的权限列表
     *
     * @param resourceType 资源类型
     * @param resourceId 资源编号
     * @return 权限列表
     */
    List<DatabiPermissionDO> getList(Integer resourceType, Long resourceId);

    /**
     * 删除权限记录
     *
     * @param id 编号
     */
    void delete(Long id);

    /**
     * 批量保存行权限
     *
     * @param permissions 行权限列表
     */
    void saveRowPermissionBatch(List<RowPermissionDO> permissions);

    /**
     * 批量保存列权限
     *
     * @param permissions 列权限列表
     */
    void saveColumnPermissionBatch(List<ColumnPermissionDO> permissions);

    /**
     * 检查用户是否有资源权限
     *
     * @param resourceType 资源类型
     * @param resourceId 资源编号
     * @param userId 用户编号
     * @return 是否有权限
     */
    boolean checkPermission(Integer resourceType, Long resourceId, Long userId);

}
