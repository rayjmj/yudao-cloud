package cn.iocoder.yudao.module.infra.service.cloud;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer.CloudTransferRecordCreateReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer.CloudTransferRecordPageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudTransferRecordDO;
import cn.iocoder.yudao.module.infra.dal.mysql.cloud.CloudTransferRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * 云盘传输记录 Service 实现类
 */
@Service
@Validated
public class CloudTransferRecordServiceImpl implements CloudTransferRecordService {

    @Resource
    private CloudTransferRecordMapper transferRecordMapper;

    @Override
    public Long createTransferRecord(CloudTransferRecordCreateReqVO createReqVO) {
        CloudTransferRecordDO record = BeanUtils.toBean(createReqVO, CloudTransferRecordDO.class);
        transferRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public PageResult<CloudTransferRecordDO> getTransferRecordPage(CloudTransferRecordPageReqVO pageReqVO, Long userId) {
        return transferRecordMapper.selectPage(pageReqVO, userId);
    }

    @Override
    public void clearTransferRecords(Long userId, Integer type) {
        transferRecordMapper.deleteByCreator(userId, type);
    }

    @Override
    public void deleteTransferRecords(Long userId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        // 仅删除属于当前用户的记录
        transferRecordMapper.deleteByIdsAndCreator(ids, userId);
    }

}
