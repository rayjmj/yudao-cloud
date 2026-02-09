package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.download.CrmDownloadFilePageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmDownloadFileDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmDownloadFileMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;

/**
 * CRM 下载中心 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmDownloadFileServiceImpl implements CrmDownloadFileService {

    @Resource
    private CrmDownloadFileMapper downloadFileMapper;

    @Override
    public CrmDownloadFileDO getDownloadFile(Long id) {
        return downloadFileMapper.selectById(id);
    }

    @Override
    public List<CrmDownloadFileDO> getDownloadFileList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return downloadFileMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmDownloadFileDO> getDownloadFilePage(CrmDownloadFilePageReqVO pageReqVO) {
        return downloadFileMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementDownloadCount(Long id) {
        CrmDownloadFileDO downloadFile = downloadFileMapper.selectById(id);
        if (downloadFile != null) {
            CrmDownloadFileDO update = new CrmDownloadFileDO()
                    .setId(id)
                    .setDownloadCount(downloadFile.getDownloadCount() + 1);
            downloadFileMapper.updateById(update);
        }
    }

}
