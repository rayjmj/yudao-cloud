package cn.iocoder.yudao.module.aiquotient.service.rag;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTerminologyDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTrainingDO;
import cn.iocoder.yudao.module.aiquotient.service.training.AqTerminologyService;
import cn.iocoder.yudao.module.aiquotient.service.training.AqTrainingService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * RAG 语义检索实现
 * <p>
 * 使用基于字符级 N-gram + 余弦相似度的轻量级文本检索。
 * 无需外部向量数据库，纯内存计算，适合中小规模数据量（&lt;10000 条训练样本）。
 * </p>
 * <p>
 * 核心思路：将每条训练样本/术语的文本拆解为字符级 bigram 集合，
 * 计算与用户问题的 Jaccard 相似度 + 关键词命中率的加权分数，
 * 按分数降序返回 Top-K。
 * </p>
 */
@Service
@Slf4j
public class AqRagServiceImpl implements AqRagService {

    /** 训练样本缓存：datasourceId → 列表 */
    private final Map<Long, List<AqTrainingDO>> trainingCache = new ConcurrentHashMap<>();
    /** 术语缓存：datasourceId → 列表 */
    private final Map<Long, List<AqTerminologyDO>> terminologyCache = new ConcurrentHashMap<>();

    @Resource
    private AqTrainingService trainingService;
    @Resource
    private AqTerminologyService terminologyService;

    @Override
    public List<AqTrainingDO> searchRelevantTraining(String question, Long datasourceId, int topK) {
        List<AqTrainingDO> all = trainingCache.computeIfAbsent(datasourceId,
                id -> trainingService.getTrainingListByDatasourceId(id));

        if (all == null || all.isEmpty()) {
            return Collections.emptyList();
        }

        // 只保留启用的
        List<AqTrainingDO> enabled = all.stream()
                .filter(t -> t.getStatus() == null || t.getStatus() == 0)
                .collect(Collectors.toList());

        if (enabled.size() <= topK) {
            return enabled; // 数量不足 topK，全部返回
        }

        Set<String> queryNgrams = buildNgrams(question);
        Set<String> queryKeywords = extractKeywords(question);

        // 计算相似度并排序
        return enabled.stream()
                .map(t -> {
                    String text = (t.getQuestion() != null ? t.getQuestion() : "") + " " +
                                  (t.getSqlText() != null ? t.getSqlText() : "");
                    double score = computeSimilarity(queryNgrams, queryKeywords, text);
                    return Map.entry(t, score);
                })
                .sorted(Map.Entry.<AqTrainingDO, Double>comparingByValue().reversed())
                .limit(topK)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Override
    public List<AqTerminologyDO> searchRelevantTerminology(String question, Long datasourceId, int topK) {
        List<AqTerminologyDO> all = terminologyCache.computeIfAbsent(datasourceId,
                id -> terminologyService.getTerminologyListByDatasourceId(id));

        if (all == null || all.isEmpty()) {
            return Collections.emptyList();
        }

        List<AqTerminologyDO> enabled = all.stream()
                .filter(t -> t.getStatus() == null || t.getStatus() == 0)
                .collect(Collectors.toList());

        if (enabled.size() <= topK) {
            return enabled;
        }

        Set<String> queryNgrams = buildNgrams(question);
        Set<String> queryKeywords = extractKeywords(question);

        return enabled.stream()
                .map(t -> {
                    String text = (t.getTerm() != null ? t.getTerm() : "") + " " +
                                  (t.getExplanation() != null ? t.getExplanation() : "");
                    double score = computeSimilarity(queryNgrams, queryKeywords, text);
                    return Map.entry(t, score);
                })
                .sorted(Map.Entry.<AqTerminologyDO, Double>comparingByValue().reversed())
                .limit(topK)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Override
    public void refreshIndex(Long datasourceId) {
        trainingCache.remove(datasourceId);
        terminologyCache.remove(datasourceId);
        log.info("[refreshIndex] 已清除数据源 {} 的 RAG 缓存", datasourceId);
    }

    // ======================== 相似度计算 ========================

    /**
     * 计算综合相似度分数
     * = 0.6 * Jaccard(ngrams) + 0.4 * KeywordHitRate
     */
    private double computeSimilarity(Set<String> queryNgrams, Set<String> queryKeywords, String targetText) {
        Set<String> targetNgrams = buildNgrams(targetText);
        double jaccardScore = jaccard(queryNgrams, targetNgrams);

        Set<String> targetKeywords = extractKeywords(targetText);
        double keywordScore = keywordHitRate(queryKeywords, targetKeywords);

        return 0.6 * jaccardScore + 0.4 * keywordScore;
    }

    /**
     * 构建字符级 Bigram 集合
     */
    private Set<String> buildNgrams(String text) {
        if (text == null || text.length() < 2) {
            return Collections.emptySet();
        }
        text = text.toLowerCase().replaceAll("\\s+", "");
        Set<String> ngrams = new HashSet<>();
        for (int i = 0; i < text.length() - 1; i++) {
            ngrams.add(text.substring(i, i + 2));
        }
        return ngrams;
    }

    /**
     * 提取关键词（简单分词：按空格、标点切分，过滤短词）
     */
    private Set<String> extractKeywords(String text) {
        if (text == null) return Collections.emptySet();
        return Arrays.stream(text.toLowerCase().split("[\\s,;.!?，。！？；：、\\(\\)（）\"']+"))
                .filter(w -> w.length() >= 2)
                .collect(Collectors.toSet());
    }

    /**
     * Jaccard 相似度
     */
    private double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) return 0;
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return union.isEmpty() ? 0 : (double) intersection.size() / union.size();
    }

    /**
     * 关键词命中率
     */
    private double keywordHitRate(Set<String> queryKeywords, Set<String> targetKeywords) {
        if (queryKeywords.isEmpty()) return 0;
        long hits = queryKeywords.stream().filter(targetKeywords::contains).count();
        return (double) hits / queryKeywords.size();
    }

}
