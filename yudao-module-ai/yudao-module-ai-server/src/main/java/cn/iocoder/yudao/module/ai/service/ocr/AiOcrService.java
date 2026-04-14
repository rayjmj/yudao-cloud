package cn.iocoder.yudao.module.ai.service.ocr;

import cn.iocoder.yudao.module.ai.controller.admin.ocr.vo.AiOcrInvoiceRespVO;
import cn.iocoder.yudao.module.ai.controller.admin.ocr.vo.AiOcrReceiptRespVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * AI OCR 识别 Service 接口
 *
 * 支持发票、收据等票据类型的 OCR 识别与结构化提取
 */
public interface AiOcrService {

    /**
     * 识别发票图片/文件，返回结构化发票数据
     *
     * @param file 发票图片/PDF 文件
     * @return 发票识别结果
     */
    AiOcrInvoiceRespVO parseInvoice(MultipartFile file);

    /**
     * 识别单张收据/票据，返回结构化费用数据
     *
     * @param file 收据图片/PDF 文件
     * @return 收据识别结果
     */
    AiOcrReceiptRespVO parseReceipt(MultipartFile file);

    /**
     * 批量识别收据/票据，返回多条结构化费用数据
     *
     * @param files 多张收据图片/PDF 文件
     * @return 收据识别结果列表
     */
    List<AiOcrReceiptRespVO> parseReceiptBatch(MultipartFile[] files);

}
