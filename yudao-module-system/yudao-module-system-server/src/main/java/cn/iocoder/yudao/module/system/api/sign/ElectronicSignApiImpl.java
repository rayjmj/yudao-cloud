package cn.iocoder.yudao.module.system.api.sign;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.api.sign.dto.ElectronicSignRecordRespDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRecordDO;
import cn.iocoder.yudao.module.system.service.sign.ElectronicSignService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
public class ElectronicSignApiImpl implements ElectronicSignApi {

    @Resource
    private ElectronicSignService electronicSignService;

    @Override
    public CommonResult<Long> createSignFlow(String bizType, Long bizId, String documentUrl) {
        return success(electronicSignService.createSignFlow(bizType, bizId, documentUrl));
    }

    @Override
    public CommonResult<Boolean> completeSign(Long id, String signedUrl) {
        electronicSignService.completeSign(id, signedUrl);
        return success(true);
    }

    @Override
    public CommonResult<ElectronicSignRecordRespDTO> getSignRecordByBiz(String bizType, Long bizId) {
        ElectronicSignRecordDO record = electronicSignService.getSignRecordByBiz(bizType, bizId);
        return success(BeanUtils.toBean(record, ElectronicSignRecordRespDTO.class));
    }

}
