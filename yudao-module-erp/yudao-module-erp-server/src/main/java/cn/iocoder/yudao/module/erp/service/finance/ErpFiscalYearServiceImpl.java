package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear.ErpFiscalYearPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear.ErpFiscalYearSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalYearDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFiscalPeriodMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFiscalYearMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

/**
 * ERP 会计年度 Service 实现类
 */
@Service
@Validated
public class ErpFiscalYearServiceImpl implements ErpFiscalYearService {

    @Resource
    private ErpFiscalYearMapper fiscalYearMapper;
    @Resource
    private ErpFiscalPeriodMapper fiscalPeriodMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFiscalYear(ErpFiscalYearSaveReqVO createReqVO) {
        // 1. 校验日期不重叠
        validateDateNotOverlap(createReqVO.getStartDate(), createReqVO.getEndDate(), null);
        // 2. 插入会计年度
        ErpFiscalYearDO fiscalYear = BeanUtils.toBean(createReqVO, ErpFiscalYearDO.class);
        fiscalYear.setClosed(false);
        fiscalYearMapper.insert(fiscalYear);
        // 3. 自动生成月度会计期间
        if (Boolean.TRUE.equals(createReqVO.getAutoGeneratePeriods())) {
            generateMonthlyPeriods(fiscalYear);
        }
        return fiscalYear.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFiscalYear(ErpFiscalYearSaveReqVO updateReqVO) {
        // 1. 校验存在
        ErpFiscalYearDO existing = validateFiscalYearExists(updateReqVO.getId());
        if (Boolean.TRUE.equals(existing.getClosed())) {
            throw exception(FISCAL_YEAR_CLOSED, existing.getName());
        }
        // 2. 校验日期不重叠
        validateDateNotOverlap(updateReqVO.getStartDate(), updateReqVO.getEndDate(), updateReqVO.getId());
        // 3. 更新
        ErpFiscalYearDO updateObj = BeanUtils.toBean(updateReqVO, ErpFiscalYearDO.class);
        fiscalYearMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFiscalYear(Long id) {
        // 1. 校验存在
        validateFiscalYearExists(id);
        // 2. 删除会计期间
        List<ErpFiscalPeriodDO> periods = fiscalPeriodMapper.selectListByFiscalYearId(id);
        if (CollUtil.isNotEmpty(periods)) {
            fiscalPeriodMapper.deleteBatchIds(
                    periods.stream().map(ErpFiscalPeriodDO::getId).toList());
        }
        // 3. 删除会计年度
        fiscalYearMapper.deleteById(id);
    }

    @Override
    public ErpFiscalYearDO getFiscalYear(Long id) {
        return fiscalYearMapper.selectById(id);
    }

    @Override
    public PageResult<ErpFiscalYearDO> getFiscalYearPage(ErpFiscalYearPageReqVO pageReqVO) {
        return fiscalYearMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateFiscalYearClosed(Long id, Boolean closed) {
        ErpFiscalYearDO existing = validateFiscalYearExists(id);
        fiscalYearMapper.updateById(new ErpFiscalYearDO().setId(id).setClosed(closed));
        // 同步关闭/打开所有期间
        List<ErpFiscalPeriodDO> periods = fiscalPeriodMapper.selectListByFiscalYearId(id);
        for (ErpFiscalPeriodDO period : periods) {
            fiscalPeriodMapper.updateById(new ErpFiscalPeriodDO().setId(period.getId()).setClosed(closed));
        }
    }

    @Override
    public List<ErpFiscalPeriodDO> getFiscalPeriodListByYearId(Long fiscalYearId) {
        return fiscalPeriodMapper.selectListByFiscalYearId(fiscalYearId);
    }

    @Override
    public ErpFiscalPeriodDO getFiscalPeriodByDate(LocalDate date) {
        return fiscalPeriodMapper.selectByDate(date);
    }

    @Override
    public void updateFiscalPeriodClosed(Long periodId, Boolean closed) {
        ErpFiscalPeriodDO period = fiscalPeriodMapper.selectById(periodId);
        if (period == null) {
            throw exception(FISCAL_PERIOD_NOT_EXISTS);
        }
        fiscalPeriodMapper.updateById(new ErpFiscalPeriodDO().setId(periodId).setClosed(closed));
    }

    @Override
    public List<ErpFiscalYearDO> getFiscalYearSimpleList() {
        return fiscalYearMapper.selectList();
    }

    @Override
    public ErpFiscalPeriodDO getFiscalPeriod(Long periodId) {
        return fiscalPeriodMapper.selectById(periodId);
    }

    @Override
    public ErpFiscalPeriodDO getLastClosablePeriod() {
        // 查找未关闭且已结束的最近期间
        LocalDate today = LocalDate.now();
        List<ErpFiscalPeriodDO> periods = fiscalPeriodMapper.selectList(
                new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<ErpFiscalPeriodDO>()
                        .eq(ErpFiscalPeriodDO::getClosed, false)
                        .lt(ErpFiscalPeriodDO::getEndDate, today)
                        .orderByDesc(ErpFiscalPeriodDO::getEndDate));
        return CollUtil.isNotEmpty(periods) ? periods.get(0) : null;
    }

    // ========== 私有方法 ==========

    private ErpFiscalYearDO validateFiscalYearExists(Long id) {
        ErpFiscalYearDO fiscalYear = fiscalYearMapper.selectById(id);
        if (fiscalYear == null) {
            throw exception(FISCAL_YEAR_NOT_EXISTS);
        }
        return fiscalYear;
    }

    private void validateDateNotOverlap(LocalDate startDate, LocalDate endDate, Long excludeId) {
        List<ErpFiscalYearDO> overlaps = fiscalYearMapper.selectListByDateOverlap(startDate, endDate, excludeId);
        if (CollUtil.isNotEmpty(overlaps)) {
            throw exception(FISCAL_YEAR_DATE_OVERLAP);
        }
    }

    /**
     * 自动生成月度会计期间
     */
    private void generateMonthlyPeriods(ErpFiscalYearDO fiscalYear) {
        List<ErpFiscalPeriodDO> periods = new ArrayList<>();
        LocalDate cursor = fiscalYear.getStartDate();
        int periodNo = 1;
        while (!cursor.isAfter(fiscalYear.getEndDate())) {
            YearMonth ym = YearMonth.from(cursor);
            LocalDate periodStart = cursor;
            LocalDate periodEnd = ym.atEndOfMonth();
            // 不超过会计年度结束日期
            if (periodEnd.isAfter(fiscalYear.getEndDate())) {
                periodEnd = fiscalYear.getEndDate();
            }
            ErpFiscalPeriodDO period = ErpFiscalPeriodDO.builder()
                    .fiscalYearId(fiscalYear.getId())
                    .name(ym.getYear() + "年" + ym.getMonthValue() + "月")
                    .periodNo(periodNo++)
                    .startDate(periodStart)
                    .endDate(periodEnd)
                    .closed(false)
                    .build();
            periods.add(period);
            // 移到下个月的第一天
            cursor = periodEnd.plusDays(1);
        }
        if (CollUtil.isNotEmpty(periods)) {
            fiscalPeriodMapper.insertBatch(periods);
        }
    }

}
