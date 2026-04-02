package cn.iocoder.yudao.module.system.api.sign.event;

import cn.hutool.core.util.StrUtil;
import org.springframework.context.ApplicationListener;

/**
 * {@link ElectronicSignStatusEvent} 的监听器基类
 *
 * 各业务模块继承此类，按 bizType 过滤，实现 onEvent 处理签署结果
 */
public abstract class ElectronicSignStatusEventListener
        implements ApplicationListener<ElectronicSignStatusEvent> {

    @Override
    public final void onApplicationEvent(ElectronicSignStatusEvent event) {
        if (!StrUtil.equals(event.getBizType(), getBizType())) {
            return;
        }
        onEvent(event);
    }

    /**
     * @return 监听的业务类型，如 "contract"、"purchase_contract"
     */
    protected abstract String getBizType();

    /**
     * 处理签署状态变更事件
     *
     * @param event 签署状态变更事件
     */
    protected abstract void onEvent(ElectronicSignStatusEvent event);

}
