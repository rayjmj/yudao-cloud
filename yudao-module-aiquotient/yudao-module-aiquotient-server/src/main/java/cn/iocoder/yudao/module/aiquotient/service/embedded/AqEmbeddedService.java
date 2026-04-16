package cn.iocoder.yudao.module.aiquotient.service.embedded;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo.AqEmbeddedPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo.AqEmbeddedSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.embedded.AqEmbeddedAssistantDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 智能问数 嵌入式助手 Service 接口
 */
public interface AqEmbeddedService {

    /**
     * 创建嵌入式助手
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createEmbedded(@Valid AqEmbeddedSaveReqVO createReqVO);

    /**
     * 更新嵌入式助手
     *
     * @param updateReqVO 更新信息
     */
    void updateEmbedded(@Valid AqEmbeddedSaveReqVO updateReqVO);

    /**
     * 删除嵌入式助手
     *
     * @param id 编号
     */
    void deleteEmbedded(Long id);

    /**
     * 获得嵌入式助手
     *
     * @param id 编号
     * @return 嵌入式助手
     */
    AqEmbeddedAssistantDO getEmbedded(Long id);

    /**
     * 获得嵌入式助手分页
     *
     * @param pageReqVO 分页查询
     * @return 嵌入式助手分页
     */
    PageResult<AqEmbeddedAssistantDO> getEmbeddedPage(AqEmbeddedPageReqVO pageReqVO);

    /**
     * 获得嵌入式助手列表
     *
     * @return 嵌入式助手列表
     */
    List<AqEmbeddedAssistantDO> getEmbeddedList();

}
