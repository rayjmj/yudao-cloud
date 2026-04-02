package cn.iocoder.yudao.module.erp.service.quality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityInspectionPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.quality.vo.ErpQualityInspectionSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityInspectionDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.quality.ErpQualityInspectionItemDO;
import cn.iocoder.yudao.module.erp.dal.mysql.quality.ErpQualityInspectionItemMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.quality.ErpQualityInspectionMapper;
import cn.iocoder.yudao.module.erp.dal.redis.no.ErpNoRedisDAO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.QUALITY_INSPECTION_NOT_EXISTS;

@Service
@Validated
public class ErpQualityInspectionServiceImpl implements ErpQualityInspectionService {

    @Resource
    private ErpQualityInspectionMapper inspectionMapper;

    @Resource
    private ErpQualityInspectionItemMapper inspectionItemMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;
    @Resource
    private cn.iocoder.yudao.module.erp.service.stock.ErpProductBatchService productBatchService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInspection(ErpQualityInspectionSaveReqVO createReqVO) {
        ErpQualityInspectionDO inspection = BeanUtils.toBean(createReqVO, ErpQualityInspectionDO.class);
        // 生成检验单号
        String prefix = createReqVO.getInspectionType() == 1 ? ErpNoRedisDAO.IQC_NO_PREFIX : ErpNoRedisDAO.OQC_NO_PREFIX;
        inspection.setInspectionNo(noRedisDAO.generate(prefix));
        inspection.setResult(0); // 待检
        inspection.setInspectionDate(LocalDateTime.now());
        inspectionMapper.insert(inspection);
        // 保存检验项
        if (createReqVO.getItems() != null) {
            createReqVO.getItems().forEach(item -> {
                ErpQualityInspectionItemDO itemDO = BeanUtils.toBean(item, ErpQualityInspectionItemDO.class);
                itemDO.setInspectionId(inspection.getId());
                inspectionItemMapper.insert(itemDO);
            });
        }
        return inspection.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInspection(ErpQualityInspectionSaveReqVO updateReqVO) {
        validateInspectionExists(updateReqVO.getId());
        ErpQualityInspectionDO updateObj = BeanUtils.toBean(updateReqVO, ErpQualityInspectionDO.class);
        inspectionMapper.updateById(updateObj);
        // 重建明细
        inspectionItemMapper.deleteByInspectionId(updateReqVO.getId());
        if (updateReqVO.getItems() != null) {
            updateReqVO.getItems().forEach(item -> {
                ErpQualityInspectionItemDO itemDO = BeanUtils.toBean(item, ErpQualityInspectionItemDO.class);
                itemDO.setInspectionId(updateReqVO.getId());
                inspectionItemMapper.insert(itemDO);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInspection(Long id) {
        validateInspectionExists(id);
        inspectionMapper.deleteById(id);
        inspectionItemMapper.deleteByInspectionId(id);
    }

    @Override
    public ErpQualityInspectionDO getInspection(Long id) {
        return inspectionMapper.selectById(id);
    }

    @Override
    public PageResult<ErpQualityInspectionDO> getInspectionPage(ErpQualityInspectionPageReqVO pageReqVO) {
        return inspectionMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ErpQualityInspectionItemDO> getInspectionItemsByInspectionId(Long inspectionId) {
        return inspectionItemMapper.selectListByInspectionId(inspectionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInspectionResult(Long id, Integer result) {
        ErpQualityInspectionDO inspection = validateInspectionExists(id);
        inspectionMapper.updateById(ErpQualityInspectionDO.builder().id(id).result(result).build());

        if (result == 2 && inspection.getBatchId() != null) {
            productBatchService.updateBatchStatus(inspection.getBatchId(), 1);
        }
    }

    private ErpQualityInspectionDO validateInspectionExists(Long id) {
        ErpQualityInspectionDO inspection = inspectionMapper.selectById(id);
        if (inspection == null) {
            throw exception(QUALITY_INSPECTION_NOT_EXISTS);
        }
        return inspection;
    }

}
