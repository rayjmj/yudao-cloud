package cn.iocoder.yudao.module.databi.service.entry;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryTaskDO;
import cn.iocoder.yudao.module.databi.dal.mysql.entry.EntryTaskMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 数据填报任务 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class EntryTaskServiceImpl implements EntryTaskService {

    private final EntryTaskMapper entryTaskMapper;

    @Override
    public Long createEntryTask(EntryTaskDO task) {
        entryTaskMapper.insert(task);
        return task.getId();
    }

    @Override
    public void updateEntryTask(EntryTaskDO task) {
        // 校验存在
        validateEntryTaskExists(task.getId());
        // 更新
        entryTaskMapper.updateById(task);
    }

    @Override
    public void deleteEntryTask(Long id) {
        // 校验存在
        validateEntryTaskExists(id);
        // 删除
        entryTaskMapper.deleteById(id);
    }

    @Override
    public EntryTaskDO getEntryTask(Long id) {
        return entryTaskMapper.selectById(id);
    }

    @Override
    public PageResult<EntryTaskDO> getEntryTaskPage(Long formId, PageParam pageParam) {
        return entryTaskMapper.selectPage(pageParam, new LambdaQueryWrapper<EntryTaskDO>()
                .eq(formId != null, EntryTaskDO::getFormId, formId)
                .orderByDesc(EntryTaskDO::getId));
    }

    // ========== 校验方法 ==========

    private EntryTaskDO validateEntryTaskExists(Long id) {
        EntryTaskDO task = entryTaskMapper.selectById(id);
        if (task == null) {
            throw exception(ENTRY_TASK_NOT_EXISTS);
        }
        return task;
    }

}
