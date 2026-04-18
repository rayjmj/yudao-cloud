package cn.iocoder.yudao.module.databi.controller.admin.dataset;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.dataset.vo.DatasetFieldSaveReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.dataset.vo.DatasetPageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.dataset.vo.DatasetRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.dataset.vo.DatasetSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetFieldDO;
import cn.iocoder.yudao.module.databi.service.dataset.DatasetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 数据集")
@RestController
@RequestMapping("/databi/dataset")
@Validated
public class DatasetController {

    @Resource
    private DatasetService datasetService;

    @PostMapping("/create")
    @Operation(summary = "创建数据集")
    @PreAuthorize("@ss.hasPermission('databi:dataset:create')")
    public CommonResult<Long> createDataset(@Valid @RequestBody DatasetSaveReqVO createReqVO) {
        return success(datasetService.createDataset(BeanUtils.toBean(createReqVO, DatasetDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新数据集")
    @PreAuthorize("@ss.hasPermission('databi:dataset:update')")
    public CommonResult<Boolean> updateDataset(@Valid @RequestBody DatasetSaveReqVO updateReqVO) {
        datasetService.updateDataset(BeanUtils.toBean(updateReqVO, DatasetDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除数据集")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dataset:delete')")
    public CommonResult<Boolean> deleteDataset(@RequestParam("id") Long id) {
        datasetService.deleteDataset(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得数据集")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dataset:query')")
    public CommonResult<DatasetRespVO> getDataset(@RequestParam("id") Long id) {
        DatasetDO dataset = datasetService.getDataset(id);
        return success(BeanUtils.toBean(dataset, DatasetRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得数据集分页")
    @PreAuthorize("@ss.hasPermission('databi:dataset:query')")
    public CommonResult<PageResult<DatasetRespVO>> getDatasetPage(@Valid DatasetPageReqVO pageReqVO) {
        PageResult<DatasetDO> pageResult = datasetService.getDatasetPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DatasetRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得数据集列表")
    @PreAuthorize("@ss.hasPermission('databi:dataset:query')")
    public CommonResult<List<DatasetRespVO>> getDatasetList() {
        List<DatasetDO> list = datasetService.getDatasetList();
        return success(BeanUtils.toBean(list, DatasetRespVO.class));
    }

    @PostMapping("/field/save-batch")
    @Operation(summary = "批量保存数据集字段")
    @PreAuthorize("@ss.hasPermission('databi:dataset:update')")
    public CommonResult<Boolean> saveFieldsBatch(@RequestParam("datasetId") Long datasetId,
                                                 @Valid @RequestBody List<DatasetFieldSaveReqVO> fields) {
        datasetService.saveFieldsBatch(datasetId, BeanUtils.toBean(fields, DatasetFieldDO.class));
        return success(true);
    }

    @GetMapping("/field/list")
    @Operation(summary = "获得数据集字段列表")
    @Parameter(name = "datasetId", description = "数据集编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dataset:query')")
    public CommonResult<List<DatasetFieldDO>> getFieldList(@RequestParam("datasetId") Long datasetId) {
        return success(datasetService.getFields(datasetId));
    }

    @PostMapping("/preview")
    @Operation(summary = "预览数据集数据")
    @PreAuthorize("@ss.hasPermission('databi:dataset:query')")
    public CommonResult<List<Map<String, Object>>> previewData(@RequestParam("datasetId") Long datasetId,
                                                               @RequestBody(required = false) Map<String, Object> params) {
        return success(datasetService.previewData(datasetId, params, 100));
    }

    @PostMapping("/upload-excel")
    @Operation(summary = "上传Excel文件创建数据集")
    @PreAuthorize("@ss.hasPermission('databi:dataset:create')")
    public CommonResult<String> uploadExcel(@RequestParam("file") MultipartFile file) {
        return success(datasetService.uploadExcel(file));
    }

    @PostMapping("/sync-fields")
    @Operation(summary = "同步数据集字段")
    @Parameter(name = "datasetId", description = "数据集编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:dataset:update')")
    public CommonResult<Boolean> syncFields(@RequestParam("datasetId") Long datasetId) {
        datasetService.syncFields(datasetId);
        return success(true);
    }

}
