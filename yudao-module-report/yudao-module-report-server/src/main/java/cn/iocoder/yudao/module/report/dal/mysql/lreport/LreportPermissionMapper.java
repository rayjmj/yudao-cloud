package cn.iocoder.yudao.module.report.dal.mysql.lreport;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportPermissionDO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Collection;
import java.util.List;

@Mapper
public interface LreportPermissionMapper extends BaseMapperX<LreportPermissionDO> {

    /** 查询报表的所有授权 */
    default List<LreportPermissionDO> selectByTemplateId(Long templateId) {
        return selectList(new LambdaQueryWrapperX<LreportPermissionDO>()
                .eq(LreportPermissionDO::getTemplateId, templateId));
    }

    /** 检查用户是否有指定权限（直接用户授权） */
    default boolean hasUserPermission(Long templateId, Long userId, Collection<String> permissions) {
        return selectCount(new LambdaQueryWrapperX<LreportPermissionDO>()
                .eq(LreportPermissionDO::getTemplateId, templateId)
                .eq(LreportPermissionDO::getSubjectType, "user")
                .eq(LreportPermissionDO::getSubjectId, userId)
                .in(LreportPermissionDO::getPermission, permissions)) > 0;
    }

    /** 检查角色列表是否有指定权限 */
    default boolean hasRolePermission(Long templateId, Collection<Long> roleIds, Collection<String> permissions) {
        if (roleIds == null || roleIds.isEmpty()) return false;
        return selectCount(new LambdaQueryWrapperX<LreportPermissionDO>()
                .eq(LreportPermissionDO::getTemplateId, templateId)
                .eq(LreportPermissionDO::getSubjectType, "role")
                .in(LreportPermissionDO::getSubjectId, roleIds)
                .in(LreportPermissionDO::getPermission, permissions)) > 0;
    }

    /**
     * 通过用户 ID 联查其所属角色是否有指定权限（替代 getRoles()）
     * 联查 system_user_role 表获取角色 ID，再判断权限表
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM report_lreport_permission p " +
            "WHERE p.template_id = #{templateId} " +
            "  AND p.subject_type = 'role' " +
            "  AND p.permission IN <foreach item='perm' collection='permissions' open='(' separator=',' close=')'>#{perm}</foreach> " +
            "  AND p.subject_id IN (" +
            "      SELECT role_id FROM system_user_role WHERE user_id = #{userId} AND deleted = 0" +
            "  )" +
            "</script>")
    long countRolePermissionByUserId(@Param("templateId") Long templateId,
                                     @Param("userId") Long userId,
                                     @Param("permissions") Collection<String> permissions);

    default boolean hasRolePermissionByUserId(Long templateId, Long userId, Collection<String> permissions) {
        return countRolePermissionByUserId(templateId, userId, permissions) > 0;
    }

    /** 判断用户是否拥有超管角色（code = super_admin） */
    @Select("SELECT COUNT(*) > 0 FROM system_user_role sur " +
            "JOIN system_role sr ON sr.id = sur.role_id AND sr.deleted = 0 " +
            "WHERE sur.user_id = #{userId} AND sur.deleted = 0 AND sr.code = 'super_admin'")
    boolean isUserSuperAdmin(@Param("userId") Long userId);

    /** 检查部门是否有指定权限 */
    default boolean hasDeptPermission(Long templateId, Long deptId, Collection<String> permissions) {
        if (deptId == null) return false;
        return selectCount(new LambdaQueryWrapperX<LreportPermissionDO>()
                .eq(LreportPermissionDO::getTemplateId, templateId)
                .eq(LreportPermissionDO::getSubjectType, "dept")
                .eq(LreportPermissionDO::getSubjectId, deptId)
                .in(LreportPermissionDO::getPermission, permissions)) > 0;
    }

    /** 删除报表的所有授权（删报表时级联清理） */
    default void deleteByTemplateId(Long templateId) {
        delete(new LambdaQueryWrapperX<LreportPermissionDO>()
                .eq(LreportPermissionDO::getTemplateId, templateId));
    }

    /**
     * 物理删除相同 (templateId, subjectType, subjectId) 的已软删除记录。
     * 用于在软删当前记录前，清理掉历史软删记录，防止唯一键 uk_template_subject 冲突。
     */
    @Delete("DELETE FROM lreport_permission " +
            "WHERE template_id = #{templateId} AND subject_type = #{subjectType} AND subject_id = #{subjectId} " +
            "AND deleted = 1")
    void physicalDeleteSoftDeleted(@Param("templateId") Long templateId,
                                   @Param("subjectType") String subjectType,
                                   @Param("subjectId") Long subjectId);

    /** 直接更新权限级别（不走删/加流程，避免唯一键冲突） */
    @Update("UPDATE lreport_permission SET permission = #{permission} WHERE id = #{id} AND deleted = 0")
    int updatePermission(@Param("id") Long id, @Param("permission") String permission);
}
