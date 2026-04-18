package cn.iocoder.yudao.module.databi.service.entry;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryTaskDO;

import jakarta.validation.Valid;

/**
 * DataBI 数据填报任务 Service 接口
 *
 * @author DataBI
 */
public interface EntryTaskService {

    /**
     * 创建填报任务
     *
     * @param task 任务信息
     * @return 编号
     */
    Long createEntryTask(@Valid EntryTaskDO task);

    /**
     * 更新填报任务
     *
     * @param task 更新信息
     */
    void updateEntryTask(@Valid EntryTaskDO task);

    /**
     * 删除填报任务
     *
     * @param id 编号
     */
    void deleteEntryTask(Long id);

    /**
     * 获得填报任务
     *
     * @param id 编号
     * @return 填报任务
     */
    EntryTaskDO getEntryTask(Long id);

    /**
     * 获得填报任务分页（按表单编号）
     *
     * @param formId    表单编号
     * @param pageParam 分页参数
     * @return 填报任务分页
     */
    PageResult<EntryTaskDO> getEntryTaskPage(Long formId, PageParam pageParam);

}
