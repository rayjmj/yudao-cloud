package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.*;
import cn.iocoder.yudao.module.system.dal.mysql.hr.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class HrPerformanceServiceImpl implements HrPerformanceService {

    @Resource
    private HrPerformanceSchemeMapper schemeMapper;
    @Resource
    private HrPerformanceIndicatorMapper indicatorMapper;
    @Resource
    private HrPerformanceScoreMapper scoreMapper;
    @Resource
    private HrPerformanceScoreItemMapper scoreItemMapper;

    // ===== 绩效方案 =====
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createScheme(HrPerformanceSchemeDO scheme, List<HrPerformanceIndicatorDO> indicators) {
        schemeMapper.insert(scheme);
        if (indicators != null) {
            indicators.forEach(ind -> { ind.setSchemeId(scheme.getId()); indicatorMapper.insert(ind); });
        }
        return scheme.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScheme(HrPerformanceSchemeDO scheme, List<HrPerformanceIndicatorDO> indicators) {
        if (schemeMapper.selectById(scheme.getId()) == null) throw exception(HR_PERFORMANCE_SCHEME_NOT_EXISTS);
        schemeMapper.updateById(scheme);
        indicatorMapper.deleteBySchemeId(scheme.getId());
        if (indicators != null) {
            indicators.forEach(ind -> { ind.setSchemeId(scheme.getId()); indicatorMapper.insert(ind); });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScheme(Long id) {
        if (schemeMapper.selectById(id) == null) throw exception(HR_PERFORMANCE_SCHEME_NOT_EXISTS);
        schemeMapper.deleteById(id);
        indicatorMapper.deleteBySchemeId(id);
    }

    @Override
    public HrPerformanceSchemeDO getScheme(Long id) { return schemeMapper.selectById(id); }

    @Override
    public List<HrPerformanceIndicatorDO> getIndicatorsBySchemeId(Long schemeId) {
        return indicatorMapper.selectListBySchemeId(schemeId);
    }

    @Override
    public PageResult<HrPerformanceSchemeDO> getSchemePage(PageParam pageParam, String name, Integer periodType, Integer status) {
        return schemeMapper.selectPage(pageParam, name, periodType, status);
    }

    // ===== 绩效评分 =====
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createScore(HrPerformanceScoreDO score, List<HrPerformanceScoreItemDO> items) {
        scoreMapper.insert(score);
        if (items != null) {
            items.forEach(item -> { item.setScoreId(score.getId()); scoreItemMapper.insert(item); });
        }
        return score.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScore(HrPerformanceScoreDO score, List<HrPerformanceScoreItemDO> items) {
        if (scoreMapper.selectById(score.getId()) == null) throw exception(HR_PERFORMANCE_SCORE_NOT_EXISTS);
        scoreMapper.updateById(score);
        scoreItemMapper.deleteByScoreId(score.getId());
        if (items != null) {
            items.forEach(item -> { item.setScoreId(score.getId()); scoreItemMapper.insert(item); });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScore(Long id) {
        if (scoreMapper.selectById(id) == null) throw exception(HR_PERFORMANCE_SCORE_NOT_EXISTS);
        scoreMapper.deleteById(id);
        scoreItemMapper.deleteByScoreId(id);
    }

    @Override
    public HrPerformanceScoreDO getScore(Long id) { return scoreMapper.selectById(id); }

    @Override
    public List<HrPerformanceScoreItemDO> getScoreItemsByScoreId(Long scoreId) {
        return scoreItemMapper.selectListByScoreId(scoreId);
    }

    @Override
    public PageResult<HrPerformanceScoreDO> getScorePage(PageParam pageParam, Long userId, String periodValue, Integer status) {
        return scoreMapper.selectPage(pageParam, userId, periodValue, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateTotalScore(Long scoreId) {
        // 1. 校验评分存在
        HrPerformanceScoreDO score = scoreMapper.selectById(scoreId);
        if (score == null) {
            throw exception(HR_PERFORMANCE_SCORE_NOT_EXISTS);
        }
        // 2. 获取评分明细
        List<HrPerformanceScoreItemDO> items = scoreItemMapper.selectListByScoreId(scoreId);
        // 3. 获取对应方案的指标列表，构建 indicatorId -> weight 映射
        List<HrPerformanceIndicatorDO> indicators = indicatorMapper.selectListBySchemeId(score.getSchemeId());
        Map<Long, BigDecimal> weightMap = indicators.stream()
                .collect(Collectors.toMap(HrPerformanceIndicatorDO::getId, HrPerformanceIndicatorDO::getWeight));
        // 4. 计算总分 = sum(各指标得分 * 权重 / 100)
        BigDecimal totalScore = BigDecimal.ZERO;
        for (HrPerformanceScoreItemDO item : items) {
            BigDecimal weight = weightMap.getOrDefault(item.getIndicatorId(), BigDecimal.ZERO);
            totalScore = totalScore.add(
                    item.getScore().multiply(weight).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
            );
        }
        // 5. 确定等级
        String grade = determineGrade(totalScore);
        // 6. 更新评分主表
        HrPerformanceScoreDO updateObj = new HrPerformanceScoreDO();
        updateObj.setId(scoreId);
        updateObj.setTotalScore(totalScore);
        updateObj.setGrade(grade);
        scoreMapper.updateById(updateObj);
    }

    @Override
    public String determineGrade(BigDecimal totalScore) {
        if (totalScore.compareTo(new BigDecimal("95")) >= 0) {
            return "S";
        } else if (totalScore.compareTo(new BigDecimal("85")) >= 0) {
            return "A";
        } else if (totalScore.compareTo(new BigDecimal("70")) >= 0) {
            return "B";
        } else if (totalScore.compareTo(new BigDecimal("60")) >= 0) {
            return "C";
        } else {
            return "D";
        }
    }

    @Override
    public void updatePerformanceScoreStatus(Long id, Integer status) {
        HrPerformanceScoreDO score = scoreMapper.selectById(id);
        if (score == null) {
            throw exception(HR_PERFORMANCE_SCORE_NOT_EXISTS);
        }
        HrPerformanceScoreDO updateObj = new HrPerformanceScoreDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        scoreMapper.updateById(updateObj);
    }

}
