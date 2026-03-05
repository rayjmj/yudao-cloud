package cn.iocoder.yudao.module.system.service.dataease;

import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEntryItemVO;

import java.util.List;

/**
 * DataEase 报表入口 Service 接口
 * 为 App 端提供当前用户有权限的仪表板入口列表（仅 dashboard，不含 dataV 数字大屏）
 */
public interface DataEaseEntryService {

    /**
     * 获取当前用户有权限的 DataEase 仪表板入口列表
     * 从菜单配置中解析 path 含 dvId 且 busiFlag=dashboard 的项，排除 dataV
     *
     * @param userId 用户编号
     * @return 入口列表，按 sort 排序
     */
    List<DataEaseEntryItemVO> getEntryList(Long userId);
}
