package cn.iocoder.yudao.module.databi.service.theme;

import cn.iocoder.yudao.module.databi.dal.dataobject.theme.ThemeDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * DataBI 主题 Service 接口
 *
 * @author DataBI
 */
public interface ThemeService {

    /**
     * 创建主题
     *
     * @param theme 主题信息
     * @return 编号
     */
    Long createTheme(@Valid ThemeDO theme);

    /**
     * 更新主题
     *
     * @param theme 更新信息
     */
    void updateTheme(@Valid ThemeDO theme);

    /**
     * 删除主题
     *
     * @param id 编号
     */
    void deleteTheme(Long id);

    /**
     * 获得主题列表
     *
     * @return 主题列表
     */
    List<ThemeDO> getList();

    /**
     * 激活主题
     * <p>
     * 将指定主题设为激活，其他主题全部取消激活
     *
     * @param id 编号
     */
    void activate(Long id);

}
