package cn.iocoder.yudao.module.report.service.lreport;

import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareCreateReqVO;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareInfoRespVO;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareRespVO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportShareDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateDO;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportShareMapper;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportTemplateMapper;
import com.luck.report.core.exception.ReportException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LreportShareServiceImpl implements LreportShareService {

    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Resource
    private LreportShareMapper shareMapper;

    @Resource(name = "lreportTemplateMapper")
    private LreportTemplateMapper templateMapper;

    /** 注入模板服务，复用报表级别权限检查 */
    @Resource
    private LreportTemplateService templateService;

    @Override
    public LreportShareRespVO createShare(Long templateId, LreportShareCreateReqVO reqVO) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        // 创建分享链接需要至少 edit 权限（view 只能读，不能把访问权延伸到系统外）
        templateService.checkReportPermission(template, "edit");

        LreportShareDO share = LreportShareDO.builder()
                .templateId(templateId)
                .token(UUID.randomUUID().toString().replace("-", ""))
                .password(reqVO.getPassword() != null && !reqVO.getPassword().isBlank()
                        ? PASSWORD_ENCODER.encode(reqVO.getPassword()) : null)
                .expireTime(reqVO.getExpireTime())
                .fixedParams(reqVO.getFixedParams())
                .viewCount(0)
                .build();
        shareMapper.insert(share);

        log.info("[LreportShare][createShare] 创建分享: templateId={}, token={}", templateId, share.getToken());
        return toRespVO(share);
    }

    @Override
    public List<LreportShareRespVO> getShareList(Long templateId) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        // 查看所有分享链接需要 manage 权限
        templateService.checkReportPermission(template, "manage");
        return shareMapper.selectByTemplateId(templateId).stream()
                .map(this::toRespVO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteShare(Long shareId) {
        LreportShareDO share = shareMapper.selectById(shareId);
        if (share == null) throw new ReportException("分享不存在");
        shareMapper.deleteById(shareId);
        log.info("[LreportShare][deleteShare] 删除分享: id={}", shareId);
    }

    @Override
    public LreportShareInfoRespVO getShareInfo(String token) {
        LreportShareDO share = getAndValidateShare(token);
        if (share == null) {
            LreportShareInfoRespVO resp = new LreportShareInfoRespVO();
            resp.setExpired(true);
            return resp;
        }

        LreportTemplateDO template = templateMapper.selectById(share.getTemplateId());
        LreportShareInfoRespVO resp = new LreportShareInfoRespVO();
        resp.setReportName(template != null ? template.getName() : "");
        resp.setExpired(false);

        if (share.getPassword() != null) {
            // 需要密码，不返回报表路径
            resp.setRequirePassword(true);
            resp.setReportPath(null);
        } else {
            resp.setRequirePassword(false);
            resp.setReportPath(template != null ? template.getPath() : null);
            resp.setFixedParams(share.getFixedParams());
            shareMapper.incrementViewCount(share.getId());
        }
        return resp;
    }

    @Override
    public LreportShareInfoRespVO verifySharePassword(String token, String password) {
        LreportShareDO share = getAndValidateShare(token);
        if (share == null) {
            LreportShareInfoRespVO resp = new LreportShareInfoRespVO();
            resp.setExpired(true);
            return resp;
        }

        LreportShareInfoRespVO resp = new LreportShareInfoRespVO();
        if (share.getPassword() == null || PASSWORD_ENCODER.matches(password, share.getPassword())) {
            LreportTemplateDO template = templateMapper.selectById(share.getTemplateId());
            resp.setRequirePassword(false);
            resp.setExpired(false);
            resp.setReportName(template != null ? template.getName() : "");
            resp.setReportPath(template != null ? template.getPath() : null);
            resp.setFixedParams(share.getFixedParams());
            shareMapper.incrementViewCount(share.getId());
        } else {
            throw new ReportException("密码错误");
        }
        return resp;
    }

    // ===================== 私有方法 =====================

    /** 查找并校验分享（是否存在、是否过期） */
    private LreportShareDO getAndValidateShare(String token) {
        LreportShareDO share = shareMapper.selectByToken(token);
        if (share == null) return null;
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            return null; // 已过期
        }
        return share;
    }

    private LreportShareRespVO toRespVO(LreportShareDO share) {
        LreportShareRespVO vo = new LreportShareRespVO();
        vo.setId(share.getId());
        vo.setTemplateId(share.getTemplateId());
        vo.setToken(share.getToken());
        vo.setHasPassword(share.getPassword() != null);
        vo.setExpireTime(share.getExpireTime());
        vo.setFixedParams(share.getFixedParams());
        vo.setViewCount(share.getViewCount());
        vo.setCreateTime(share.getCreateTime());
        vo.setExpired(share.getExpireTime() != null
                && share.getExpireTime().isBefore(LocalDateTime.now()));
        return vo;
    }
}
