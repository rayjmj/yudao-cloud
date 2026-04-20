package cn.iocoder.yudao.module.report.service.lreport;

import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareCreateReqVO;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareInfoRespVO;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportShareRespVO;

import java.util.List;

/**
 * LuckReport 报表分享 Service 接口
 */
public interface LreportShareService {

    /** 创建分享链接 */
    LreportShareRespVO createShare(Long templateId, LreportShareCreateReqVO reqVO);

    /** 查询某报表的所有分享 */
    List<LreportShareRespVO> getShareList(Long templateId);

    /** 删除分享 */
    void deleteShare(Long shareId);

    /**
     * 公开访问：根据 token 获取报表信息
     * - 未设密码：直接返回报表路径
     * - 设了密码：requirePassword=true，reportPath=null
     */
    LreportShareInfoRespVO getShareInfo(String token);

    /**
     * 公开访问：验证密码，通过后返回报表路径
     */
    LreportShareInfoRespVO verifySharePassword(String token, String password);
}
