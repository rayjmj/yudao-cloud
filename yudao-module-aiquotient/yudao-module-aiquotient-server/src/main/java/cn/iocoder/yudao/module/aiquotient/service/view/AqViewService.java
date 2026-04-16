package cn.iocoder.yudao.module.aiquotient.service.view;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.view.AqViewDO;

import java.util.List;

public interface AqViewService {

    Long createView(AqViewDO viewDO);

    void updateView(AqViewDO viewDO);

    void deleteView(Long id);

    AqViewDO getView(Long id);

    List<AqViewDO> getViewListByDatasourceId(Long datasourceId);

}
