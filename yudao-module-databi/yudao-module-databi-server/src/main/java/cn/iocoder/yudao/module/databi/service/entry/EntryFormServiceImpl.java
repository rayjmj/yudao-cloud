package cn.iocoder.yudao.module.databi.service.entry;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryFormDO;
import cn.iocoder.yudao.module.databi.dal.mysql.entry.EntryFormMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 数据填报表单 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class EntryFormServiceImpl implements EntryFormService {

    /**
     * 状态：草稿
     */
    private static final int STATUS_DRAFT = 0;
    /**
     * 状态：已发布
     */
    private static final int STATUS_PUBLISHED = 1;

    private final EntryFormMapper entryFormMapper;

    @Override
    public Long createEntryForm(EntryFormDO form) {
        // 默认草稿状态
        if (form.getStatus() == null) {
            form.setStatus(STATUS_DRAFT);
        }
        entryFormMapper.insert(form);
        return form.getId();
    }

    @Override
    public void updateEntryForm(EntryFormDO form) {
        // 校验存在
        validateEntryFormExists(form.getId());
        // 更新
        entryFormMapper.updateById(form);
    }

    @Override
    public void deleteEntryForm(Long id) {
        // 校验存在
        validateEntryFormExists(id);
        // 删除
        entryFormMapper.deleteById(id);
    }

    @Override
    public EntryFormDO getEntryForm(Long id) {
        return entryFormMapper.selectById(id);
    }

    @Override
    public PageResult<EntryFormDO> getEntryFormPage(PageParam pageParam) {
        return entryFormMapper.selectPage(pageParam, new LambdaQueryWrapperX<EntryFormDO>()
                .orderByDesc(EntryFormDO::getId));
    }

    @Override
    public void publish(Long id) {
        EntryFormDO form = validateEntryFormExists(id);
        form.setStatus(STATUS_PUBLISHED);
        entryFormMapper.updateById(form);
    }

    // ========== 校验方法 ==========

    private EntryFormDO validateEntryFormExists(Long id) {
        EntryFormDO form = entryFormMapper.selectById(id);
        if (form == null) {
            throw exception(ENTRY_FORM_NOT_EXISTS);
        }
        return form;
    }

}
