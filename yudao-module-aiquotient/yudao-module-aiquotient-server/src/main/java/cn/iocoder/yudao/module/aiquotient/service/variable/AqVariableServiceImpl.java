package cn.iocoder.yudao.module.aiquotient.service.variable;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo.AqVariablePageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.variable.vo.AqVariableSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.variable.AqVariableDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.variable.AqVariableMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.*;

/**
 * 智能问数 变量 Service 实现类
 */
@Service
@Validated
@Slf4j
public class AqVariableServiceImpl implements AqVariableService {

    @Resource
    private AqVariableMapper variableMapper;

    @Override
    public Long createVariable(AqVariableSaveReqVO createReqVO) {
        // 校验名称唯一
        validateNameUnique(null, createReqVO.getName());
        // 插入
        AqVariableDO variable = BeanUtils.toBean(createReqVO, AqVariableDO.class);
        variableMapper.insert(variable);
        return variable.getId();
    }

    @Override
    public void updateVariable(AqVariableSaveReqVO updateReqVO) {
        // 校验存在
        validateVariableExists(updateReqVO.getId());
        // 校验名称唯一
        validateNameUnique(updateReqVO.getId(), updateReqVO.getName());
        // 更新
        AqVariableDO updateObj = BeanUtils.toBean(updateReqVO, AqVariableDO.class);
        variableMapper.updateById(updateObj);
    }

    @Override
    public void deleteVariable(Long id) {
        // 校验存在
        validateVariableExists(id);
        // 删除
        variableMapper.deleteById(id);
    }

    @Override
    public AqVariableDO getVariable(Long id) {
        return variableMapper.selectById(id);
    }

    @Override
    public PageResult<AqVariableDO> getVariablePage(AqVariablePageReqVO pageReqVO) {
        return variableMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AqVariableDO> getVariableListByDatasourceId(Long datasourceId) {
        return variableMapper.selectListByDatasourceId(datasourceId);
    }

    private void validateVariableExists(Long id) {
        AqVariableDO variable = variableMapper.selectById(id);
        if (variable == null) {
            throw exception(AQ_VARIABLE_NOT_EXISTS);
        }
    }

    private void validateNameUnique(Long id, String name) {
        AqVariableDO variable = variableMapper.selectByName(name);
        if (variable == null) {
            return;
        }
        if (id == null) { // 新增时，已存在同名
            throw exception(AQ_VARIABLE_NAME_DUPLICATE);
        }
        if (!variable.getId().equals(id)) { // 更新时，其他记录同名
            throw exception(AQ_VARIABLE_NAME_DUPLICATE);
        }
    }

}
