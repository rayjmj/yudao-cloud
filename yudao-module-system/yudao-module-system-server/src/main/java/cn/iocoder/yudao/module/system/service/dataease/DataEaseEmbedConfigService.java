package cn.iocoder.yudao.module.system.service.dataease;

import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedConfigRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedConfigSaveReqVO;

/**
 * DataEase 嵌入配置 Service
 * <p>
 * 从 DB 读取配置，优先于 yaml。app_secret 不返回前端，仅用于后端生成 token。
 */
public interface DataEaseEmbedConfigService {

    /**
     * 获取当前租户的嵌入配置（不含 app_secret）
     */
    DataEaseEmbedConfigRespVO getConfig();

    /**
     * 保存嵌入配置。app_secret 为空时不更新。
     */
    void saveConfig(DataEaseEmbedConfigSaveReqVO reqVO);

    /**
     * 获取完整配置用于生成 token（含 app_secret）。优先 DB，无则回退 yaml。
     *
     * @return [appId, appSecret, chartViewPath]，任一为空则返回 null
     */
    String[] getConfigForToken();
}
