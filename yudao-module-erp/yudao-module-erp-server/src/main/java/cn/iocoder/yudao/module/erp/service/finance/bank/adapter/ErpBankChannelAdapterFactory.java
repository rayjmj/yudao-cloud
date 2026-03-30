package cn.iocoder.yudao.module.erp.service.finance.bank.adapter;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 银企直连适配器工厂
 *
 * 根据银行编码路由到对应的适配器实现
 */
@Component
public class ErpBankChannelAdapterFactory {

    private final Map<String, ErpBankChannelAdapter> adapterMap = new HashMap<>();

    @Resource
    public void setAdapters(List<ErpBankChannelAdapter> adapters) {
        for (ErpBankChannelAdapter adapter : adapters) {
            adapterMap.put(adapter.getBankCode(), adapter);
        }
    }

    /**
     * 根据银行编码获取适配器
     *
     * @param bankCode 银行编码（如 CMB、ICBC、MOCK）
     * @return 适配器实例，未找到返回 null
     */
    public ErpBankChannelAdapter getAdapter(String bankCode) {
        return adapterMap.get(bankCode);
    }

    /**
     * 根据银行编码获取适配器，如果不存在则返回 Mock 适配器
     */
    public ErpBankChannelAdapter getAdapterOrMock(String bankCode) {
        ErpBankChannelAdapter adapter = adapterMap.get(bankCode);
        if (adapter == null) {
            adapter = adapterMap.get("MOCK");
        }
        return adapter;
    }

}
