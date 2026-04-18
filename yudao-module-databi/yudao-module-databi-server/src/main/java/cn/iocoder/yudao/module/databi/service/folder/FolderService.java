package cn.iocoder.yudao.module.databi.service.folder;

import cn.iocoder.yudao.module.databi.dal.dataobject.folder.FolderDO;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * DataBI 文件夹 Service 接口
 *
 * @author DataBI
 */
public interface FolderService {

    /**
     * 创建文件夹
     *
     * @param folder 文件夹信息
     * @return 编号
     */
    Long createFolder(@Valid FolderDO folder);

    /**
     * 更新文件夹
     *
     * @param folder 更新信息
     */
    void updateFolder(@Valid FolderDO folder);

    /**
     * 删除文件夹
     *
     * @param id 编号
     */
    void deleteFolder(Long id);

    /**
     * 获得文件夹树结构
     *
     * @param resourceType 资源类型
     * @return 文件夹树（每个节点包含 id, name, parentId, children）
     */
    List<Map<String, Object>> getTree(Integer resourceType);

}
