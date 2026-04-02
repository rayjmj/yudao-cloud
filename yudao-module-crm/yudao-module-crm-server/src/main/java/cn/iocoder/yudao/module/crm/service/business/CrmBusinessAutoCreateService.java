package cn.iocoder.yudao.module.crm.service.business;

import cn.iocoder.yudao.module.crm.controller.admin.business.vo.business.CrmBusinessSaveReqVO;
import cn.iocoder.yudao.module.crm.service.contact.CrmContactService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * CRM 商机自动创建 Service
 * 人业集成：考勤打卡→拜访记录→商机 / 销售报告→商机
 */
@Service
@Slf4j
public class CrmBusinessAutoCreateService {

    @Resource
    private CrmBusinessService businessService;

    /**
     * 根据考勤打卡自动创建拜访记录和商机
     *
     * @param userId 员工用户ID
     * @param customerId 客户ID（通过打卡地点匹配最近客户）
     * @param location 打卡地点
     */
    public void createBusinessFromAttendance(Long userId, Long customerId, String location) {
        if (customerId == null) {
            log.debug("[createBusinessFromAttendance] 无法匹配客户，跳过。userId={}, location={}", userId, location);
            return;
        }
        // 创建商机
        CrmBusinessSaveReqVO reqVO = new CrmBusinessSaveReqVO();
        reqVO.setName("拜访自动商机-" + location + "-" + LocalDateTime.now().toLocalDate());
        reqVO.setCustomerId(customerId);
        reqVO.setOwnerUserId(userId);
        reqVO.setContactNextTime(LocalDateTime.now().plusDays(7)); // 默认7天后跟进
        reqVO.setRemark("由考勤打卡自动生成，打卡地点：" + location);

        try {
            Long bizId = businessService.createBusiness(reqVO, userId);
            log.info("[createBusinessFromAttendance] 自动创建商机成功，bizId={}, userId={}, customerId={}",
                    bizId, userId, customerId);
        } catch (Exception e) {
            log.error("[createBusinessFromAttendance] 自动创建商机失败，userId={}, customerId={}",
                    userId, customerId, e);
        }
    }

    /**
     * 根据销售报告自动生成商机
     *
     * @param userId 员工用户ID
     * @param reportContent 报告内容（可解析客户名称、产品需求）
     */
    public void createBusinessFromReport(Long userId, String reportContent) {
        if (reportContent == null || reportContent.isEmpty()) {
            return;
        }
        // 从报告中提取关键信息（简化实现：用报告内容作为商机名称）
        CrmBusinessSaveReqVO reqVO = new CrmBusinessSaveReqVO();
        reqVO.setName("报告商机-" + LocalDateTime.now().toLocalDate());
        reqVO.setOwnerUserId(userId);
        reqVO.setContactNextTime(LocalDateTime.now().plusDays(3));
        reqVO.setRemark("由销售报告自动生成。\n报告内容：" + reportContent.substring(0, Math.min(200, reportContent.length())));

        try {
            Long bizId = businessService.createBusiness(reqVO, userId);
            log.info("[createBusinessFromReport] 自动创建商机成功，bizId={}, userId={}", bizId, userId);
        } catch (Exception e) {
            log.error("[createBusinessFromReport] 自动创建商机失败，userId={}", userId, e);
        }
    }
}
