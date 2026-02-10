package cn.iocoder.yudao.module.bpm.service.message.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * BPM 发送流程发起成功 Request DTO
 */
@Data
public class BpmMessageSendWhenProcessInstanceCreatedReqDTO {

    @NotEmpty(message = "流程实例的编号不能为空")
    private String processInstanceId;
    @NotEmpty(message = "流程实例的名字不能为空")
    private String processInstanceName;
    @NotNull(message = "发起人的用户编号不能为空")
    private Long startUserId;

}
