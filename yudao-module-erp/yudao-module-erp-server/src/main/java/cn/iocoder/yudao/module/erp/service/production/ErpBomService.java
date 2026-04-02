package cn.iocoder.yudao.module.erp.service.production;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.bom.ErpBomPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomItemDO;

import java.util.List;

public interface ErpBomService {

    Long createBom(ErpBomDO bom, List<ErpBomItemDO> items);

    void updateBom(ErpBomDO bom, List<ErpBomItemDO> items);

    void deleteBom(Long id);

    ErpBomDO getBom(Long id);

    List<ErpBomItemDO> getBomItems(Long bomId);

    String generateBomNo();

    PageResult<ErpBomDO> getBomPage(ErpBomPageReqVO pageReqVO);

}
