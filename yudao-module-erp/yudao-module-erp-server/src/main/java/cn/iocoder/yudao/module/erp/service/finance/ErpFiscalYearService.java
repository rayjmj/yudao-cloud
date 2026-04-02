package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear.ErpFiscalYearPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear.ErpFiscalYearSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalYearDO;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

/**
 * ERP 会计年度 Service 接口
 */
public interface ErpFiscalYearService {

    /**
     * 创建会计年度
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFiscalYear(@Valid ErpFiscalYearSaveReqVO createReqVO);

    /**
     * 更新会计年度
     *
     * @param updateReqVO 更新信息
     */
    void updateFiscalYear(@Valid ErpFiscalYearSaveReqVO updateReqVO);

    /**
     * 删除会计年度
     *
     * @param id 编号
     */
    void deleteFiscalYear(Long id);

    /**
     * 获得会计年度
     *
     * @param id 编号
     * @return 会计年度
     */
    ErpFiscalYearDO getFiscalYear(Long id);

    /**
     * 获得会计年度分页
     *
     * @param pageReqVO 分页查询
     * @return 会计年度分页
     */
    PageResult<ErpFiscalYearDO> getFiscalYearPage(ErpFiscalYearPageReqVO pageReqVO);

    /**
     * 关闭/打开会计年度
     *
     * @param id 编号
     * @param closed 是否关闭
     */
    void updateFiscalYearClosed(Long id, Boolean closed);

    /**
     * 获得会计年度下的会计期间列表
     *
     * @param fiscalYearId 会计年度编号
     * @return 会计期间列表
     */
    List<ErpFiscalPeriodDO> getFiscalPeriodListByYearId(Long fiscalYearId);

    /**
     * 根据日期查找所在会计期间
     *
     * @param date 日期
     * @return 会计期间
     */
    ErpFiscalPeriodDO getFiscalPeriodByDate(LocalDate date);

    /**
     * 关闭/打开会计期间
     *
     * @param periodId 期间编号
     * @param closed 是否关闭
     */
    void updateFiscalPeriodClosed(Long periodId, Boolean closed);

    /**
     * 获得所有会计年度列表（简单列表，用于下拉框）
     *
     * @return 会计年度列表
     */
    List<ErpFiscalYearDO> getFiscalYearSimpleList();

    /**
     * 获得会计期间
     *
     * @param periodId 期间编号
     * @return 会计期间
     */
    ErpFiscalPeriodDO getFiscalPeriod(Long periodId);

    /**
     * 获得上一个可结转的会计期间（未关闭且已结束的最近期间）
     *
     * @return 会计期间，如果没有则返回 null
     */
    ErpFiscalPeriodDO getLastClosablePeriod();

}
