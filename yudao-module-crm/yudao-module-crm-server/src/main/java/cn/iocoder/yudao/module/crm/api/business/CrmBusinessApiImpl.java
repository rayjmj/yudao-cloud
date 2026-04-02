package cn.iocoder.yudao.module.crm.api.business;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.crm.service.business.CrmBusinessAutoCreateService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
@Slf4j
public class CrmBusinessApiImpl implements CrmBusinessApi {

    @Resource
    private CrmBusinessAutoCreateService businessAutoCreateService;

    @Override
    public CommonResult<Boolean> createBusinessFromAttendance(Long userId, Long customerId, String location) {
        try {
            businessAutoCreateService.createBusinessFromAttendance(userId, customerId, location);
            return success(true);
        } catch (Exception e) {
            log.error("[createBusinessFromAttendance] 自动创建商机失败, userId={}", userId, e);
            return success(false);
        }
    }

}
