package cn.iocoder.yudao.module.system.api.sign.event;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * 电子签署状态变更事件
 *
 * 当签署完成/拒签/撤回时触发，业务模块可监听此事件回写自身状态
 */
@SuppressWarnings("ALL")
@Data
public class ElectronicSignStatusEvent extends ApplicationEvent {

    /**
     * 签署记录编号
     */
    @NotNull(message = "签署记录编号不能为空")
    private Long id;

    /**
     * 业务类型：contract/order/receipt/purchase_contract 等
     */
    @NotNull(message = "业务类型不能为空")
    private String bizType;

    /**
     * 业务ID
     */
    @NotNull(message = "业务ID不能为空")
    private Long bizId;

    /**
     * 签署状态：2-已完成 3-已拒签 4-已撤回
     */
    @NotNull(message = "签署状态不能为空")
    private Integer status;

    /**
     * 签署完成文件URL
     */
    private String signedUrl;

    public ElectronicSignStatusEvent() {
        super(new Object());
    }

    public ElectronicSignStatusEvent(Object source) {
        super(source);
    }

}
