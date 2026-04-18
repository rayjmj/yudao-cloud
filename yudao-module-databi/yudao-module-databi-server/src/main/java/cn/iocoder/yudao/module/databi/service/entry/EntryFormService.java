package cn.iocoder.yudao.module.databi.service.entry;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.entry.EntryFormDO;

import jakarta.validation.Valid;

/**
 * DataBI 数据填报表单 Service 接口
 *
 * @author DataBI
 */
public interface EntryFormService {

    /**
     * 创建填报表单
     *
     * @param form 表单信息
     * @return 编号
     */
    Long createEntryForm(@Valid EntryFormDO form);

    /**
     * 更新填报表单
     *
     * @param form 更新信息
     */
    void updateEntryForm(@Valid EntryFormDO form);

    /**
     * 删除填报表单
     *
     * @param id 编号
     */
    void deleteEntryForm(Long id);

    /**
     * 获得填报表单
     *
     * @param id 编号
     * @return 填报表单
     */
    EntryFormDO getEntryForm(Long id);

    /**
     * 获得填报表单分页
     *
     * @param pageParam 分页参数
     * @return 填报表单分页
     */
    PageResult<EntryFormDO> getEntryFormPage(PageParam pageParam);

    /**
     * 发布填报表单
     *
     * @param id 编号
     */
    void publish(Long id);

}
