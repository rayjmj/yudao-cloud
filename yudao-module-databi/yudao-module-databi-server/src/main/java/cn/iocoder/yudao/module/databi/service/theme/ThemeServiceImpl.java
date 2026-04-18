package cn.iocoder.yudao.module.databi.service.theme;

import cn.iocoder.yudao.module.databi.dal.dataobject.theme.ThemeDO;
import cn.iocoder.yudao.module.databi.dal.mysql.theme.ThemeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 主题 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class ThemeServiceImpl implements ThemeService {

    private final ThemeMapper themeMapper;

    @Override
    public Long createTheme(ThemeDO theme) {
        // 校验名称唯一
        validateThemeNameUnique(null, theme.getName());
        // 默认非激活
        if (theme.getIsActive() == null) {
            theme.setIsActive(false);
        }
        themeMapper.insert(theme);
        return theme.getId();
    }

    @Override
    public void updateTheme(ThemeDO theme) {
        // 校验存在
        validateThemeExists(theme.getId());
        // 校验名称唯一
        validateThemeNameUnique(theme.getId(), theme.getName());
        // 更新
        themeMapper.updateById(theme);
    }

    @Override
    public void deleteTheme(Long id) {
        // 校验存在
        validateThemeExists(id);
        // 删除
        themeMapper.deleteById(id);
    }

    @Override
    public List<ThemeDO> getList() {
        return themeMapper.selectList(new LambdaQueryWrapper<ThemeDO>()
                .orderByDesc(ThemeDO::getIsActive)
                .orderByDesc(ThemeDO::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activate(Long id) {
        // 校验存在
        validateThemeExists(id);
        // 将所有主题设为非激活
        themeMapper.update(new LambdaUpdateWrapper<ThemeDO>()
                .set(ThemeDO::getIsActive, false));
        // 将指定主题设为激活
        ThemeDO update = new ThemeDO();
        update.setId(id);
        update.setIsActive(true);
        themeMapper.updateById(update);
    }

    // ========== 校验方法 ==========

    private ThemeDO validateThemeExists(Long id) {
        ThemeDO theme = themeMapper.selectById(id);
        if (theme == null) {
            throw exception(THEME_NOT_EXISTS);
        }
        return theme;
    }

    private void validateThemeNameUnique(Long id, String name) {
        if (name == null) {
            return;
        }
        ThemeDO existing = themeMapper.selectOne(new LambdaQueryWrapper<ThemeDO>()
                .eq(ThemeDO::getName, name));
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(THEME_NAME_DUPLICATE);
        }
    }

}
