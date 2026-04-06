package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.api.attendance.BpmAttendanceApi;
import cn.iocoder.yudao.module.bpm.api.attendance.dto.BpmAttendanceMonthlySummaryDTO;
import cn.iocoder.yudao.module.bpm.enums.task.BpmTaskStatusEnum;
import cn.iocoder.yudao.module.crm.api.incentive.CrmIncentiveApi;
import cn.iocoder.yudao.module.crm.api.incentive.dto.CrmCommissionSummaryDTO;
import cn.iocoder.yudao.module.erp.api.finance.ErpOaFinanceApi;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpIntegratedJournalCreateReqDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.dal.mysql.hr.*;
import cn.iocoder.yudao.module.system.framework.config.HrFinanceProperties;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class HrSalaryServiceImpl implements HrSalaryService {
    @Resource
    private HrSalaryStructureMapper structureMapper;
    @Resource
    private HrSalaryItemMapper itemMapper;
    @Resource
    private HrSocialInsuranceSchemeMapper insuranceSchemeMapper;
    @Resource
    private HrEmployeeSalaryMapper employeeSalaryMapper;
    @Resource
    private HrSalaryRecordMapper recordMapper;
    @Resource
    private HrSalaryRecordItemMapper recordItemMapper;
    @Resource
    private ErpOaFinanceApi erpOaFinanceApi;
    @Resource
    private BpmAttendanceApi bpmAttendanceApi;
    @Resource
    private CrmIncentiveApi crmIncentiveApi;
    @Resource
    private HrEmployeeMapper employeeMapper;
    @Resource
    private HrFinanceProperties hrFinanceProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createStructure(HrSalaryStructureDO structure, List<HrSalaryItemDO> items) {
        structureMapper.insert(structure);
        if (items != null) {
            items.forEach(item -> {
                item.setStructureId(structure.getId());
                itemMapper.insert(item);
            });
        }
        return structure.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStructure(HrSalaryStructureDO structure, List<HrSalaryItemDO> items) {
        if (structureMapper.selectById(structure.getId()) == null) throw exception(HR_SALARY_STRUCTURE_NOT_EXISTS);
        structureMapper.updateById(structure);
        if (items != null) {
            itemMapper.deleteByStructureId(structure.getId());
            items.forEach(item -> {
                item.setStructureId(structure.getId());
                itemMapper.insert(item);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStructure(Long id) {
        if (structureMapper.selectById(id) == null) throw exception(HR_SALARY_STRUCTURE_NOT_EXISTS);
        structureMapper.deleteById(id);
        itemMapper.deleteByStructureId(id);
    }

    @Override
    public HrSalaryStructureDO getStructure(Long id) {
        return structureMapper.selectById(id);
    }

    @Override
    public PageResult<HrSalaryStructureDO> getStructurePage(Integer pageNo, Integer pageSize, String name, Integer status) {
        return structureMapper.selectPage(pageNo, pageSize, name, status);
    }

    @Override
    public List<HrSalaryItemDO> getItemList(Long structureId) {
        return itemMapper.selectListByStructureId(structureId);
    }

    @Override
    public Long createInsuranceScheme(HrSocialInsuranceSchemeDO scheme) {
        insuranceSchemeMapper.insert(scheme);
        return scheme.getId();
    }

    @Override
    public void updateInsuranceScheme(HrSocialInsuranceSchemeDO scheme) {
        if (insuranceSchemeMapper.selectById(scheme.getId()) == null) throw exception(HR_SOCIAL_INSURANCE_SCHEME_NOT_EXISTS);
        insuranceSchemeMapper.updateById(scheme);
    }

    @Override
    public void deleteInsuranceScheme(Long id) {
        if (insuranceSchemeMapper.selectById(id) == null) throw exception(HR_SOCIAL_INSURANCE_SCHEME_NOT_EXISTS);
        insuranceSchemeMapper.deleteById(id);
    }

    @Override
    public HrSocialInsuranceSchemeDO getInsuranceScheme(Long id) {
        return insuranceSchemeMapper.selectById(id);
    }

    @Override
    public PageResult<HrSocialInsuranceSchemeDO> getInsuranceSchemePage(Integer pageNo, Integer pageSize, String name, String city, Integer status) {
        return insuranceSchemeMapper.selectPage(pageNo, pageSize, name, city, status);
    }

    @Override
    public Long createEmployeeSalary(HrEmployeeSalaryDO employeeSalary) {
        employeeSalaryMapper.insert(employeeSalary);
        return employeeSalary.getId();
    }

    @Override
    public void updateEmployeeSalary(HrEmployeeSalaryDO employeeSalary) {
        if (employeeSalaryMapper.selectById(employeeSalary.getId()) == null) throw exception(HR_EMPLOYEE_SALARY_NOT_EXISTS);
        employeeSalaryMapper.updateById(employeeSalary);
    }

    @Override
    public void deleteEmployeeSalary(Long id) {
        if (employeeSalaryMapper.selectById(id) == null) throw exception(HR_EMPLOYEE_SALARY_NOT_EXISTS);
        employeeSalaryMapper.deleteById(id);
    }

    @Override
    public HrEmployeeSalaryDO getEmployeeSalary(Long id) {
        return employeeSalaryMapper.selectById(id);
    }

    @Override
    public PageResult<HrEmployeeSalaryDO> getEmployeeSalaryPage(Integer pageNo, Integer pageSize, Long employeeId) {
        return employeeSalaryMapper.selectPage(pageNo, pageSize, employeeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSalaryRecord(HrSalaryRecordDO record, List<HrSalaryRecordItemDO> items) {
        recordMapper.insert(record);
        if (items != null) {
            items.forEach(item -> {
                item.setRecordId(record.getId());
                recordItemMapper.insert(item);
            });
        }
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSalaryRecord(HrSalaryRecordDO record, List<HrSalaryRecordItemDO> items) {
        if (recordMapper.selectById(record.getId()) == null) throw exception(HR_SALARY_RECORD_NOT_EXISTS);
        recordMapper.updateById(record);
        if (items != null) {
            recordItemMapper.deleteByRecordId(record.getId());
            items.forEach(item -> {
                item.setRecordId(record.getId());
                recordItemMapper.insert(item);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSalaryRecord(Long id) {
        if (recordMapper.selectById(id) == null) throw exception(HR_SALARY_RECORD_NOT_EXISTS);
        recordMapper.deleteById(id);
        recordItemMapper.deleteByRecordId(id);
    }

    @Override
    public HrSalaryRecordDO getSalaryRecord(Long id) {
        return recordMapper.selectById(id);
    }

    @Override
    public PageResult<HrSalaryRecordDO> getSalaryRecordPage(Integer pageNo, Integer pageSize, String salaryMonth, Long deptId, Integer status) {
        return recordMapper.selectPage(pageNo, pageSize, salaryMonth, deptId, status);
    }

    @Override
    public List<HrSalaryRecordItemDO> getRecordItemList(Long recordId) {
        return recordItemMapper.selectListByRecordId(recordId);
    }

    // ==================== 累计预扣法个税计算 ====================

    /**
     * 个税税率表（年度累计）
     * 级数 | 累计预扣预缴应纳税所得额 | 预扣率 | 速算扣除数
     */
    private static final BigDecimal[][] TAX_TABLE = {
            {new BigDecimal("36000"),   new BigDecimal("0.03"), BigDecimal.ZERO},
            {new BigDecimal("144000"),  new BigDecimal("0.10"), new BigDecimal("2520")},
            {new BigDecimal("300000"),  new BigDecimal("0.20"), new BigDecimal("16920")},
            {new BigDecimal("420000"),  new BigDecimal("0.25"), new BigDecimal("31920")},
            {new BigDecimal("660000"),  new BigDecimal("0.30"), new BigDecimal("52920")},
            {new BigDecimal("960000"),  new BigDecimal("0.35"), new BigDecimal("85920")},
            {null,                      new BigDecimal("0.45"), new BigDecimal("181920")}
    };
    private static final BigDecimal BASIC_DEDUCTION = new BigDecimal("5000"); // 起征点

    @Override
    public BigDecimal calculateCumulativeTax(Long employeeId, String salaryMonth, BigDecimal taxableIncome) {
        // 1. 查询本年度之前月份的累计应纳税所得额和累计已扣税额
        String year = salaryMonth.substring(0, 4);
        List<HrSalaryRecordItemDO> previousItems = recordItemMapper.selectByEmployeeAndYear(employeeId, year);

        BigDecimal cumulativeTaxableIncome = BigDecimal.ZERO;
        BigDecimal cumulativeTaxPaid = BigDecimal.ZERO;
        for (HrSalaryRecordItemDO item : previousItems) {
            // 应纳税所得额 = 总额 - 社保个人部分 - 公积金个人部分 - 起征点 - 其他扣除
            BigDecimal monthTaxable = item.getGrossSalary()
                    .subtract(item.getPensionPersonal() != null ? item.getPensionPersonal() : BigDecimal.ZERO)
                    .subtract(item.getMedicalPersonal() != null ? item.getMedicalPersonal() : BigDecimal.ZERO)
                    .subtract(item.getUnemploymentPersonal() != null ? item.getUnemploymentPersonal() : BigDecimal.ZERO)
                    .subtract(item.getHousingFundPersonal() != null ? item.getHousingFundPersonal() : BigDecimal.ZERO)
                    .subtract(BASIC_DEDUCTION);
            if (monthTaxable.compareTo(BigDecimal.ZERO) > 0) {
                cumulativeTaxableIncome = cumulativeTaxableIncome.add(monthTaxable);
            }
            cumulativeTaxPaid = cumulativeTaxPaid.add(item.getTax() != null ? item.getTax() : BigDecimal.ZERO);
        }

        // 2. 加上本月应纳税所得额
        cumulativeTaxableIncome = cumulativeTaxableIncome.add(taxableIncome.max(BigDecimal.ZERO));

        // 3. 累计预扣法：累计应纳税额 = 累计应纳税所得额 × 预扣率 - 速算扣除数
        BigDecimal cumulativeTax = calculateTaxByTable(cumulativeTaxableIncome);

        // 4. 本月应扣税 = 累计应纳税额 - 累计已扣税额
        BigDecimal monthTax = cumulativeTax.subtract(cumulativeTaxPaid);
        return monthTax.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateTaxByTable(BigDecimal cumulativeTaxableIncome) {
        if (cumulativeTaxableIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        for (BigDecimal[] level : TAX_TABLE) {
            if (level[0] == null || cumulativeTaxableIncome.compareTo(level[0]) <= 0) {
                return cumulativeTaxableIncome.multiply(level[1]).subtract(level[2])
                        .setScale(2, RoundingMode.HALF_UP);
            }
        }
        // 不会到这里
        return BigDecimal.ZERO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateSalaryBatch(String salaryMonth, Long deptId) {
        // 1. 查询员工薪资档案
        List<HrEmployeeSalaryDO> salaryList = employeeSalaryMapper.selectListByDeptId(deptId);
        if (salaryList.isEmpty()) {
            return null;
        }
        // 2. 创建工资记录主表
        HrSalaryRecordDO record = HrSalaryRecordDO.builder()
                .salaryMonth(salaryMonth)
                .deptId(deptId)
                .status(0) // 待审核
                .totalEmployees(salaryList.size())
                .build();
        recordMapper.insert(record);

        // 3. 逐人计算工资明细
        List<HrSalaryRecordItemDO> items = new ArrayList<>();
        for (HrEmployeeSalaryDO empSalary : salaryList) {
            HrSalaryRecordItemDO item = new HrSalaryRecordItemDO();
            item.setRecordId(record.getId());
            item.setEmployeeId(empSalary.getEmployeeId());
            item.setBaseSalary(empSalary.getBaseSalary());
            item.setPostSalary(empSalary.getPostSalary() != null ? empSalary.getPostSalary() : BigDecimal.ZERO);
            item.setAllowance(BigDecimal.ZERO);

            // 查询员工的 userId（用于考勤和提成 API）
            Long userId = null;
            HrEmployeeDO employee = employeeMapper.selectById(empSalary.getEmployeeId());
            if (employee != null) {
                userId = employee.getUserId();
            }

            // === Fix 5: 考勤数据→加班费 ===
            BigDecimal overtimePay = BigDecimal.ZERO;
            if (userId != null) {
                try {
                    BpmAttendanceMonthlySummaryDTO attendance = bpmAttendanceApi.getMonthlySummary(userId, salaryMonth).getCheckedData();
                    if (attendance != null && attendance.getOvertimeHours() != null
                            && attendance.getOvertimeHours().compareTo(BigDecimal.ZERO) > 0) {
                        // 加班费 = 加班小时 × (基本工资 / 21.75 / 8) × 1.5
                        BigDecimal hourlyRate = empSalary.getBaseSalary()
                                .divide(new BigDecimal("21.75"), 4, RoundingMode.HALF_UP)
                                .divide(new BigDecimal("8"), 4, RoundingMode.HALF_UP);
                        overtimePay = attendance.getOvertimeHours()
                                .multiply(hourlyRate)
                                .multiply(new BigDecimal("1.5"))
                                .setScale(2, RoundingMode.HALF_UP);
                    }
                } catch (Exception e) {
                    log.warn("[generateSalaryBatch][employeeId({}) 获取考勤汇总失败，加班费按0处理]", empSalary.getEmployeeId(), e);
                }
            }
            item.setOvertimePay(overtimePay);

            // === Fix 1: CRM提成→薪资 ===
            BigDecimal commission = BigDecimal.ZERO;
            if (userId != null) {
                try {
                    CrmCommissionSummaryDTO commissionSummary = crmIncentiveApi.getCommissionSummary(userId, salaryMonth).getCheckedData();
                    if (commissionSummary != null && commissionSummary.getApprovedCommission() != null) {
                        commission = commissionSummary.getApprovedCommission();
                    }
                } catch (Exception e) {
                    log.warn("[generateSalaryBatch][employeeId({}) 获取提成汇总失败，提成按0处理]", empSalary.getEmployeeId(), e);
                }
            }
            item.setCommission(commission);

            // 绩效工资（暂按薪资档案中的绩效工资 × 默认系数1.0）
            BigDecimal perfSalary = empSalary.getPerformanceSalary() != null ? empSalary.getPerformanceSalary() : BigDecimal.ZERO;
            item.setPerformanceSalary(perfSalary);
            item.setPerformanceRatio(BigDecimal.ONE);

            // 应发合计 = 基本 + 岗位 + 津贴 + 加班费 + 提成 + 绩效
            BigDecimal gross = item.getBaseSalary().add(item.getPostSalary()).add(item.getAllowance())
                    .add(overtimePay).add(commission).add(perfSalary);
            item.setGrossSalary(gross);

            // 社保个人部分（简化：按固定比例计算）
            BigDecimal base = item.getBaseSalary();
            item.setPensionPersonal(base.multiply(new BigDecimal("0.08")).setScale(2, RoundingMode.HALF_UP));
            item.setMedicalPersonal(base.multiply(new BigDecimal("0.02")).setScale(2, RoundingMode.HALF_UP));
            item.setUnemploymentPersonal(base.multiply(new BigDecimal("0.005")).setScale(2, RoundingMode.HALF_UP));
            item.setHousingFundPersonal(base.multiply(new BigDecimal("0.12")).setScale(2, RoundingMode.HALF_UP));

            // 社保公司部分
            item.setPensionCompany(base.multiply(new BigDecimal("0.16")).setScale(2, RoundingMode.HALF_UP));
            item.setMedicalCompany(base.multiply(new BigDecimal("0.095")).setScale(2, RoundingMode.HALF_UP));
            item.setUnemploymentCompany(base.multiply(new BigDecimal("0.005")).setScale(2, RoundingMode.HALF_UP));
            item.setInjuryCompany(base.multiply(new BigDecimal("0.004")).setScale(2, RoundingMode.HALF_UP));
            item.setMaternityCompany(BigDecimal.ZERO); // 已合并到医疗
            item.setHousingFundCompany(base.multiply(new BigDecimal("0.12")).setScale(2, RoundingMode.HALF_UP));

            // 应纳税所得额
            BigDecimal socialTotal = item.getPensionPersonal().add(item.getMedicalPersonal())
                    .add(item.getUnemploymentPersonal()).add(item.getHousingFundPersonal());
            BigDecimal taxableIncome = gross.subtract(socialTotal).subtract(BASIC_DEDUCTION);

            // 累计预扣法计算个税
            BigDecimal tax = calculateCumulativeTax(empSalary.getEmployeeId(), salaryMonth, taxableIncome);
            item.setTax(tax);
            item.setOtherDeduction(BigDecimal.ZERO);

            // 实发工资
            item.setNetSalary(gross.subtract(socialTotal).subtract(tax).subtract(item.getOtherDeduction()));

            // 公司总成本
            item.setCompanyTotalCost(gross
                    .add(item.getPensionCompany()).add(item.getMedicalCompany())
                    .add(item.getUnemploymentCompany()).add(item.getInjuryCompany())
                    .add(item.getMaternityCompany()).add(item.getHousingFundCompany()));

            items.add(item);
        }

        // 4. 批量插入
        items.forEach(recordItemMapper::insert);
        return record.getId();
    }

    @Override
    public void updateSalaryRecordStatus(Long id, Integer status) {
        HrSalaryRecordDO record = recordMapper.selectById(id);
        if (record == null) {
            throw exception(HR_SALARY_RECORD_NOT_EXISTS);
        }
        recordMapper.updateById(HrSalaryRecordDO.builder().id(id).status(status).build());
    }

    @Override
    public void updateSalaryAdjustStatus(Long id, Integer status) {
        HrEmployeeSalaryDO salary = employeeSalaryMapper.selectById(id);
        if (salary == null) {
            throw exception(HR_EMPLOYEE_SALARY_NOT_EXISTS);
        }
        HrEmployeeSalaryDO updateObj = new HrEmployeeSalaryDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        employeeSalaryMapper.updateById(updateObj);
    }

    @Override
    public void updateSalaryPayoutStatus(Long id, Integer status) {
        HrSalaryRecordDO record = recordMapper.selectById(id);
        if (record == null) {
            throw exception(HR_SALARY_RECORD_NOT_EXISTS);
        }
        recordMapper.updateById(HrSalaryRecordDO.builder().id(id).status(status).build());
        if (BpmTaskStatusEnum.APPROVE.getStatus().equals(status) && record.getJournalEntryId() == null) {
            postPayrollJournalIfPossible(record);
        }
    }

    /**
     * 薪酬发放流程审批通过后生成 ERP 凭证（借方科目需配置 yudao.hr.finance.payroll-debit-account-id）
     */
    private void postPayrollJournalIfPossible(HrSalaryRecordDO record) {
        if (hrFinanceProperties.getPayrollDebitAccountId() == null) {
            log.warn("[postPayrollJournalIfPossible][recordId({}) 未配置 yudao.hr.finance.payroll-debit-account-id，跳过 ERP 凭证]", record.getId());
            return;
        }
        if (record.getTotalNet() == null || record.getTotalNet().compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("[postPayrollJournalIfPossible][recordId({}) 实发金额无效，跳过 ERP 凭证]", record.getId());
            return;
        }
        try {
            LocalDate postingDate = parseSalaryMonthToDate(record.getSalaryMonth());
            ErpIntegratedJournalCreateReqDTO dto = new ErpIntegratedJournalCreateReqDTO();
            dto.setSourceType("HR_PAYROLL");
            dto.setSourceId(record.getId());
            dto.setPostingDate(postingDate);
            dto.setDebitAccountId(hrFinanceProperties.getPayrollDebitAccountId());
            dto.setAmount(record.getTotalNet());
            dto.setRemark("薪酬发放-" + record.getSalaryMonth());
            Long journalId = erpOaFinanceApi.createIntegratedJournal(dto).getCheckedData();
            recordMapper.updateById(HrSalaryRecordDO.builder().id(record.getId()).journalEntryId(journalId).build());
        } catch (Exception e) {
            log.error("[postPayrollJournalIfPossible][recordId({}) 生成 ERP 凭证失败]", record.getId(), e);
        }
    }

    private static LocalDate parseSalaryMonthToDate(String salaryMonth) {
        if (salaryMonth == null) {
            return LocalDate.now();
        }
        try {
            String ymStr = salaryMonth.length() >= 7 ? salaryMonth.substring(0, 7) : salaryMonth;
            YearMonth ym = YearMonth.parse(ymStr, DateTimeFormatter.ofPattern("yyyy-MM"));
            return ym.atEndOfMonth();
        } catch (Exception e) {
            return LocalDate.now();
        }
    }
}
