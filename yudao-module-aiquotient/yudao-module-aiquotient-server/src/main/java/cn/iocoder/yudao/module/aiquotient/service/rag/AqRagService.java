package cn.iocoder.yudao.module.aiquotient.service.rag;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTerminologyDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTrainingDO;

import java.util.List;

/**
 * 智能问数 RAG 语义检索 Service 接口
 * <p>
 * 基于向量相似度从训练样本和术语中检索与用户问题最相关的内容，
 * 避免将全部训练样本注入 Prompt 导致 Token 爆炸。
 * </p>
 */
public interface AqRagService {

    /**
     * 语义检索最相关的训练样本
     *
     * @param question     用户问题
     * @param datasourceId 数据源编号
     * @param topK         返回数量
     * @return 相关训练样本列表（按相似度降序）
     */
    List<AqTrainingDO> searchRelevantTraining(String question, Long datasourceId, int topK);

    /**
     * 语义检索最相关的业务术语
     *
     * @param question     用户问题
     * @param datasourceId 数据源编号
     * @param topK         返回数量
     * @return 相关术语列表（按相似度降序）
     */
    List<AqTerminologyDO> searchRelevantTerminology(String question, Long datasourceId, int topK);

    /**
     * 刷新指定数据源的向量索引
     * <p>
     * 当训练样本或术语发生变更时调用，重建内存中的向量索引。
     * </p>
     *
     * @param datasourceId 数据源编号
     */
    void refreshIndex(Long datasourceId);

}
