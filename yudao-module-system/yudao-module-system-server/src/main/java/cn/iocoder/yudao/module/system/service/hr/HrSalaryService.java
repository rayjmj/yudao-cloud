package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import java.util.List;

public interface HrSalaryService {
    Long createStructure(HrSalaryStructureDO structure, List<HrSalaryItemDO> items);
    void updateStructure(HrSalaryStructureDO structure, List<HrSalaryItemDO> items);
    void deleteStructure(Long id);
    HrSalaryStructureDO getStructure(Long id);
    PageResult<HrSalaryStructureDO> getStructurePage(Integer pageNo, Integer pageSize, String name, Integer status);
    List<HrSalaryItemDO> getItemList(Long structureId);

    Long createInsuranceScheme(HrSocialInsuranceSchemeDO scheme);
    void updateInsuranceScheme(HrSocialInsuranceSchemeDO scheme);
    void deleteInsuranceScheme(Long id);
    HrSocialInsuranceSchemeDO getInsuranceScheme(Long id);
    PageResult<HrSocialInsuranceSchemeDO> getInsuranceSchemePage(Integer pageNo, Integer pageSize, String name, String city, Integer status);

    Long createEmployeeSalary(HrEmployeeSalaryDO employeeSalary);
    void updateEmployeeSalary(HrEmployeeSalaryDO employeeSalary);
    void deleteEmployeeSalary(Long id);
    HrEmployeeSalaryDO getEmployeeSalary(Long id);
    PageResult<HrEmployeeSalaryDO> getEmployeeSalaryPage(Integer pageNo, Integer pageSize, Long employeeId);

    Long createSalaryRecord(HrSalaryRecordDO record, List<HrSalaryRecordItemDO> items);
    void updateSalaryRecord(HrSalaryRecordDO record, List<HrSalaryRecordItemDO> items);
    void deleteSalaryRecord(Long id);
    HrSalaryRecordDO getSalaryRecord(Long id);
    PageResult<HrSalaryRecordDO> getSalaryRecordPage(Integer pageNo, Integer pageSize, String salaryMonth, Long deptId, Integer status);
    List<HrSalaryRecordItemDO> getRecordItemList(Long recordId);

    /**
     * 计算累计预扣法个税
     *
     * @param employeeId 员工ID
     * @param salaryMonth 当前工资月份 yyyy-MM
     * @param taxableIncome 本月应纳税所得额
     * @return 本月应扣个税
     */
    java.math.BigDecimal calculateCumulativeTax(Long employeeId, String salaryMonth, java.math.BigDecimal taxableIncome);

    /**
     * 批量生成工资条
     *
     * @param salaryMonth 工资月份 yyyy-MM
     * @param deptId 部门ID（可选，null表示全员）
     * @return 生成的工资记录ID
     */
    Long generateSalaryBatch(String salaryMonth, Long deptId);

    /**
     * 更新薪酬记录状态（BPM 回调使用）
     */
    void updateSalaryRecordStatus(Long id, Integer status);

    /**
     * 更新定薪/调薪审批状态（BPM 回调使用）
     *
     * @param id     员工薪资ID
     * @param status BPM 流程状态
     */
    void updateSalaryAdjustStatus(Long id, Integer status);

    /**
     * 更新月度工资发放审批状态（BPM 回调使用）
     *
     * @param id     工资记录ID
     * @param status BPM 流程状态
     */
    void updateSalaryPayoutStatus(Long id, Integer status);
}
