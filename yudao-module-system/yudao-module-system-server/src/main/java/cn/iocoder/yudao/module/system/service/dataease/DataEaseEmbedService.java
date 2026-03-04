package cn.iocoder.yudao.module.system.service.dataease;

import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedTokenRespVO;

/**
 * DataEase 嵌入式 Token Service
 * <p>
 * 用于单张大屏/仪表板 iframe 嵌入，生成 JWT 供 postMessage 初始化
 */
public interface DataEaseEmbedService {

    /**
     * 为当前用户生成嵌入式 Token
     *
     * @param dvId     仪表板/大屏 ID（DataEase 中的 dvId）
     * @param busiFlag 类型：dashboard=仪表板，dataV=数据大屏
     * @return embeddedToken + embedUrl
     */
    DataEaseEmbedTokenRespVO getEmbedToken(String dvId, String busiFlag);
}
