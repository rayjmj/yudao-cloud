package cn.iocoder.yudao.module.system.service.im;

import cn.iocoder.yudao.module.system.controller.admin.im.vo.GroupCallStartReqVO;
import cn.iocoder.yudao.module.system.controller.admin.im.vo.ImCallTokenRespVO;

public interface GroupCallService {

    ImCallTokenRespVO startGroupCall(GroupCallStartReqVO reqVO, Long userId);

    ImCallTokenRespVO joinGroupCall(Long callId, Long userId);

    void leaveGroupCall(Long callId, Long userId);
}
