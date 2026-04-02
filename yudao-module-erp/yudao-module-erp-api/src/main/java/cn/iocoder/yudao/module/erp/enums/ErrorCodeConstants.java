package cn.iocoder.yudao.module.erp.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * ERP 错误码枚举类
 * <p>
 * erp 系统，使用 1-030-000-000 段
 */
public interface ErrorCodeConstants {

    // ========== ERP 供应商（1-030-100-000） ==========
    ErrorCode SUPPLIER_NOT_EXISTS = new ErrorCode(1_030_100_000, "供应商不存在");
    ErrorCode SUPPLIER_NOT_ENABLE = new ErrorCode(1_030_100_000, "供应商({})未启用");

    // ========== ERP 采购订单（1-030-101-000） ==========
    ErrorCode PURCHASE_ORDER_NOT_EXISTS = new ErrorCode(1_030_101_000, "采购订单不存在");
    ErrorCode PURCHASE_ORDER_DELETE_FAIL_APPROVE = new ErrorCode(1_030_101_001, "采购订单({})已审核，无法删除");
    ErrorCode PURCHASE_ORDER_PROCESS_FAIL = new ErrorCode(1_030_101_002, "反审核失败，只有已审核的采购订单才能反审核");
    ErrorCode PURCHASE_ORDER_APPROVE_FAIL = new ErrorCode(1_030_101_003, "审核失败，只有未审核的采购订单才能审核");
    ErrorCode PURCHASE_ORDER_NO_EXISTS = new ErrorCode(1_030_101_004, "生成采购单号失败，请重新提交");
    ErrorCode PURCHASE_ORDER_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_101_005, "采购订单({})已审核，无法修改");
    ErrorCode PURCHASE_ORDER_NOT_APPROVE = new ErrorCode(1_030_101_006, "采购订单未审核，无法操作");
    ErrorCode PURCHASE_ORDER_ITEM_IN_FAIL_PRODUCT_EXCEED = new ErrorCode(1_030_101_007, "采购订单项({})超过最大允许入库数量({})");
    ErrorCode PURCHASE_ORDER_PROCESS_FAIL_EXISTS_IN = new ErrorCode(1_030_101_008, "反审核失败，已存在对应的采购入库单");
