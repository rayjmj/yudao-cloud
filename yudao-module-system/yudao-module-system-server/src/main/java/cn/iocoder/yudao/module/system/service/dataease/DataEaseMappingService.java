package cn.iocoder.yudao.module.system.service.dataease;

import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseMappingCheckRespDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseOrgMappingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseRoleMappingDO;

import java.util.List;

public interface DataEaseMappingService {

    DataEaseMappingCheckRespDTO checkMapping();

    List<DataEaseOrgMappingDO> getOrgMappings();

    Long saveOrgMapping(Long id, Long yudaoDeptId, String dataeaseOrgId);

    void deleteOrgMapping(Long id);

    List<DataEaseRoleMappingDO> getRoleMappings();

    Long saveRoleMapping(Long id, Long yudaoRoleId, String dataeaseRoleId);

    void deleteRoleMapping(Long id);

    /**
     * 根据当前租户的组织架构和角色，自动生成部门→组织、角色→角色的映射关系。
     * 全量同步时会自动使用这些映射。
     */
    DataEaseMappingCheckRespDTO autoGenerateMappings();
}
