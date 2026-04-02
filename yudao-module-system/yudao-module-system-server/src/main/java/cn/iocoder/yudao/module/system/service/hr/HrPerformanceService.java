package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceIndicatorDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceSchemeDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceScoreDO;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrPerformanceScoreItemDO;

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

}
