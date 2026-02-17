package cn.iocoder.yudao.module.system.dal.mysql.agreement;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.agreement.vo.AgreementPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.agreement.AgreementDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AgreementMapper extends BaseMapperX<AgreementDO> {

    default PageResult<AgreementDO> selectPage(AgreementPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AgreementDO>()
                .likeIfPresent(AgreementDO::getTitle, reqVO.getTitle())
                .eqIfPresent(AgreementDO::getType, reqVO.getType())
                .orderByDesc(AgreementDO::getId));
    }

    default AgreementDO selectByType(String type) {
        return selectOne(AgreementDO::getType, type);
    }
}
