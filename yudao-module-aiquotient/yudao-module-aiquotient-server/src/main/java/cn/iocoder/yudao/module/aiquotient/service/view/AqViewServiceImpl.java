package cn.iocoder.yudao.module.aiquotient.service.view;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.view.AqViewDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.view.AqViewMapper;
import cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

@Service
@Validated
public class AqViewServiceImpl implements AqViewService {

    @Resource
    private AqViewMapper viewMapper;

    @Override
    public Long createView(AqViewDO viewDO) {
        viewMapper.insert(viewDO);
        return viewDO.getId();
    }

    @Override
    public void updateView(AqViewDO viewDO) {
        if (viewMapper.selectById(viewDO.getId()) == null) {
            throw exception(ErrorCodeConstants.AQ_VIEW_NOT_EXISTS);
        }
        viewMapper.updateById(viewDO);
    }

    @Override
    public void deleteView(Long id) {
        if (viewMapper.selectById(id) == null) {
            throw exception(ErrorCodeConstants.AQ_VIEW_NOT_EXISTS);
        }
        viewMapper.deleteById(id);
    }

    @Override
    public AqViewDO getView(Long id) {
        return viewMapper.selectById(id);
    }

    @Override
    public List<AqViewDO> getViewListByDatasourceId(Long datasourceId) {
        return viewMapper.selectListByDatasourceId(datasourceId);
    }

}
