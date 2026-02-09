package cn.iocoder.yudao.module.bpm.service.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceGroupPageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceGroupSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceGroupDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceGroupMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.ATTENDANCE_GROUP_NOT_EXISTS;

@Service
@Validated
public class BpmAttendanceGroupServiceImpl implements BpmAttendanceGroupService {

    @Resource
    private BpmAttendanceGroupMapper groupMapper;

    @Override
    public Long createGroup(BpmAttendanceGroupSaveReqVO createReqVO) {
        BpmAttendanceGroupDO group = BpmAttendanceGroupDO.builder()
                .name(createReqVO.getName())
                .type(createReqVO.getType())
                .memberUserIds(createReqVO.getMemberUserIds())
                .memberDeptIds(createReqVO.getMemberDeptIds())
                .leaderUserIds(createReqVO.getLeaderUserIds())
                .status(createReqVO.getStatus())
                .remark(createReqVO.getRemark())
                .build();
        groupMapper.insert(group);
        return group.getId();
    }

    @Override
    public void updateGroup(BpmAttendanceGroupSaveReqVO updateReqVO) {
        // 校验存在
        validateGroupExists(updateReqVO.getId());
        // 更新
        BpmAttendanceGroupDO updateObj = BpmAttendanceGroupDO.builder()
                .id(updateReqVO.getId())
                .name(updateReqVO.getName())
                .type(updateReqVO.getType())
                .memberUserIds(updateReqVO.getMemberUserIds())
                .memberDeptIds(updateReqVO.getMemberDeptIds())
                .leaderUserIds(updateReqVO.getLeaderUserIds())
                .status(updateReqVO.getStatus())
                .remark(updateReqVO.getRemark())
                .build();
        groupMapper.updateById(updateObj);
    }

    @Override
    public void deleteGroup(Long id) {
        validateGroupExists(id);
        groupMapper.deleteById(id);
    }

    @Override
    public BpmAttendanceGroupDO getGroup(Long id) {
        return groupMapper.selectById(id);
    }

    @Override
    public PageResult<BpmAttendanceGroupDO> getGroupPage(BpmAttendanceGroupPageReqVO pageReqVO) {
        return groupMapper.selectPage(pageReqVO);
    }

    @Override
    public List<BpmAttendanceGroupDO> getGroupSimpleList() {
        return groupMapper.selectList(new LambdaQueryWrapperX<BpmAttendanceGroupDO>()
                .eq(BpmAttendanceGroupDO::getStatus, 0) // 只查开启的
                .orderByAsc(BpmAttendanceGroupDO::getId));
    }

    private void validateGroupExists(Long id) {
        if (groupMapper.selectById(id) == null) {
            throw exception(ATTENDANCE_GROUP_NOT_EXISTS);
        }
    }

}
