package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount.ErpChartOfAccountListReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount.ErpChartOfAccountSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpChartOfAccountMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

/**
 * ERP 会计科目 Service 实现类
 */
@Service
@Validated
public class ErpChartOfAccountServiceImpl implements ErpChartOfAccountService {

    @Resource
    private ErpChartOfAccountMapper chartOfAccountMapper;

    @Override
    public Long createChartOfAccount(ErpChartOfAccountSaveReqVO createReqVO) {
        // 1. 校验科目编码唯一
        validateAccountCodeUnique(createReqVO.getAccountCode(), null);
        // 2. 校验父级科目
        validateParentAccount(createReqVO.getParentId());
        // 3. 插入
        ErpChartOfAccountDO account = BeanUtils.toBean(createReqVO, ErpChartOfAccountDO.class);
        if (account.getStatus() == null) {
            account.setStatus(0); // 默认启用
        }
        if (account.getSort() == null) {
            account.setSort(0);
        }
        chartOfAccountMapper.insert(account);
        return account.getId();
    }

    @Override
    public void updateChartOfAccount(ErpChartOfAccountSaveReqVO updateReqVO) {
        // 1. 校验存在
        validateChartOfAccountExists(updateReqVO.getId());
        // 2. 校验科目编码唯一
        validateAccountCodeUnique(updateReqVO.getAccountCode(), updateReqVO.getId());
        // 3. 校验父级科目
        if (updateReqVO.getParentId() != null && !updateReqVO.getParentId().equals(0L)) {
            validateParentAccount(updateReqVO.getParentId());
        }
        // 4. 更新
        ErpChartOfAccountDO updateObj = BeanUtils.toBean(updateReqVO, ErpChartOfAccountDO.class);
        chartOfAccountMapper.updateById(updateObj);
    }

    @Override
    public void deleteChartOfAccount(Long id) {
        // 1. 校验存在
        validateChartOfAccountExists(id);
        // 2. 校验无子科目
        if (chartOfAccountMapper.selectCountByParentId(id) > 0) {
            throw exception(CHART_OF_ACCOUNT_HAS_CHILDREN);
        }
        // 3. 删除
        chartOfAccountMapper.deleteById(id);
    }

    @Override
    public ErpChartOfAccountDO getChartOfAccount(Long id) {
        return chartOfAccountMapper.selectById(id);
    }

    @Override
    public List<ErpChartOfAccountDO> getChartOfAccountList(ErpChartOfAccountListReqVO reqVO) {
        List<ErpChartOfAccountDO> list = chartOfAccountMapper.selectListByStatus(
                reqVO != null ? reqVO.getStatus() : null);
        // 按条件过滤
        if (reqVO != null) {
            if (StrUtil.isNotBlank(reqVO.getAccountCode())) {
                list = list.stream()
                        .filter(a -> a.getAccountCode().contains(reqVO.getAccountCode()))
                        .collect(Collectors.toList());
            }
            if (StrUtil.isNotBlank(reqVO.getAccountName())) {
                list = list.stream()
                        .filter(a -> a.getAccountName().contains(reqVO.getAccountName()))
                        .collect(Collectors.toList());
            }
            if (reqVO.getRootType() != null) {
                list = list.stream()
                        .filter(a -> reqVO.getRootType().equals(a.getRootType()))
                        .collect(Collectors.toList());
            }
        }
        return list;
    }

    @Override
    public Map<Long, ErpChartOfAccountDO> getChartOfAccountMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<ErpChartOfAccountDO> list = chartOfAccountMapper.selectBatchIds(ids);
        return convertMap(list, ErpChartOfAccountDO::getId);
    }

    @Override
    public ErpChartOfAccountDO getByAccountCode(String accountCode) {
        return chartOfAccountMapper.selectByAccountCode(accountCode);
    }

    @Override
    public List<ErpChartOfAccountDO> getLeafAccountsByType(String accountType) {
        List<ErpChartOfAccountDO> all = chartOfAccountMapper.selectListByStatus(0);
        return all.stream()
                .filter(a -> !Boolean.TRUE.equals(a.getIsGroup()))
                .filter(a -> accountType.equals(a.getAccountType()))
                .collect(Collectors.toList());
    }

    // ========== 私有方法 ==========

    private void validateChartOfAccountExists(Long id) {
        if (chartOfAccountMapper.selectById(id) == null) {
            throw exception(CHART_OF_ACCOUNT_NOT_EXISTS);
        }
    }

    private void validateAccountCodeUnique(String accountCode, Long excludeId) {
        ErpChartOfAccountDO existing = chartOfAccountMapper.selectByAccountCode(accountCode);
        if (existing != null && !existing.getId().equals(excludeId)) {
            throw exception(CHART_OF_ACCOUNT_CODE_DUPLICATE, accountCode);
        }
    }

    private void validateParentAccount(Long parentId) {
        if (parentId == null || parentId == 0L) {
            return; // 顶级科目
        }
        ErpChartOfAccountDO parent = chartOfAccountMapper.selectById(parentId);
        if (parent == null) {
            throw exception(CHART_OF_ACCOUNT_PARENT_NOT_EXISTS);
        }
        if (!Boolean.TRUE.equals(parent.getIsGroup())) {
            throw exception(CHART_OF_ACCOUNT_PARENT_IS_NOT_GROUP, parent.getAccountName());
        }
    }

}
