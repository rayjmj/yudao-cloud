package cn.iocoder.yudao.module.aiquotient.controller.admin.training;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTrainingPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTrainingRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.training.vo.AqTrainingSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.training.AqTrainingDO;
import cn.iocoder.yudao.module.aiquotient.service.training.AqTrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 智能问数训练样例")
@RestController
@RequestMapping("/aiquotient/training")
@Validated
public class AqTrainingController {

    @Resource
    private AqTrainingService trainingService;

    @PostMapping("/create")
    @Operation(summary = "创建训练样例")
    @PreAuthorize("@ss.hasPermission('ai:aq-training:create')")
    public CommonResult<Long> createTraining(@Valid @RequestBody AqTrainingSaveReqVO createReqVO) {
        return success(trainingService.createTraining(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新训练样例")
    @PreAuthorize("@ss.hasPermission('ai:aq-training:update')")
    public CommonResult<Boolean> updateTraining(@Valid @RequestBody AqTrainingSaveReqVO updateReqVO) {
        trainingService.updateTraining(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除训练样例")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-training:delete')")
    public CommonResult<Boolean> deleteTraining(@RequestParam("id") Long id) {
        trainingService.deleteTraining(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得训练样例")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('ai:aq-training:query')")
    public CommonResult<AqTrainingRespVO> getTraining(@RequestParam("id") Long id) {
        AqTrainingDO training = trainingService.getTraining(id);
        return success(BeanUtils.toBean(training, AqTrainingRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得训练样例分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-training:query')")
    public CommonResult<PageResult<AqTrainingRespVO>> getTrainingPage(@Valid AqTrainingPageReqVO pageReqVO) {
        PageResult<AqTrainingDO> pageResult = trainingService.getTrainingPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AqTrainingRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得指定数据源的训练样例列表")
    @Parameter(name = "datasourceId", description = "数据源编号", required = true)
    @PreAuthorize("@ss.hasPermission('ai:aq-training:query')")
    public CommonResult<List<AqTrainingRespVO>> getTrainingListByDatasourceId(@RequestParam("datasourceId") Long datasourceId) {
        List<AqTrainingDO> list = trainingService.getTrainingListByDatasourceId(datasourceId);
        return success(BeanUtils.toBean(list, AqTrainingRespVO.class));
    }

}
