package cn.iocoder.yudao.module.erp.dal.mysql.production;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.production.vo.bom.ErpBomPageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.production.ErpBomDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ErpBomMapper extends BaseMapperX<ErpBomDO> {

    default ErpBomDO selectByBomNo(String bomNo) {
        return selectOne(ErpBomDO::getBomNo, bomNo);
    }

    default ErpBomDO selectByProductId(Long productId) {
        return selectOne(ErpBomDO::getProductId, productId);
    }

    default PageResult<ErpBomDO> selectPage(ErpBomPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpBomDO>()
                .likeIfPresent(ErpBomDO::getBomNo, reqVO.getBomNo())
                .eqIfPresent(ErpBomDO::getProductId, reqVO.getProductId())
                .likeIfPresent(ErpBomDO::getVersion, reqVO.getVersion())
                .eqIfPresent(ErpBomDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpBomDO::getId));
    }

}
