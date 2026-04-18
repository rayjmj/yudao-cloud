package cn.iocoder.yudao.module.databi.service.entry;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryFormDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryRecordDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryTaskDO;
import cn.iocoder.yudao.module.databi.dal.mysql.entry.EntryRecordMapper;
import cn.iocoder.yudao.module.databi.engine.entry.EntryFormExecutor;
import cn.iocoder.yudao.module.databi.service.datasource.DatasourceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 数据填报记录 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class EntryRecordServiceImpl implements EntryRecordService {

    /**
     * 写入状态：成功
     */
    private static final int WRITE_STATUS_SUCCESS = 1;
    /**
     * 写入状态：失败
     */
    private static final int WRITE_STATUS_FAILED = 2;

    private final EntryRecordMapper entryRecordMapper;
    private final EntryFormService entryFormService;
    private final EntryTaskService entryTaskService;
    private final DatasourceService datasourceService;
    private final EntryFormExecutor entryFormExecutor;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(Long taskId, Long formId, Map<String, Object> submitData, Long userId) {
        // 1. 校验表单存在
        EntryFormDO form = entryFormService.getEntryForm(formId);
        if (form == null) {
            throw exception(ENTRY_FORM_NOT_EXISTS);
        }

        // 2. 校验任务存在并且未截止
        if (taskId != null) {
            EntryTaskDO task = entryTaskService.getEntryTask(taskId);
            if (task == null) {
                throw exception(ENTRY_TASK_NOT_EXISTS);
            }
            if (task.getEndTime() != null && LocalDateTime.now().isAfter(task.getEndTime())) {
                throw exception(ENTRY_TASK_EXPIRED);
            }
        }

        // 3. 创建填报记录
        EntryRecordDO record = EntryRecordDO.builder()
                .taskId(taskId)
                .formId(formId)
                .submitData(submitData)
                .submitUserId(userId)
                .submitTime(LocalDateTime.now())
                .build();

        // 4. 执行数据写回
        try {
            DatasourceDO datasource = datasourceService.getDatasource(form.getDatasourceId());
            entryFormExecutor.execute(form, datasource, submitData);
            record.setWriteStatus(WRITE_STATUS_SUCCESS);
            record.setWriteMessage("写回成功");
        } catch (Exception e) {
            log.error("[submit][填报表单({}) 数据写回失败]", formId, e);
            record.setWriteStatus(WRITE_STATUS_FAILED);
            record.setWriteMessage("写回失败: " + e.getMessage());
        }

        // 5. 保存记录
        entryRecordMapper.insert(record);

        // 6. 如果写回失败，抛出异常（记录已保存，方便排查）
        if (WRITE_STATUS_FAILED == record.getWriteStatus()) {
            throw exception(ENTRY_WRITE_BACK_FAILED);
        }

        return record.getId();
    }

    @Override
    public PageResult<EntryRecordDO> getPage(Long taskId, Long formId, PageParam pageParam) {
        return entryRecordMapper.selectPage(pageParam, new LambdaQueryWrapper<EntryRecordDO>()
                .eq(taskId != null, EntryRecordDO::getTaskId, taskId)
                .eq(formId != null, EntryRecordDO::getFormId, formId)
                .orderByDesc(EntryRecordDO::getId));
    }

}
