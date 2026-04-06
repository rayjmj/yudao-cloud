package cn.iocoder.yudao.module.bpm.dal.redis;

/**
 * BPM Redis Key 枚举类
 *
 */
public interface RedisKeyConstants {

    /**
     * 流程 ID 的缓存
     */
    String BPM_PROCESS_ID = "bpm:process_id:";

    /**
     * OA 单号的序号缓存
     *
     * KEY 格式：bpm:oa_seq_no:{prefix}
     * VALUE 数据格式：编号自增
     */
    String OA_SEQ_NO = "bpm:oa_seq_no:";

}
