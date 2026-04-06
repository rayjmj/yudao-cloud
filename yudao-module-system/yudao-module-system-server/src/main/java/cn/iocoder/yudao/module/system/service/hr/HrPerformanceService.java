package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceIndicatorDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceSchemeDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceScoreDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceScoreItemDO;

import java.math.BigDecimal;
import java.util.List;

public interface HrPerformanceService {

    // ===== 绩效方案 =====
    Long createScheme(HrPerformanceSchemeDO scheme, List<HrPerformanceIndicatorDO> indicators);
    void updateScheme(HrPerformanceSchemeDO scheme, List<HrPerformanceIndicatorDO> indicators);
    void deleteScheme(Long id);
    HrPerformanceSchemeDO getScheme(Long id);
    List<HrPerformanceIndicatorDO> getIndicatorsBySchemeId(Long schemeId);
    PageResult<HrPerformanceSchemeDO> getSchemePage(PageParam pageParam, String name, Integer periodType, Integer status);

    // ===== 绩效评分 =====
    Long createScore(HrPerformanceScoreDO score, List<HrPerformanceScoreItemDO> items);
    void updateScore(HrPerformanceScoreDO score, List<HrPerformanceScoreItemDO> items);
    void deleteScore(Long id);
    HrPerformanceScoreDO getScore(Long id);
    List<HrPerformanceScoreItemDO> getScoreItemsByScoreId(Long scoreId);
    PageResult<HrPerformanceScoreDO> getScorePage(PageParam pageParam, Long userId, String periodValue, Integer status);

    /**
     * 计算绩效总分：汇总各指标的 得分 * 权重 / 100，并自动确定等级
     *
     * @param scoreId 绩效评分ID
     */
    void calculateTotalScore(Long scoreId);

    /**
     * 根据总分确定绩效等级
     *
     * @param totalScore 总分
     * @return 等级 S/A/B/C/D
     */
    String determineGrade(BigDecimal totalScore);

    /**
     * 更新绩效评分审批状态（BPM 回调使用）
     *
     * @param id     绩效评分ID
     * @param status BPM 流程状态
     */
    void updatePerformanceScoreStatus(Long id, Integer status);

}
