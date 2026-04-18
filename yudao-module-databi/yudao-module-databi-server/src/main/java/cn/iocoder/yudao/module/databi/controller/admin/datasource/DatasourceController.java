package cn.iocoder.yudao.module.databi.controller.admin.datasource;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.datasource.vo.DatasourcePageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.datasource.vo.DatasourceRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.datasource.vo.DatasourceSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.FieldMetaDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.TableMetaDO;
import cn.iocoder.yudao.module.databi.service.datasource.DatasourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 数据源")
@RestController
@RequestMapping("/databi/datasource")
@Validated
public class DatasourceController {

    @Resource
    private DatasourceService datasourceService;

    @PostMapping("/create")
    @Operation(summary = "创建数据源")
    @PreAuthorize("@ss.hasPermission('databi:datasource:create')")
    public CommonResult<Long> createDatasource(@Valid @RequestBody DatasourceSaveReqVO createReqVO) {
        return success(datasourceService.createDatasource(BeanUtils.toBean(createReqVO, DatasourceDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新数据源")
    @PreAuthorize("@ss.hasPermission('databi:datasource:update')")
    public CommonResult<Boolean> updateDatasource(@Valid @RequestBody DatasourceSaveReqVO updateReqVO) {
        datasourceService.updateDatasource(BeanUtils.toBean(updateReqVO, DatasourceDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除数据源")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:datasource:delete')")
    public CommonResult<Boolean> deleteDatasource(@RequestParam("id") Long id) {
        datasourceService.deleteDatasource(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得数据源")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:datasource:query')")
    public CommonResult<DatasourceRespVO> getDatasource(@RequestParam("id") Long id) {
        DatasourceDO datasource = datasourceService.getDatasource(id);
        return success(BeanUtils.toBean(datasource, DatasourceRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得数据源分页")
    @PreAuthorize("@ss.hasPermission('databi:datasource:query')")
    public CommonResult<PageResult<DatasourceRespVO>> getDatasourcePage(@Valid DatasourcePageReqVO pageReqVO) {
        PageResult<DatasourceDO> pageResult = datasourceService.getDatasourcePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DatasourceRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得数据源列表")
    @PreAuthorize("@ss.hasPermission('databi:datasource:query')")
    public CommonResult<List<DatasourceRespVO>> getDatasourceList() {
        List<DatasourceDO> list = datasourceService.getDatasourceList();
        return success(BeanUtils.toBean(list, DatasourceRespVO.class));
    }

    @PostMapping("/test-connection")
    @Operation(summary = "测试数据源连接")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:datasource:update')")
    public CommonResult<Boolean> testConnection(@RequestParam("id") Long id) {
        return success(datasourceService.testConnection(id));
    }

    @PostMapping("/sync-schema")
    @Operation(summary = "同步数据源元数据")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:datasource:update')")
    public CommonResult<Boolean> syncSchema(@RequestParam("id") Long id) {
        datasourceService.syncSchema(id);
        return success(true);
    }

    @GetMapping("/tables")
    @Operation(summary = "获得数据源表列表")
    @Parameter(name = "id", description = "数据源编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:datasource:query')")
    public CommonResult<List<TableMetaDO>> getTables(@RequestParam("id") Long id) {
        return success(datasourceService.getTables(id));
    }

    @GetMapping("/fields")
    @Operation(summary = "获得表字段列表")
    @Parameters({
            @Parameter(name = "id", description = "数据源编号", required = true, example = "1024"),
            @Parameter(name = "tableName", description = "表名", required = true, example = "sys_user")
    })
    @PreAuthorize("@ss.hasPermission('databi:datasource:query')")
    public CommonResult<List<FieldMetaDO>> getFields(@RequestParam("id") Long id,
                                                     @RequestParam("tableName") String tableName) {
        return success(datasourceService.getFields(id, tableName));
    }

}
