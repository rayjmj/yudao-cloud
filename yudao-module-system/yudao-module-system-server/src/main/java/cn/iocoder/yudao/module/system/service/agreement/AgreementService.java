package cn.iocoder.yudao.module.system.service.agreement;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.agreement.vo.AgreementPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.agreement.vo.AgreementSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.agreement.AgreementDO;

import java.util.List;

/**
 * 系统协议 Service 接口
 */
public interface AgreementService {

    /**
     * 创建协议
     */
    Long createAgreement(AgreementSaveReqVO createReqVO);

    /**
     * 更新协议
     */
    void updateAgreement(AgreementSaveReqVO updateReqVO);

    /**
     * 删除协议
     */
    void deleteAgreement(Long id);

    /**
     * 批量删除协议
     */
    void deleteAgreementList(List<Long> ids);

    /**
     * 获得协议分页列表
     */
    PageResult<AgreementDO> getAgreementPage(AgreementPageReqVO reqVO);

    /**
     * 获得协议
     */
    AgreementDO getAgreement(Long id);

    /**
     * 根据类型获取协议（公开接口，无需登录）
     */
    AgreementDO getAgreementByType(String type);
}
