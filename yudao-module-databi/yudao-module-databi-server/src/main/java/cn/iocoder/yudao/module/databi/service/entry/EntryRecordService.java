package cn.iocoder.yudao.module.databi.service.entry;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryRecordDO;

import java.util.Map;

/**
 * DataBI 数据填报记录 Service 接口
 *
 * @author DataBI
 */
public interface EntryRecordService {

    /**
     * 提交填报数据
     *
     * @param taskId     任务编号
     * @param formId     表单编号
     * @param submitData 提交数据
     * @param userId     用户编号
     * @return 记录编号
     */
    Long submit(Long taskId, Long formId, Map<String, Object> submitData, Long userId);

    /**
     * 获得填报记录分页（按任务编号）
     *
     * @param taskId    任务编号（可选）
     * @param formId    表单编号（可选）
     * @param pageParam 分页参数
     * @return 填报记录分页
     */
    PageResult<EntryRecordDO> getPage(Long taskId, Long formId, PageParam pageParam);

}
