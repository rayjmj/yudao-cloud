package cn.iocoder.yudao.module.crm.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.download.CrmDownloadFilePageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmDownloadFileDO;

import java.util.Collection;
import java.util.List;

/**
 * CRM 下载中心 Service 接口
 *
 * @author qoder
 */
public interface CrmDownloadFileService {

    /**
     * 获得下载文件
     *
     * @param id 编号
     * @return 下载文件
     */
    CrmDownloadFileDO getDownloadFile(Long id);

    /**
     * 获得下载文件列表
     *
     * @param ids 编号
     * @return 下载文件列表
     */
    List<CrmDownloadFileDO> getDownloadFileList(Collection<Long> ids);

    /**
     * 获得下载文件分页
     *
     * @param pageReqVO 分页查询
     * @return 下载文件分页
     */
    PageResult<CrmDownloadFileDO> getDownloadFilePage(CrmDownloadFilePageReqVO pageReqVO);

    /**
     * 增加下载次数
     *
     * @param id 编号
     */
    void incrementDownloadCount(Long id);

}
