package cn.iocoder.yudao.module.ai.controller.admin.ocr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ai.controller.admin.ocr.vo.AiOcrInvoiceRespVO;
import cn.iocoder.yudao.module.ai.controller.admin.ocr.vo.AiOcrReceiptRespVO;
import cn.iocoder.yudao.module.ai.service.ocr.AiOcrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * AI OCR 票据识别 — 工具型 API
 *
 * 本接口不作为独立页面，而是由各业务表单（ERP 发票录入、OA 费用报销等）内嵌调用。
 * 权限由调用方的业务模块各自控制，此处仅要求登录即可访问。
 */
@Tag(name = "管理后台 - AI OCR 票据识别")
@RestController
@RequestMapping("/ai/ocr")
public class AiOcrController {

    @Resource
    private AiOcrService ocrService;

    @PostMapping("/parse-invoice")
    @Operation(summary = "识别发票", description = "上传发票图片/PDF，AI 识别并返回结构化发票数据。由 ERP 发票表单内嵌调用。")
    public CommonResult<AiOcrInvoiceRespVO> parseInvoice(@RequestParam("file") MultipartFile file) {
        return success(ocrService.parseInvoice(file));
    }

    @PostMapping("/parse-receipt")
    @Operation(summary = "识别收据", description = "上传收据/票据图片，AI 识别并返回结构化费用数据。由 OA 报销表单内嵌调用。")
    public CommonResult<AiOcrReceiptRespVO> parseReceipt(@RequestParam("file") MultipartFile file) {
        return success(ocrService.parseReceipt(file));
    }

    @PostMapping("/parse-receipt-batch")
    @Operation(summary = "批量识别收据", description = "上传多张收据/票据图片，AI 批量识别。由 OA 报销表单内嵌调用。")
    public CommonResult<List<AiOcrReceiptRespVO>> parseReceiptBatch(@RequestParam("files") MultipartFile[] files) {
        return success(ocrService.parseReceiptBatch(files));
    }

}
