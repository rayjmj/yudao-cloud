package cn.iocoder.yudao.module.aiquotient.controller.admin.datasource;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo.*;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqFieldDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqFieldMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource.AqTableMapper;
import cn.iocoder.yudao.module.aiquotient.service.datasource.AqDatasourceAccessService;
import cn.iocoder.yudao.module.aiquotient.service.datasource.AqDatasourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

@Tag(name = "管理后台 - 智能问数数据源")
@RestController
@RequestMapping("/aiquotient/datasource")
@Validated
public class AqDatasourceController {

    @Resource
    private AqDatasourceService datasourceService;
    @Resource
    private AqDatasourceAccessService datasourceAccessService;
    @Resource
    private AqTableMapper tableMapper;
    @Resource
    private AqFieldMapper fieldMapper;

    @PostMapping("/create")
    @Operation(summary = "创建数据源")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:create')")
    public CommonResult<Long> createDatasource(@Valid @RequestBody AqDatasourceSaveReqVO createReqVO) {
        return success(datasourceService.createDatasource(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新数据源")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:update')")
    public CommonResult<Boolean> updateDatasource(@Valid @RequestBody AqDatasourceSaveReqVO updateReqVO) {
        datasourceService.updateDatasource(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除数据源")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:delete')")
    public CommonResult<Boolean> deleteDatasource(@RequestParam("id") Long id) {
        datasourceService.deleteDatasource(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得数据源")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:query')")
    public CommonResult<AqDatasourceRespVO> getDatasource(@RequestParam("id") Long id) {
        AqDatasourceDO datasource = datasourceService.getDatasource(id);
        AqDatasourceRespVO respVO = BeanUtils.toBean(datasource, AqDatasourceRespVO.class);
        if (respVO != null) {
            List<AqTableDO> tables = tableMapper.selectListByDatasourceId(id);
            respVO.setTableCount(tables.size());
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得数据源分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:query')")
    public CommonResult<PageResult<AqDatasourceRespVO>> getDatasourcePage(@Valid AqDatasourcePageReqVO pageReqVO) {
        PageResult<AqDatasourceDO> pageResult = datasourceService.getDatasourcePage(pageReqVO);
        PageResult<AqDatasourceRespVO> result = BeanUtils.toBean(pageResult, AqDatasourceRespVO.class);
        // 填充表数量
        if (result.getList() != null && !result.getList().isEmpty()) {
            List<Long> dsIds = convertList(result.getList(), AqDatasourceRespVO::getId);
            // 批量查询各数据源的表数量
            for (AqDatasourceRespVO respVO : result.getList()) {
                List<AqTableDO> tables = tableMapper.selectListByDatasourceId(respVO.getId());
                respVO.setTableCount(tables.size());
            }
        }
        return success(result);
    }

    @GetMapping("/list")
    @Operation(summary = "获得数据源列表")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:query')")
    public CommonResult<List<AqDatasourceRespVO>> getDatasourceList() {
        List<AqDatasourceDO> list = datasourceService.getDatasourceList();
        return success(BeanUtils.toBean(list, AqDatasourceRespVO.class));
    }

    @PostMapping("/test-connection")
    @Operation(summary = "测试数据源连接")
    @Parameter(name = "id", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:test')")
    public CommonResult<Boolean> testConnection(@RequestParam("id") Long id) {
        return success(datasourceService.testDatasourceConnectionById(id));
    }

    @PostMapping("/sync-schema")
    @Operation(summary = "同步数据源表结构")
    @Parameter(name = "id", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:sync')")
    public CommonResult<Boolean> syncSchema(@RequestParam("id") Long id) {
        datasourceService.syncDatasourceSchema(id);
        return success(true);
    }

    @GetMapping("/tables")
    @Operation(summary = "获得数据源的表列表")
    @Parameter(name = "datasourceId", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-schema:query')")
    public CommonResult<List<AqTableDO>> getTables(@RequestParam("datasourceId") Long datasourceId) {
        return success(tableMapper.selectListByDatasourceId(datasourceId));
    }

    @GetMapping("/fields")
    @Operation(summary = "获得表的字段列表")
    @Parameter(name = "tableId", description = "表编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-schema:query')")
    public CommonResult<List<AqFieldDO>> getFields(@RequestParam("tableId") Long tableId) {
        return success(fieldMapper.selectListByTableId(tableId));
    }

    @PutMapping("/table/update-checked")
    @Operation(summary = "批量更新表的启用状态")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:update')")
    public CommonResult<Boolean> updateTableChecked(@Valid @RequestBody AqTableCheckedUpdateReqVO reqVO) {
        datasourceService.updateTableChecked(reqVO);
        return success(true);
    }

    @PutMapping("/field/update-checked")
    @Operation(summary = "更新字段的启用状态")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:update')")
    public CommonResult<Boolean> updateFieldChecked(@RequestParam("id") Long id,
                                                     @RequestParam("checked") Boolean checked) {
        AqFieldDO updateObj = new AqFieldDO();
        updateObj.setId(id);
        updateObj.setChecked(checked);
        fieldMapper.updateById(updateObj);
        return success(true);
    }

    @PutMapping("/field/update-enum-values")
    @Operation(summary = "更新字段枚举值说明")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:update')")
    public CommonResult<Boolean> updateFieldEnumValues(@RequestParam("id") Long id,
                                                        @RequestParam(value = "enumValues", required = false) String enumValues) {
        AqFieldDO updateObj = new AqFieldDO();
        updateObj.setId(id);
        updateObj.setEnumValues(enumValues);
        fieldMapper.updateById(updateObj);
        return success(true);
    }

    @PutMapping("/update-comment")
    @Operation(summary = "更新表/字段的自定义备注")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:update')")
    public CommonResult<Boolean> updateComment(@Valid @RequestBody AqTableCommentUpdateReqVO reqVO) {
        if ("table".equals(reqVO.getType())) {
            AqTableDO updateObj = new AqTableDO();
            updateObj.setId(reqVO.getId());
            updateObj.setCustomComment(reqVO.getCustomComment());
            tableMapper.updateById(updateObj);
        } else {
            AqFieldDO updateObj = new AqFieldDO();
            updateObj.setId(reqVO.getId());
            updateObj.setCustomComment(reqVO.getCustomComment());
            fieldMapper.updateById(updateObj);
        }
        return success(true);
    }

    // ==================== 访问控制 ====================

    @GetMapping("/access/get")
    @Operation(summary = "获得数据源访问控制配置")
    @Parameter(name = "datasourceId", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:update')")
    public CommonResult<AqDatasourceAccessRespVO> getDatasourceAccess(@RequestParam("datasourceId") Long datasourceId) {
        return success(datasourceAccessService.getAccess(datasourceId));
    }

    @PostMapping("/access/save")
    @Operation(summary = "保存数据源访问控制配置")
    @PreAuthorize("@ss.hasPermission('ai:aq-datasource:update')")
    public CommonResult<Boolean> saveDatasourceAccess(@Valid @RequestBody AqDatasourceAccessSaveReqVO reqVO) {
        datasourceAccessService.saveAccess(reqVO);
        return success(true);
    }

    @GetMapping("/my-list")
    @Operation(summary = "获得当前用户有权限的数据源列表")
    public CommonResult<List<AqDatasourceRespVO>> getMyDatasourceList() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        List<Long> accessibleIds = datasourceAccessService.getAccessibleDatasourceIds(userId);
        if (accessibleIds.isEmpty()) return success(Collections.emptyList());
        List<AqDatasourceDO> list = datasourceService.getDatasourceListByIds(accessibleIds);
        return success(BeanUtils.toBean(list, AqDatasourceRespVO.class));
    }

}
