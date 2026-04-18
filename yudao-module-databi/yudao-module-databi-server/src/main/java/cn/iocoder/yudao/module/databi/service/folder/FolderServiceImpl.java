package cn.iocoder.yudao.module.databi.service.folder;

import cn.iocoder.yudao.module.databi.dal.dataobject.folder.FolderDO;
import cn.iocoder.yudao.module.databi.dal.mysql.folder.FolderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 文件夹 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class FolderServiceImpl implements FolderService {

    private static final Long ROOT_PARENT_ID = 0L;

    private final FolderMapper folderMapper;

    @Override
    public Long createFolder(FolderDO folder) {
        // 默认父文件夹为根
        if (folder.getParentId() == null) {
            folder.setParentId(ROOT_PARENT_ID);
        }
        // 校验父文件夹存在（非根目录时）
        if (!ROOT_PARENT_ID.equals(folder.getParentId())) {
            validateFolderExists(folder.getParentId());
        }
        // 校验同级目录下名称唯一
        validateFolderNameUnique(null, folder.getParentId(), folder.getResourceType(), folder.getName());
        // 插入
        folderMapper.insert(folder);
        return folder.getId();
    }

    @Override
    public void updateFolder(FolderDO folder) {
        // 校验存在
        FolderDO existing = validateFolderExists(folder.getId());
        // 校验同级目录下名称唯一
        Long parentId = folder.getParentId() != null ? folder.getParentId() : existing.getParentId();
        Integer resourceType = folder.getResourceType() != null ? folder.getResourceType() : existing.getResourceType();
        validateFolderNameUnique(folder.getId(), parentId, resourceType, folder.getName());
        // 更新
        folderMapper.updateById(folder);
    }

    @Override
    public void deleteFolder(Long id) {
        // 校验存在
        validateFolderExists(id);
        // 校验文件夹非空（有子文件夹则不允许删除）
        Long childCount = folderMapper.selectCount(new LambdaQueryWrapper<FolderDO>()
                .eq(FolderDO::getParentId, id));
        if (childCount > 0) {
            throw exception(FOLDER_NOT_EMPTY);
        }
        // TODO 校验文件夹下是否有资源（数据集、图表、仪表盘、大屏），有则不允许删除
        // 删除
        folderMapper.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> getTree(Integer resourceType) {
        // 查询该资源类型的所有文件夹
        List<FolderDO> folders = folderMapper.selectList(new LambdaQueryWrapper<FolderDO>()
                .eq(FolderDO::getResourceType, resourceType)
                .orderByAsc(FolderDO::getSort)
                .orderByAsc(FolderDO::getId));
        // 构建树结构
        return buildTree(folders, ROOT_PARENT_ID);
    }

    // ========== 内部方法 ==========

    /**
     * 递归构建文件夹树
     */
    private List<Map<String, Object>> buildTree(List<FolderDO> allFolders, Long parentId) {
        List<Map<String, Object>> tree = new ArrayList<>();
        List<FolderDO> children = allFolders.stream()
                .filter(f -> Objects.equals(f.getParentId(), parentId))
                .collect(Collectors.toList());
        for (FolderDO folder : children) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", folder.getId());
            node.put("name", folder.getName());
            node.put("parentId", folder.getParentId());
            node.put("sort", folder.getSort());
            node.put("children", buildTree(allFolders, folder.getId()));
            tree.add(node);
        }
        return tree;
    }

    private FolderDO validateFolderExists(Long id) {
        FolderDO folder = folderMapper.selectById(id);
        if (folder == null) {
            throw exception(FOLDER_NOT_EXISTS);
        }
        return folder;
    }

    private void validateFolderNameUnique(Long id, Long parentId, Integer resourceType, String name) {
        FolderDO existing = folderMapper.selectOne(new LambdaQueryWrapper<FolderDO>()
                .eq(FolderDO::getParentId, parentId)
                .eq(FolderDO::getResourceType, resourceType)
                .eq(FolderDO::getName, name));
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(FOLDER_NAME_DUPLICATE);
        }
    }

}
