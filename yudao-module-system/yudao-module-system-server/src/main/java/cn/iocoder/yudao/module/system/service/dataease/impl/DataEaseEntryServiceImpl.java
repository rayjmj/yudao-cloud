package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEntryItemVO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.MenuDO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseEntryService;
import cn.iocoder.yudao.module.system.service.permission.MenuService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * DataEase 报表入口 Service 实现
 *
 * @author yudao
 */
@Service
public class DataEaseEntryServiceImpl implements DataEaseEntryService {

    private static final Pattern DV_ID_PATTERN = Pattern.compile("[?&]dvId=([^&]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern BUSI_FLAG_PATTERN = Pattern.compile("[?&]busiFlag=([^&]+)", Pattern.CASE_INSENSITIVE);

    @Resource
    private PermissionService permissionService;
    @Resource
    private MenuService menuService;
    @Resource
    private RoleService roleService;

    @Override
    public List<DataEaseEntryItemVO> getEntryList(Long userId) {
        // 1. 获取用户角色
        Set<Long> roleIds = permissionService.getUserRoleIdListByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<RoleDO> roles = roleService.getRoleList(roleIds);
        roles.removeIf(role -> !CommonStatusEnum.ENABLE.getStatus().equals(role.getStatus()));

        // 2. 获取角色菜单
        Set<Long> menuIds = permissionService.getRoleMenuListByRoleId(convertSet(roles, RoleDO::getId));
        if (menuIds == null || menuIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 获取菜单列表
        List<MenuDO> menuList = menuService.getMenuList(menuIds);
        menuList = menuService.filterDisableMenus(menuList);

        // 4. 过滤并解析：path 含 /dataease/embed，dvId 非空，busiFlag=dashboard（排除 dataV）
        List<DataEaseEntryItemVO> result = new ArrayList<>();
        for (MenuDO menu : menuList) {
            String path = menu.getPath();
            if (path == null || (!path.contains("dataease") && !path.contains("dataeese")) || !path.contains("embed") || !path.contains("dvId")) {
                continue;
            }
            String dvId = extractParam(path, DV_ID_PATTERN);
            String busiFlag = extractParam(path, BUSI_FLAG_PATTERN);
            if (dvId == null || dvId.isBlank()) {
                continue;
            }
            // 仅仪表板，排除 dataV
            if (busiFlag != null && "dataV".equalsIgnoreCase(busiFlag.trim())) {
                continue;
            }
            DataEaseEntryItemVO vo = new DataEaseEntryItemVO();
            vo.setId(String.valueOf(menu.getId()));
            vo.setName(menu.getName() != null ? menu.getName() : dvId);
            vo.setDvId(dvId.trim());
            vo.setBusiFlag("dashboard");
            vo.setOrder(menu.getSort() != null ? menu.getSort() : 0);
            result.add(vo);
        }

        // 5. 按 dvId 去重（同一仪表板可能被多菜单引用），保留 sort 最小的
        Map<String, DataEaseEntryItemVO> byDvId = new LinkedHashMap<>();
        for (DataEaseEntryItemVO vo : result) {
            DataEaseEntryItemVO existing = byDvId.get(vo.getDvId());
            if (existing == null || vo.getOrder() < existing.getOrder()) {
                byDvId.put(vo.getDvId(), vo);
            }
        }

        // 6. 按 sort 排序
        return byDvId.values().stream()
                .sorted(Comparator.comparingInt(DataEaseEntryItemVO::getOrder))
                .collect(Collectors.toList());
    }

    private String extractParam(String path, Pattern pattern) {
        Matcher m = pattern.matcher(path);
        return m.find() ? m.group(1).trim() : null;
    }
}
