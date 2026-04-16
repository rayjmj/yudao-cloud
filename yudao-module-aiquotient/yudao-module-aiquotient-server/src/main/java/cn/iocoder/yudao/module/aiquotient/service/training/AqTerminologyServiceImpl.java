package cn.iocoder.yudao.module.aiquotient.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTerminologyPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTerminologySaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTerminologyDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.training.AqTerminologyMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.AQ_TERMINOLOGY_NOT_EXISTS;

/**
 * 智能问数 业务术语 Service 实现类
 */
@Service
@Validated
public class AqTerminologyServiceImpl implements AqTerminologyService {

    @Resource
    private AqTerminologyMapper terminologyMapper;

    @Override
    public Long createTerminology(AqTerminologySaveReqVO createReqVO) {
        // 插入
        AqTerminologyDO terminology = BeanUtils.toBean(createReqVO, AqTerminologyDO.class);
        terminologyMapper.insert(terminology);
        return terminology.getId();
    }

    @Override
    public void updateTerminology(AqTerminologySaveReqVO updateReqVO) {
        // 校验存在
        validateTerminologyExists(updateReqVO.getId());
        // 更新
        AqTerminologyDO updateObj = BeanUtils.toBean(updateReqVO, AqTerminologyDO.class);
        terminologyMapper.updateById(updateObj);
    }

    @Override
    public void deleteTerminology(Long id) {
        // 校验存在
        validateTerminologyExists(id);
        // 删除
        terminologyMapper.deleteById(id);
    }

    private void validateTerminologyExists(Long id) {
        AqTerminologyDO terminology = terminologyMapper.selectById(id);
        if (terminology == null) {
            throw exception(AQ_TERMINOLOGY_NOT_EXISTS);
        }
    }

    @Override
    public AqTerminologyDO getTerminology(Long id) {
        return terminologyMapper.selectById(id);
    }

    @Override
    public PageResult<AqTerminologyDO> getTerminologyPage(AqTerminologyPageReqVO pageReqVO) {
        return terminologyMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AqTerminologyDO> getTerminologyListByDatasourceId(Long datasourceId) {
        return terminologyMapper.selectListByDatasourceId(datasourceId);
    }

}
