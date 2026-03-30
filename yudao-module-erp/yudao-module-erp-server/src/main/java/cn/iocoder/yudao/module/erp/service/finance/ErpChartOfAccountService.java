package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount.ErpChartOfAccountListReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount.ErpChartOfAccountSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * ERP 会计科目 Service 接口
 */
public interface ErpChartOfAccountService {

    /**
     * 创建会计科目
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createChartOfAccount(@Valid ErpChartOfAccountSaveReqVO createReqVO);

    /**
     * 更新会计科目
     *
     * @param updateReqVO 更新信息
     */
    void updateChartOfAccount(@Valid ErpChartOfAccountSaveReqVO updateReqVO);

    /**
     * 删除会计科目
     *
     * @param id 编号
     */
    void deleteChartOfAccount(Long id);

    /**
     * 获得会计科目
     *
     * @param id 编号
     * @return 会计科目
     */
    ErpChartOfAccountDO getChartOfAccount(Long id);

    /**
     * 获得会计科目列表
     *
     * @param reqVO 查询条件
     * @return 会计科目列表
     */
    List<ErpChartOfAccountDO> getChartOfAccountList(ErpChartOfAccountListReqVO reqVO);

    /**
     * 获得会计科目 Map
     *
     * @param ids 编号集合
     * @return 会计科目 Map
     */
    Map<Long, ErpChartOfAccountDO> getChartOfAccountMap(Collection<Long> ids);

    /**
     * 根据科目编码获得会计科目
     *
     * @param accountCode 科目编码
     * @return 会计科目
     */
    ErpChartOfAccountDO getByAccountCode(String accountCode);

    /**
     * 获得指定科目类型的叶子科目列表（可直接过账的科目）
     *
     * @param accountType 科目类型
     * @return 叶子科目列表
     */
    List<ErpChartOfAccountDO> getLeafAccountsByType(String accountType);

}
