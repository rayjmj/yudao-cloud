package cn.iocoder.yudao.module.aiquotient.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqCustomPromptPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqCustomPromptSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqCustomPromptDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.training.AqCustomPromptMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.*;

/**
 * 智能问数 自定义提示词 Service 实现类
 */
@Service
@Validated
public class AqCustomPromptServiceImpl implements AqCustomPromptService {

    @Resource
    private AqCustomPromptMapper customPromptMapper;

    @Override
    public Long createCustomPrompt(AqCustomPromptSaveReqVO createReqVO) {
        // 插入
        AqCustomPromptDO customPrompt = BeanUtils.toBean(createReqVO, AqCustomPromptDO.class);
        customPromptMapper.insert(customPrompt);
        return customPrompt.getId();
    }

    @Override
    public void updateCustomPrompt(AqCustomPromptSaveReqVO updateReqVO) {
        // 校验存在
        validateCustomPromptExists(updateReqVO.getId());
        // 更新
        AqCustomPromptDO updateObj = BeanUtils.toBean(updateReqVO, AqCustomPromptDO.class);
        customPromptMapper.updateById(updateObj);
    }

    @Override
    public void deleteCustomPrompt(Long id) {
        // 校验存在
        validateCustomPromptExists(id);
        // 删除
        customPromptMapper.deleteById(id);
    }

    private void validateCustomPromptExists(Long id) {
        if (customPromptMapper.selectById(id) == null) {
            throw exception(AQ_CUSTOM_PROMPT_NOT_EXISTS);
        }
    }

    @Override
    public AqCustomPromptDO getCustomPrompt(Long id) {
        return customPromptMapper.selectById(id);
    }

    @Override
    public PageResult<AqCustomPromptDO> getCustomPromptPage(AqCustomPromptPageReqVO pageReqVO) {
        return customPromptMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AqCustomPromptDO> getCustomPromptListByDatasourceId(Long datasourceId) {
        return customPromptMapper.selectListByDatasourceId(datasourceId);
    }

}
