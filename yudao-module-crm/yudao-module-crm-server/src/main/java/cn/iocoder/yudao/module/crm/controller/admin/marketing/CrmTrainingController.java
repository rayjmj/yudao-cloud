package cn.iocoder.yudao.module.crm.controller.admin.marketing;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingTrainingPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingTrainingRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingTrainingSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingTrainingDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingTrainingRecordDO;
import cn.iocoder.yudao.module.crm.service.marketing.MarketingTrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 医师培训")
@RestController
@RequestMapping("/crm/training")
public class CrmTrainingController {

    @Resource
    private MarketingTrainingService trainingService;

    @PostMapping("/create")
    @Operation(summary = "创建培训")
    @PreAuthorize("@ss.hasPermission('crm:training:create')")
    public CommonResult<Long> createTraining(@Valid @RequestBody MarketingTrainingSaveReqVO createReqVO) {
        return success(trainingService.createTraining(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新培训")
    @PreAuthorize("@ss.hasPermission('crm:training:update')")
    public CommonResult<Boolean> updateTraining(@Valid @RequestBody MarketingTrainingSaveReqVO updateReqVO) {
        trainingService.updateTraining(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除培训")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:training:delete')")
    public CommonResult<Boolean> deleteTraining(@RequestParam("id") Long id) {
        trainingService.deleteTraining(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得培训详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:training:query')")
    public CommonResult<MarketingTrainingRespVO> getTraining(@RequestParam("id") Long id) {
        MarketingTrainingDO training = trainingService.getTraining(id);
        MarketingTrainingRespVO respVO = BeanUtils.toBean(training, MarketingTrainingRespVO.class);
        if (respVO != null) {
            List<MarketingTrainingRecordDO> records = trainingService.getTrainingRecordListByTrainingId(id);
            respVO.setRecords(BeanUtils.toBean(records, MarketingTrainingRespVO.TrainingRecordVO.class));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得培训分页")
    @PreAuthorize("@ss.hasPermission('crm:training:query')")
    public CommonResult<PageResult<MarketingTrainingRespVO>> getTrainingPage(@Valid MarketingTrainingPageReqVO pageReqVO) {
        PageResult<MarketingTrainingDO> pageResult = trainingService.getTrainingPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MarketingTrainingRespVO.class));
    }

}
