package cn.iocoder.yudao.module.aiquotient.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqCustomPromptPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqCustomPromptSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqCustomPromptDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 智能问数 自定义提示词 Service 接口
 */
public interface AqCustomPromptService {

    /**
     * 创建自定义提示词
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomPrompt(@Valid AqCustomPromptSaveReqVO createReqVO);

    /**
     * 更新自定义提示词
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomPrompt(@Valid AqCustomPromptSaveReqVO updateReqVO);

    /**
     * 删除自定义提示词
     *
     * @param id 编号
     */
    void deleteCustomPrompt(Long id);

    /**
     * 获得自定义提示词
     *
     * @param id 编号
     * @return 自定义提示词
     */
    AqCustomPromptDO getCustomPrompt(Long id);

    /**
     * 获得自定义提示词分页
     *
     * @param pageReqVO 分页查询
     * @return 自定义提示词分页
     */
    PageResult<AqCustomPromptDO> getCustomPromptPage(AqCustomPromptPageReqVO pageReqVO);

    /**
     * 获得数据源的自定义提示词列表（启用状态）
     *
     * @param datasourceId 数据源编号
     * @return 自定义提示词列表
     */
    List<AqCustomPromptDO> getCustomPromptListByDatasourceId(Long datasourceId);

}
