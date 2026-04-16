package cn.iocoder.yudao.module.aiquotient.service.embedded;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo.AqEmbeddedPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.embedded.vo.AqEmbeddedSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.embedded.AqEmbeddedAssistantDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.embedded.AqEmbeddedAssistantMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.AQ_EMBEDDED_NOT_EXISTS;

/**
 * 智能问数 嵌入式助手 Service 实现类
 */
@Service
@Validated
public class AqEmbeddedServiceImpl implements AqEmbeddedService {

    @Resource
    private AqEmbeddedAssistantMapper embeddedAssistantMapper;

    @Override
    public Long createEmbedded(AqEmbeddedSaveReqVO createReqVO) {
        AqEmbeddedAssistantDO embedded = BeanUtils.toBean(createReqVO, AqEmbeddedAssistantDO.class);
        embeddedAssistantMapper.insert(embedded);
        return embedded.getId();
    }

    @Override
    public void updateEmbedded(AqEmbeddedSaveReqVO updateReqVO) {
        // 校验存在
        validateEmbeddedExists(updateReqVO.getId());
        // 更新
        AqEmbeddedAssistantDO updateObj = BeanUtils.toBean(updateReqVO, AqEmbeddedAssistantDO.class);
        embeddedAssistantMapper.updateById(updateObj);
    }

    @Override
    public void deleteEmbedded(Long id) {
        // 校验存在
        validateEmbeddedExists(id);
        // 删除
        embeddedAssistantMapper.deleteById(id);
    }

    private void validateEmbeddedExists(Long id) {
        if (embeddedAssistantMapper.selectById(id) == null) {
            throw exception(AQ_EMBEDDED_NOT_EXISTS);
        }
    }

    @Override
    public AqEmbeddedAssistantDO getEmbedded(Long id) {
        return embeddedAssistantMapper.selectById(id);
    }

    @Override
    public PageResult<AqEmbeddedAssistantDO> getEmbeddedPage(AqEmbeddedPageReqVO pageReqVO) {
        return embeddedAssistantMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AqEmbeddedAssistantDO> getEmbeddedList() {
        return embeddedAssistantMapper.selectList();
    }

}
