package cn.iocoder.yudao.module.erp.job.stock;

import cn.iocoder.yudao.module.erp.service.stock.ErpStockTransferSuggestionService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ErpStockTransferSuggestionJob {

    @Resource
    private ErpStockTransferSuggestionService transferSuggestionService;

    @XxlJob("stockTransferSuggestionJob")
    public void execute() throws Exception {
        log.info("[stockTransferSuggestionJob] 开始生成库存调拨建议");
        transferSuggestionService.generateTransferSuggestions();
        log.info("[stockTransferSuggestionJob] 库存调拨建议生成完成");
    }

}
