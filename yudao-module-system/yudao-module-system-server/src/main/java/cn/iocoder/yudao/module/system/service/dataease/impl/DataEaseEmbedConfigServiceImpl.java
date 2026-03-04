package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedConfigRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedConfigSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseEmbedConfigDO;
import cn.iocoder.yudao.module.system.dal.mysql.dataease.DataEaseEmbedConfigMapper;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseEmbedConfigService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Slf4j
public class DataEaseEmbedConfigServiceImpl implements DataEaseEmbedConfigService {

    @Resource
    private DataEaseEmbedConfigMapper embedConfigMapper;
    @Resource
    private DataEaseProperties dataEaseProperties;

    @Override
    public DataEaseEmbedConfigRespVO getConfig() {
        DataEaseEmbedConfigDO config = embedConfigMapper.selectOne(new LambdaQueryWrapperX<DataEaseEmbedConfigDO>());
        DataEaseEmbedConfigRespVO vo = new DataEaseEmbedConfigRespVO();
        if (config != null) {
            vo.setAppId(config.getAppId());
            vo.setChartViewPath(StrUtil.blankToDefault(config.getChartViewPath(), "/#/chart-view"));
            vo.setAppSecretConfigured(StrUtil.isNotBlank(config.getAppSecret()));
        } else {
            var embed = dataEaseProperties.getEmbed();
            if (embed != null) {
                vo.setAppId(embed.getAppId());
                vo.setChartViewPath(StrUtil.blankToDefault(embed.getChartViewPath(), "/#/chart-view"));
                vo.setAppSecretConfigured(StrUtil.isNotBlank(embed.getAppSecret()));
            }
        }
        return vo;
    }

    @Override
    public void saveConfig(DataEaseEmbedConfigSaveReqVO reqVO) {
        DataEaseEmbedConfigDO config = embedConfigMapper.selectOne(new LambdaQueryWrapperX<DataEaseEmbedConfigDO>());
        if (config == null) {
            config = DataEaseEmbedConfigDO.builder()
                    .appId(reqVO.getAppId())
                    .appSecret(StrUtil.blankToDefault(reqVO.getAppSecret(), ""))
                    .chartViewPath(StrUtil.blankToDefault(reqVO.getChartViewPath(), "/#/chart-view"))
                    .build();
            embedConfigMapper.insert(config);
        } else {
            DataEaseEmbedConfigDO update = new DataEaseEmbedConfigDO();
            update.setId(config.getId());
            update.setAppId(reqVO.getAppId());
            update.setChartViewPath(StrUtil.blankToDefault(reqVO.getChartViewPath(), "/#/chart-view"));
            if (StrUtil.isNotBlank(reqVO.getAppSecret())) {
                update.setAppSecret(reqVO.getAppSecret());
            }
            embedConfigMapper.updateById(update);
        }
    }

    @Override
    public String[] getConfigForToken() {
        DataEaseEmbedConfigDO config = embedConfigMapper.selectOne(new LambdaQueryWrapperX<DataEaseEmbedConfigDO>());
        if (config != null && StrUtil.isNotBlank(config.getAppId()) && StrUtil.isNotBlank(config.getAppSecret())) {
            return new String[]{
                    config.getAppId(),
                    config.getAppSecret(),
                    StrUtil.blankToDefault(config.getChartViewPath(), "/#/chart-view")
            };
        }
        var embed = dataEaseProperties.getEmbed();
        if (embed != null && StrUtil.isNotBlank(embed.getAppId()) && StrUtil.isNotBlank(embed.getAppSecret())) {
            return new String[]{
                    embed.getAppId(),
                    embed.getAppSecret(),
                    StrUtil.blankToDefault(embed.getChartViewPath(), "/#/chart-view")
            };
        }
        return null;
    }
}