ErrorCode PURCHASE_ORDER_ITEM_RETURN_FAIL_IN_EXCEED = new ErrorCode(1_030_101_009, "采购订单项({})超过最大允许退货数量({})");
    ErrorCode PURCHASE_ORDER_PROCESS_FAIL_EXISTS_RETURN = new ErrorCode(1_030_101_010, "反审核失败，已存在对应的采购退货单");

    // ========== ERP 采购入库（1-030-102-000） ==========
    ErrorCode PURCHASE_IN_NOT_EXISTS = new ErrorCode(1_030_102_000, "采购入库单不存在");
    ErrorCode PURCHASE_IN_DELETE_FAIL_APPROVE = new ErrorCode(1_030_102_001, "采购入库单({})已审核，无法删除");
    ErrorCode PURCHASE_IN_PROCESS_FAIL = new ErrorCode(1_030_102_002, "反审核失败，只有已审核的入库单才能反审核");
    ErrorCode PURCHASE_IN_APPROVE_FAIL = new ErrorCode(1_030_102_003, "审核失败，只有未审核的入库单才能审核");
    ErrorCode PURCHASE_IN_NO_EXISTS = new ErrorCode(1_030_102_004, "生成入库单失败，请重新提交");
    ErrorCode PURCHASE_IN_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_102_005, "采购入库单({})已审核，无法修改");
    ErrorCode PURCHASE_IN_NOT_APPROVE = new ErrorCode(1_030_102_006, "采购入库单未审核，无法操作");
    ErrorCode PURCHASE_IN_FAIL_PAYMENT_PRICE_EXCEED = new ErrorCode(1_030_102_007, "付款金额({})超过采购入库单总金额({})");
    ErrorCode PURCHASE_IN_PROCESS_FAIL_EXISTS_PAYMENT = new ErrorCode(1_030_102_008, "反审核失败，已存在对应的付款单");

    // ========== ERP 采购退货（1-030-103-000） ==========
    ErrorCode PURCHASE_RETURN_NOT_EXISTS = new ErrorCode(1_030_103_000, "采购退货单不存在");
    ErrorCode PURCHASE_RETURN_DELETE_FAIL_APPROVE = new ErrorCode(1_030_103_001, "采购退货单({})已审核，无法删除");
    ErrorCode PURCHASE_RETURN_PROCESS_FAIL = new ErrorCode(1_030_103_002, "反审核失败，只有已审核的退货单才能反审核");
    ErrorCode PURCHASE_RETURN_APPROVE_FAIL = new ErrorCode(1_030_103_003, "审核失败，只有未审核的退货单才能审核");
    ErrorCode PURCHASE_RETURN_NO_EXISTS = new ErrorCode(1_030_103_004, "生成退货单失败，请重新提交");
    ErrorCode PURCHASE_RETURN_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_103_005, "采购退货单({})已审核，无法修改");
    ErrorCode PURCHASE_RETURN_NOT_APPROVE = new ErrorCode(1_030_103_006, "采购退货单未审核，无法操作");
    ErrorCode PURCHASE_RETURN_FAIL_REFUND_PRICE_EXCEED = new ErrorCode(1_030_103_007, "退款金额({})超过采购退货单总金额({})");
    ErrorCode PURCHASE_RETURN_PROCESS_FAIL_EXISTS_REFUND = new ErrorCode(1_030_103_008, "反审核失败，已存在对应的退款单");

    // ========== ERP 客户（1-030-200-000）==========
    ErrorCode CUSTOMER_NOT_EXISTS = new ErrorCode(1_020_200_000, "客户不存在");
    ErrorCode CUSTOMER_NOT_ENABLE = new ErrorCode(1_020_200_001, "客户({})未启用");

    // ========== ERP 销售订单（1-030-201-000） ==========
    ErrorCode SALE_ORDER_NOT_EXISTS = new ErrorCode(1_020_201_000, "销售订单不存在");
    ErrorCode SALE_ORDER_DELETE_FAIL_APPROVE = new ErrorCode(1_020_201_001, "销售订单({})已审核，无法删除");
    ErrorCode SALE_ORDER_PROCESS_FAIL = new ErrorCode(1_020_201_002, "反审核失败，只有已审核的销售订单才能反审核");
    ErrorCode SALE_ORDER_APPROVE_FAIL = new ErrorCode(1_020_201_003, "审核失败，只有未审核的销售订单才能审核");
    ErrorCode SALE_ORDER_NO_EXISTS = new ErrorCode(1_020_201_004, "生成销售单号失败，请重新提交");
    ErrorCode SALE_ORDER_UPDATE_FAIL_APPROVE = new ErrorCode(1_020_201_005, "销售订单({})已审核，无法修改");
    ErrorCode SALE_ORDER_NOT_APPROVE = new ErrorCode(1_020_201_006, "销售订单未审核，无法操作");
    ErrorCode SALE_ORDER_ITEM_OUT_FAIL_PRODUCT_EXCEED = new ErrorCode(1_020_201_007, "销售订单项({})超过最大允许出库数量({})");
    ErrorCode SALE_ORDER_PROCESS_FAIL_EXISTS_OUT = new ErrorCode(1_020_201_008, "反审核失败，已存在对应的销售出库单");
    ErrorCode SALE_ORDER_ITEM_RETURN_FAIL_OUT_EXCEED = new ErrorCode(1_020_201_009, "销售订单项({})超过最大允许退货数量({})");
    ErrorCode SALE_ORDER_PROCESS_FAIL_EXISTS_RETURN = new ErrorCode(1_020_201_010, "反审核失败，已存在对应的销售退货单");

    // ========== ERP 销售出库（1-030-202-000） ==========
    ErrorCode SALE_OUT_NOT_EXISTS = new ErrorCode(1_020_202_000, "销售出库单不存在");
    ErrorCode SALE_OUT_DELETE_FAIL_APPROVE = new ErrorCode(1_020_202_001, "销售出库单({})已审核，无法删除");
    ErrorCode SALE_OUT_PROCESS_FAIL = new ErrorCode(1_020_202_002, "反审核失败，只有已审核的出库单才能反审核");
    ErrorCode SALE_OUT_APPROVE_FAIL = new ErrorCode(1_020_202_003, "审核失败，只有未审核的出库单才能审核");
    ErrorCode SALE_OUT_NO_EXISTS = new ErrorCode(1_020_202_004, "生成出库单失败，请重新提交");
    ErrorCode SALE_OUT_UPDATE_FAIL_APPROVE = new ErrorCode(1_020_202_005, "销售出库单({})已审核，无法修改");
    ErrorCode SALE_OUT_NOT_APPROVE = new ErrorCode(1_020_202_006, "销售出库单未审核，无法操作");
    ErrorCode SALE_OUT_FAIL_RECEIPT_PRICE_EXCEED = new ErrorCode(1_020_202_007, "收款金额({})超过销售出库单总金额({})");
    ErrorCode SALE_OUT_PROCESS_FAIL_EXISTS_RECEIPT = new ErrorCode(1_020_202_008, "反审核失败，已存在对应的收款单");
    ErrorCode SALE_OUT_APPROVE_FAIL_CREDIT_EXCEED = new ErrorCode(1_020_202_009, "审核失败，客户信用额度不足");

    // ========== ERP 销售退货（1-030-203-000） ==========
    ErrorCode SALE_RETURN_NOT_EXISTS = new ErrorCode(1_020_203_000, "销售退货单不存在");
    ErrorCode SALE_RETURN_DELETE_FAIL_APPROVE = new ErrorCode(1_020_203_001, "销售退货单({})已审核，无法删除");
    ErrorCode SALE_RETURN_PROCESS_FAIL = new ErrorCode(1_020_203_002, "反审核失败，只有已审核的退货单才能反审核");
    ErrorCode SALE_RETURN_APPROVE_FAIL = new ErrorCode(1_020_203_003, "审核失败，只有未审核的退货单才能审核");
    ErrorCode SALE_RETURN_NO_EXISTS = new ErrorCode(1_020_203_004, "生成退货单失败，请重新提交");
    ErrorCode SALE_RETURN_UPDATE_FAIL_APPROVE = new ErrorCode(1_020_203_005, "销售退货单({})已审核，无法修改");
    ErrorCode SALE_RETURN_NOT_APPROVE = new ErrorCode(1_020_203_006, "销售退货单未审核，无法操作");
    ErrorCode SALE_RETURN_FAIL_REFUND_PRICE_EXCEED = new ErrorCode(1_020_203_007, "退款金额({})超过销售退货单总金额({})");
    ErrorCode SALE_RETURN_PROCESS_FAIL_EXISTS_REFUND = new ErrorCode(1_020_203_008, "反审核失败，已存在对应的退款单");

    // ========== ERP 仓库 1-030-400-000 ==========
    ErrorCode WAREHOUSE_NOT_EXISTS = new ErrorCode(1_030_400_000, "仓库不存在");
    ErrorCode WAREHOUSE_NOT_ENABLE = new ErrorCode(1_030_400_001, "仓库({})未启用");

    // ========== ERP 其它入库单 1-030-401-000 ==========
    ErrorCode STOCK_IN_NOT_EXISTS = new ErrorCode(1_030_401_000, "其它入库单不存在");
    ErrorCode STOCK_IN_DELETE_FAIL_APPROVE = new ErrorCode(1_030_401_001, "其它入库单({})已审核，无法删除");
    ErrorCode STOCK_IN_PROCESS_FAIL = new ErrorCode(1_030_401_002, "反审核失败，只有已审核的入库单才能反审核");
    ErrorCode STOCK_IN_APPROVE_FAIL = new ErrorCode(1_030_401_003, "审核失败，只有未审核的入库单才能审核");
    ErrorCode STOCK_IN_NO_EXISTS = new ErrorCode(1_030_401_004, "生成入库单失败，请重新提交");
    ErrorCode STOCK_IN_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_401_005, "其它入库单({})已审核，无法修改");

    // ========== ERP 其它出库单 1-030-402-000 ==========
    ErrorCode STOCK_OUT_NOT_EXISTS = new ErrorCode(1_030_402_000, "其它出库单不存在");
    ErrorCode STOCK_OUT_DELETE_FAIL_APPROVE = new ErrorCode(1_030_402_001, "其它出库单({})已审核，无法删除");
    ErrorCode STOCK_OUT_PROCESS_FAIL = new ErrorCode(1_030_402_002, "反审核失败，只有已审核的出库单才能反审核");
    ErrorCode STOCK_OUT_APPROVE_FAIL = new ErrorCode(1_030_402_003, "审核失败，只有未审核的出库单才能审核");
    ErrorCode STOCK_OUT_NO_EXISTS = new ErrorCode(1_030_402_004, "生成出库单失败，请重新提交");
    ErrorCode STOCK_OUT_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_402_005, "其它出库单({})已审核，无法修改");

    // ========== ERP 库存调拨单 1-030-403-000 ==========
    ErrorCode STOCK_MOVE_NOT_EXISTS = new ErrorCode(1_030_402_000, "库存调拨单不存在");
    ErrorCode STOCK_MOVE_DELETE_FAIL_APPROVE = new ErrorCode(1_030_402_001, "库存调拨单({})已审核，无法删除");
    ErrorCode STOCK_MOVE_PROCESS_FAIL = new ErrorCode(1_030_402_002, "反审核失败，只有已审核的调拨单才能反审核");
    ErrorCode STOCK_MOVE_APPROVE_FAIL = new ErrorCode(1_030_402_003, "审核失败，只有未审核的调拨单才能审核");
    ErrorCode STOCK_MOVE_NO_EXISTS = new ErrorCode(1_030_402_004, "生成调拨号失败，请重新提交");
    ErrorCode STOCK_MOVE_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_402_005, "库存调拨单({})已审核，无法修改");

    // ========== ERP 库存盘点单 1-030-403-000 ==========
    ErrorCode STOCK_CHECK_NOT_EXISTS = new ErrorCode(1_030_403_000, "库存盘点单不存在");
    ErrorCode STOCK_CHECK_DELETE_FAIL_APPROVE = new ErrorCode(1_030_403_001, "库存盘点单({})已审核，无法删除");
    ErrorCode STOCK_CHECK_PROCESS_FAIL = new ErrorCode(1_030_403_002, "反审核失败，只有已审核的盘点单才能反审核");
    ErrorCode STOCK_CHECK_APPROVE_FAIL = new ErrorCode(1_030_403_003, "审核失败，只有未审核的盘点单才能审核");
    ErrorCode STOCK_CHECK_NO_EXISTS = new ErrorCode(1_030_403_004, "生成盘点号失败，请重新提交");
    ErrorCode STOCK_CHECK_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_403_005, "库存盘点单({})已审核，无法修改");

    // ========== ERP 产品库存 1-030-404-000 ==========
    ErrorCode STOCK_COUNT_NEGATIVE = new ErrorCode(1_030_404_000, "操作失败，产品({})所在仓库({})的库存：{}，小于变更数量：{}");
    ErrorCode STOCK_COUNT_NEGATIVE2 = new ErrorCode(1_030_404_001, "操作失败，产品({})所在仓库({})的库存不足");

    // ========== ERP 产品 1-030-500-000 ==========
    ErrorCode PRODUCT_NOT_EXISTS = new ErrorCode(1_030_500_000, "产品不存在");
    ErrorCode PRODUCT_NOT_ENABLE = new ErrorCode(1_030_500_001, "产品({})未启用");

    // ========== ERP 产品分类 1-030-501-000 ==========
    ErrorCode PRODUCT_CATEGORY_NOT_EXISTS = new ErrorCode(1_030_501_000, "产品分类不存在");
    ErrorCode PRODUCT_CATEGORY_EXITS_CHILDREN = new ErrorCode(1_030_501_001, "存在存在子产品分类，无法删除");
    ErrorCode PRODUCT_CATEGORY_PARENT_NOT_EXITS = new ErrorCode(1_030_501_002,"父级产品分类不存在");
    ErrorCode PRODUCT_CATEGORY_PARENT_ERROR = new ErrorCode(1_030_501_003, "不能设置自己为父产品分类");
    ErrorCode PRODUCT_CATEGORY_NAME_DUPLICATE = new ErrorCode(1_030_501_004, "已经存在该分类名称的产品分类");
    ErrorCode PRODUCT_CATEGORY_PARENT_IS_CHILD = new ErrorCode(1_030_501_005, "不能设置自己的子分类为父分类");
    ErrorCode PRODUCT_CATEGORY_EXITS_PRODUCT = new ErrorCode(1_030_502_002, "存在产品使用该分类，无法删除");

    // ========== ERP 产品单位 1-030-502-000 ==========
    ErrorCode PRODUCT_UNIT_NOT_EXISTS = new ErrorCode(1_030_502_000, "产品单位不存在");
    ErrorCode PRODUCT_UNIT_NAME_DUPLICATE = new ErrorCode(1_030_502_001, "已存在该名字的产品单位");
    ErrorCode PRODUCT_UNIT_EXITS_PRODUCT = new ErrorCode(1_030_502_002, "存在产品使用该单位，无法删除");

    // ========== ERP 结算账户 1-030-600-000 ==========
    ErrorCode ACCOUNT_NOT_EXISTS = new ErrorCode(1_030_600_000, "结算账户不存在");
    ErrorCode ACCOUNT_NOT_ENABLE = new ErrorCode(1_030_600_001, "结算账户({})未启用");

    // ========== ERP 付款单 1-030-601-000 ==========
    ErrorCode FINANCE_PAYMENT_NOT_EXISTS = new ErrorCode(1_030_601_000, "付款单不存在");
    ErrorCode FINANCE_PAYMENT_DELETE_FAIL_APPROVE = new ErrorCode(1_030_601_001, "付款单({})已审核，无法删除");
    ErrorCode FINANCE_PAYMENT_PROCESS_FAIL = new ErrorCode(1_030_601_002, "反审核失败，只有已审核的付款单才能反审核");
    ErrorCode FINANCE_PAYMENT_APPROVE_FAIL = new ErrorCode(1_030_601_003, "审核失败，只有未审核的付款单才能审核");
    ErrorCode FINANCE_PAYMENT_NO_EXISTS = new ErrorCode(1_030_601_004, "生成付款单号失败，请重新提交");
    ErrorCode FINANCE_PAYMENT_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_601_005, "付款单({})已审核，无法修改");

    // ========== ERP 收款单 1-030-602-000 ==========
    ErrorCode FINANCE_RECEIPT_NOT_EXISTS = new ErrorCode(1_030_602_000, "收款单不存在");
    ErrorCode FINANCE_RECEIPT_DELETE_FAIL_APPROVE = new ErrorCode(1_030_602_001, "收款单({})已审核，无法删除");
    ErrorCode FINANCE_RECEIPT_PROCESS_FAIL = new ErrorCode(1_030_602_002, "反审核失败，只有已审核的收款单才能反审核");
    ErrorCode FINANCE_RECEIPT_APPROVE_FAIL = new ErrorCode(1_030_602_003, "审核失败，只有未审核的收款单才能审核");
    ErrorCode FINANCE_RECEIPT_NO_EXISTS = new ErrorCode(1_030_602_004, "生成收款单号失败，请重新提交");
    ErrorCode FINANCE_RECEIPT_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_602_005, "收款单({})已审核，无法修改");

    // ========== ERP 会计年度 1-030-700-000 ==========
    ErrorCode FISCAL_YEAR_NOT_EXISTS = new ErrorCode(1_030_700_000, "会计年度不存在");
    ErrorCode FISCAL_YEAR_DATE_OVERLAP = new ErrorCode(1_030_700_001, "会计年度日期范围与已有年度重叠");
    ErrorCode FISCAL_YEAR_CLOSED = new ErrorCode(1_030_700_002, "会计年度({})已关闭，无法操作");
    ErrorCode FISCAL_YEAR_HAS_ENTRIES = new ErrorCode(1_030_700_003, "会计年度下存在记账凭证，无法删除");

    // ========== ERP 会计期间 1-030-701-000 ==========
    ErrorCode FISCAL_PERIOD_NOT_EXISTS = new ErrorCode(1_030_701_000, "会计期间不存在");
    ErrorCode FISCAL_PERIOD_CLOSED = new ErrorCode(1_030_701_001, "会计期间({})已关闭，无法过账");
    ErrorCode FISCAL_PERIOD_DATE_OVERLAP = new ErrorCode(1_030_701_002, "会计期间日期范围与已有期间重叠");

    // ========== ERP 会计科目 1-030-702-000 ==========
    ErrorCode CHART_OF_ACCOUNT_NOT_EXISTS = new ErrorCode(1_030_702_000, "会计科目不存在");
    ErrorCode CHART_OF_ACCOUNT_CODE_DUPLICATE = new ErrorCode(1_030_702_001, "科目编码({})已存在");
    ErrorCode CHART_OF_ACCOUNT_HAS_CHILDREN = new ErrorCode(1_030_702_002, "存在子科目，无法删除");
    ErrorCode CHART_OF_ACCOUNT_HAS_ENTRIES = new ErrorCode(1_030_702_003, "科目下存在总账分录，无法删除");
    ErrorCode CHART_OF_ACCOUNT_IS_GROUP = new ErrorCode(1_030_702_004, "科目({})为科目组，不可直接过账");
    ErrorCode CHART_OF_ACCOUNT_PARENT_NOT_EXISTS = new ErrorCode(1_030_702_005, "父级科目不存在");
    ErrorCode CHART_OF_ACCOUNT_PARENT_IS_NOT_GROUP = new ErrorCode(1_030_702_006, "父级科目({})不是科目组");

    // ========== ERP 总账分录 1-030-703-000 ==========
    ErrorCode GL_ENTRY_DEBIT_CREDIT_NOT_EQUAL = new ErrorCode(1_030_703_000, "借方合计({})与贷方合计({})不相等");

    // ========== ERP 记账凭证 1-030-704-000 ==========
    ErrorCode JOURNAL_ENTRY_NOT_EXISTS = new ErrorCode(1_030_704_000, "记账凭证不存在");
    ErrorCode JOURNAL_ENTRY_DELETE_FAIL_APPROVE = new ErrorCode(1_030_704_001, "记账凭证({})已审核，无法删除");
    ErrorCode JOURNAL_ENTRY_PROCESS_FAIL = new ErrorCode(1_030_704_002, "反审核失败，只有已审核的记账凭证才能反审核");
    ErrorCode JOURNAL_ENTRY_APPROVE_FAIL = new ErrorCode(1_030_704_003, "审核失败，只有未审核的记账凭证才能审核");
    ErrorCode JOURNAL_ENTRY_NO_EXISTS = new ErrorCode(1_030_704_004, "生成凭证编号失败，请重新提交");
    ErrorCode JOURNAL_ENTRY_UPDATE_FAIL_APPROVE = new ErrorCode(1_030_704_005, "记账凭证({})已审核，无法修改");
    ErrorCode JOURNAL_ENTRY_ITEMS_EMPTY = new ErrorCode(1_030_704_006, "记账凭证分录明细不能为空");

    // ========== ERP 成本中心 1-030-705-000 ==========
    ErrorCode COST_CENTER_NOT_EXISTS = new ErrorCode(1_030_705_000, "成本中心不存在");
    ErrorCode COST_CENTER_HAS_CHILDREN = new ErrorCode(1_030_705_001, "存在子成本中心，无法删除");
    ErrorCode COST_CENTER_CODE_DUPLICATE = new ErrorCode(1_030_705_002, "成本中心编码({})已存在");

    // ========== ERP 预算 1-030-706-000 ==========
    ErrorCode BUDGET_NOT_EXISTS = new ErrorCode(1_030_706_000, "预算不存在");
    ErrorCode BUDGET_DELETE_FAIL_APPROVE = new ErrorCode(1_030_706_001, "预算({})已审核，无法删除");
    ErrorCode BUDGET_EXCEEDED = new ErrorCode(1_030_706_002, "科目({})在期间({})预算不足，申请金额({})超过剩余预算额({})");

    // ========== ERP 期末结转 1-030-707-000 ==========
    ErrorCode PERIOD_CLOSING_NOT_EXISTS = new ErrorCode(1_030_707_000, "期末结转记录不存在");
    ErrorCode PERIOD_CLOSING_ALREADY_CLOSED = new ErrorCode(1_030_707_001, "期间({})已完成期末结转");

    // ========== ERP 银行渠道 1-030-710-000 ==========
    ErrorCode BANK_CHANNEL_NOT_EXISTS = new ErrorCode(1_030_710_000, "银行渠道不存在");
    ErrorCode BANK_CHANNEL_NOT_ENABLE = new ErrorCode(1_030_710_001, "银行渠道({})未启用");

    // ========== ERP 银行账户 1-030-711-000 ==========
    ErrorCode BANK_ACCOUNT_NOT_EXISTS = new ErrorCode(1_030_711_000, "银行账户不存在");
    ErrorCode BANK_ACCOUNT_NO_DUPLICATE = new ErrorCode(1_030_711_001, "银行账号({})已存在");

    // ========== ERP 转账指令 1-030-712-000 ==========
    ErrorCode BANK_TRANSFER_NOT_EXISTS = new ErrorCode(1_030_712_000, "转账指令不存在");
    ErrorCode BANK_TRANSFER_SUBMIT_FAIL = new ErrorCode(1_030_712_001, "转账指令提交失败: {}");
    ErrorCode BANK_TRANSFER_STATUS_ERROR = new ErrorCode(1_030_712_002, "转账指令状态({})不允许该操作");
    ErrorCode BANK_TRANSFER_NO_EXISTS = new ErrorCode(1_030_712_003, "生成转账指令编号失败，请重新提交");

    // ========== ERP 银行流水 1-030-713-000 ==========
    ErrorCode BANK_STATEMENT_NOT_EXISTS = new ErrorCode(1_030_713_000, "银行流水不存在");
    ErrorCode BANK_STATEMENT_SERIAL_NO_DUPLICATE = new ErrorCode(1_030_713_001, "银行流水号({})已存在");

    // ========== ERP 银企对账 1-030-714-000 ==========
    ErrorCode BANK_RECONCILE_ALREADY_MATCHED = new ErrorCode(1_030_714_000, "该流水已完成对账");
    ErrorCode BANK_RECONCILE_AMOUNT_MISMATCH = new ErrorCode(1_030_714_001, "对账金额不匹配：流水金额({})，单据金额({})");

    // ========== ERP 产品批次 1-030-800-000 ==========
    ErrorCode PRODUCT_BATCH_NOT_EXISTS = new ErrorCode(1_030_800_000, "产品批次不存在");
    ErrorCode PRODUCT_BATCH_NO_DUPLICATE = new ErrorCode(1_030_800_001, "批次号({})已存在");
    ErrorCode PRODUCT_BATCH_DELETE_FAIL_HAS_STOCK = new ErrorCode(1_030_800_002, "批次({})仍有剩余库存，无法删除");
    ErrorCode PRODUCT_BATCH_LOCKED = new ErrorCode(1_030_800_003, "批次({})已锁定，无法出库");
    ErrorCode PRODUCT_BATCH_REMAIN_NOT_ENOUGH = new ErrorCode(1_030_800_004, "批次({})剩余数量({})不足，需要出库数量({})");
    ErrorCode PRODUCT_BATCH_EXPIRED = new ErrorCode(1_030_800_005, "批次({})已过有效期，无法出库");

    // ========== ERP 仓库库位 1-030-810-000 ==========
    ErrorCode WAREHOUSE_LOCATION_NOT_EXISTS = new ErrorCode(1_030_810_000, "仓库库位不存在");
    ErrorCode WAREHOUSE_LOCATION_CODE_DUPLICATE = new ErrorCode(1_030_810_001, "库位编码({})已存在");
    ErrorCode WAREHOUSE_LOCATION_NOT_ENABLE = new ErrorCode(1_030_810_002, "库位({})未启用");
    ErrorCode WAREHOUSE_LOCATION_CAPACITY_EXCEED = new ErrorCode(1_030_810_003, "库位({})容量不足，剩余容量({})，需要容量({})");

    // ========== ERP 产品价目 1-030-820-000 ==========
    ErrorCode PRODUCT_PRICE_NOT_EXISTS = new ErrorCode(1_030_820_000, "产品价目不存在");
    ErrorCode PRODUCT_PRICE_BELOW_FLOOR = new ErrorCode(1_030_820_001, "售价({})低于底价({})，需走特价审批");

    // ========== ERP 检验模板 1-030-830-000 ==========
    ErrorCode QUALITY_TEMPLATE_NOT_EXISTS = new ErrorCode(1_030_830_000, "检验模板不存在");

    // ========== ERP 检验单 1-030-831-000 ==========
    ErrorCode QUALITY_INSPECTION_NOT_EXISTS = new ErrorCode(1_030_831_000, "检验单不存在");
    ErrorCode QUALITY_INSPECTION_NO_EXISTS = new ErrorCode(1_030_831_001, "生成检验单号失败，请重新提交");
    ErrorCode QUALITY_INSPECTION_RESULT_NOT_PASS = new ErrorCode(1_030_831_002, "检验不合格，无法继续操作");

    // ========== ERP 发票 1-030-840-000 ==========
    ErrorCode INVOICE_NOT_EXISTS = new ErrorCode(1_030_840_000, "发票不存在");
    ErrorCode INVOICE_APPLY_NOT_EXISTS = new ErrorCode(1_030_840_001, "开票申请不存在");

    // ========== ERP 汇率 1-030-850-000 ==========
    ErrorCode CURRENCY_EXCHANGE_RATE_NOT_EXISTS = new ErrorCode(1_030_850_000, "汇率记录不存在");

    // ========== ERP 税率模板 1-030-860-000 ==========
    ErrorCode TAX_TEMPLATE_NOT_EXISTS = new ErrorCode(1_030_860_000, "税率模板不存在");

    // ========== ERP 账簿 1-030-870-000 ==========
    ErrorCode FINANCE_BOOK_NOT_EXISTS = new ErrorCode(1_030_870_000, "账簿不存在");

    // ========== ERP 会计维度 1-030-880-000 ==========
    ErrorCode ACCOUNTING_DIMENSION_NOT_EXISTS = new ErrorCode(1_030_880_000, "会计维度不存在");
    ErrorCode ACCOUNTING_DIMENSION_VALUE_NOT_EXISTS = new ErrorCode(1_030_880_001, "维度值不存在");

    // ========== ERP BOM物料清单 1-030-900-000 ==========
    ErrorCode BOM_NOT_EXISTS = new ErrorCode(1_030_900_000, "BOM不存在");
    ErrorCode BOM_NO_EXISTS = new ErrorCode(1_030_900_001, "生成BOM编号失败，请重新提交");
    ErrorCode BOM_DELETE_FAIL_HAS_WORK_ORDER = new ErrorCode(1_030_900_002, "BOM({})已被生产工单引用，无法删除");

    // ========== ERP 生产工单 1-030-901-000 ==========
    ErrorCode WORK_ORDER_NOT_EXISTS = new ErrorCode(1_030_901_000, "生产工单不存在");
    ErrorCode WORK_ORDER_NO_EXISTS = new ErrorCode(1_030_901_001, "生成工单编号失败，请重新提交");
    ErrorCode WORK_ORDER_STATUS_INVALID = new ErrorCode(1_030_901_002, "工单状态不允许此操作");
    ErrorCode WORK_ORDER_NO_BOM = new ErrorCode(1_030_901_003, "产品({})未配置BOM，无法创建生产工单");

    // ========== ERP 领料出库 1-030-902-000 ==========
    ErrorCode MATERIAL_PICKING_NOT_EXISTS = new ErrorCode(1_030_902_000, "领料单不存在");
    ErrorCode MATERIAL_PICKING_NO_EXISTS = new ErrorCode(1_030_902_001, "生成领料单号失败，请重新提交");
    ErrorCode MATERIAL_PICKING_STATUS_INVALID = new ErrorCode(1_030_902_002, "领料单状态不允许此操作");

    // ========== ERP 合同订单补偿 1-030-903-000 ==========
    ErrorCode CONTRACT_ORDER_COMPENSATION_NOT_EXISTS = new ErrorCode(1_030_903_000, "合同订单补偿记录不存在");

    // ========== ERP 签收确认 1-030-904-000 ==========
    ErrorCode DELIVERY_CONFIRMATION_NOT_EXISTS = new ErrorCode(1_030_904_000, "签收确认记录不存在");
    ErrorCode DELIVERY_CONFIRMATION_TOKEN_INVALID = new ErrorCode(1_030_904_001, "签收令牌无效或已过期");
    ErrorCode DELIVERY_CONFIRMATION_ALREADY_CONFIRMED = new ErrorCode(1_030_904_002, "该出库单已签收确认");

}
