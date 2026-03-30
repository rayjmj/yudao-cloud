package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.MapUtils;
import cn.iocoder.yudao.framework.common.util.number.NumberUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntryPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntryRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.journal.ErpJournalEntrySaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpJournalEntryDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpJournalEntryItemDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpChartOfAccountService;
import cn.iocoder.yudao.module.erp.service.finance.ErpJournalEntryService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.*;

@Tag(name = "管理后台 - ERP 记账凭证")
@RestController
@RequestMapping("/erp/journal-entry")
@Validated
public class ErpJournalEntryController {

    @Resource
    private ErpJournalEntryService journalEntryService;
    @Resource
    private ErpChartOfAccountService chartOfAccountService;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建记账凭证")
    @PreAuthorize("@ss.hasPermission('erp:journal-entry:create')")
    public CommonResult<Long> createJournalEntry(@Valid @RequestBody ErpJournalEntrySaveReqVO createReqVO) {
        return success(journalEntryService.createJournalEntry(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新记账凭证")
    @PreAuthorize("@ss.hasPermission('erp:journal-entry:update')")
    public CommonResult<Boolean> updateJournalEntry(@Valid @RequestBody ErpJournalEntrySaveReqVO updateReqVO) {
        journalEntryService.updateJournalEntry(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新记账凭证状态（审核/反审核）")
    @PreAuthorize("@ss.hasPermission('erp:journal-entry:update-status')")
    public CommonResult<Boolean> updateJournalEntryStatus(@RequestParam("id") Long id,
                                                          @RequestParam("status") Integer status) {
        journalEntryService.updateJournalEntryStatus(id, status);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除记账凭证")
    @Parameter(name = "ids", description = "编号数组", required = true)
    @PreAuthorize("@ss.hasPermission('erp:journal-entry:delete')")
    public CommonResult<Boolean> deleteJournalEntry(@RequestParam("ids") List<Long> ids) {
        journalEntryService.deleteJournalEntry(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得记账凭证")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp:journal-entry:query')")
    public CommonResult<ErpJournalEntryRespVO> getJournalEntry(@RequestParam("id") Long id) {
        ErpJournalEntryDO journalEntry = journalEntryService.getJournalEntry(id);
        if (journalEntry == null) {
            return success(null);
        }
        List<ErpJournalEntryItemDO> items = journalEntryService.getJournalEntryItemListByEntryId(id);
        ErpJournalEntryRespVO respVO = BeanUtils.toBean(journalEntry, ErpJournalEntryRespVO.class);
        // 填充科目信息
        Map<Long, ErpChartOfAccountDO> accountMap = chartOfAccountService.getChartOfAccountMap(
                convertSet(items, ErpJournalEntryItemDO::getAccountId));
        List<ErpJournalEntryRespVO.Item> itemVOs = BeanUtils.toBean(items, ErpJournalEntryRespVO.Item.class);
        for (ErpJournalEntryRespVO.Item itemVO : itemVOs) {
            MapUtils.findAndThen(accountMap, itemVO.getAccountId(), account -> {
                itemVO.setAccountCode(account.getAccountCode());
                itemVO.setAccountName(account.getAccountName());
            });
        }
        respVO.setItems(itemVOs);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得记账凭证分页")
    @PreAuthorize("@ss.hasPermission('erp:journal-entry:query')")
    public CommonResult<PageResult<ErpJournalEntryRespVO>> getJournalEntryPage(@Valid ErpJournalEntryPageReqVO pageReqVO) {
        PageResult<ErpJournalEntryDO> pageResult = journalEntryService.getJournalEntryPage(pageReqVO);
        return success(buildJournalEntryVOPageResult(pageResult));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出记账凭证 Excel")
    @PreAuthorize("@ss.hasPermission('erp:journal-entry:export')")
    public void exportJournalEntryExcel(@Valid ErpJournalEntryPageReqVO pageReqVO,
                                        HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpJournalEntryRespVO> list = buildJournalEntryVOPageResult(
                journalEntryService.getJournalEntryPage(pageReqVO)).getList();
        ExcelUtils.write(response, "记账凭证.xls", "数据", ErpJournalEntryRespVO.class, list);
    }

    // ========== 私有方法 ==========

    private PageResult<ErpJournalEntryRespVO> buildJournalEntryVOPageResult(PageResult<ErpJournalEntryDO> pageResult) {
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        // 1.1 查询明细
        List<ErpJournalEntryItemDO> items = journalEntryService.getJournalEntryItemListByEntryIds(
                convertSet(pageResult.getList(), ErpJournalEntryDO::getId));
        Map<Long, List<ErpJournalEntryItemDO>> itemMap = convertMultiMap(items, ErpJournalEntryItemDO::getJournalEntryId);
        // 1.2 查询科目
        Map<Long, ErpChartOfAccountDO> accountMap = chartOfAccountService.getChartOfAccountMap(
                convertSet(items, ErpJournalEntryItemDO::getAccountId));
        // 1.3 查询用户
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(convertListByFlatMap(pageResult.getList(),
                entry -> Stream.of(NumberUtils.parseLong(entry.getCreator()), entry.getFinanceUserId(), entry.getAuditorId())));
        // 2. 拼接
        return BeanUtils.toBean(pageResult, ErpJournalEntryRespVO.class, entryVO -> {
            // 明细
            List<ErpJournalEntryItemDO> entryItems = itemMap.get(entryVO.getId());
            if (entryItems != null) {
                List<ErpJournalEntryRespVO.Item> itemVOs = BeanUtils.toBean(entryItems, ErpJournalEntryRespVO.Item.class);
                for (ErpJournalEntryRespVO.Item itemVO : itemVOs) {
                    MapUtils.findAndThen(accountMap, itemVO.getAccountId(), account -> {
                        itemVO.setAccountCode(account.getAccountCode());
                        itemVO.setAccountName(account.getAccountName());
                    });
                }
                entryVO.setItems(itemVOs);
            }
            // 用户
            MapUtils.findAndThen(userMap, entryVO.getFinanceUserId(), user -> entryVO.setFinanceUserName(user.getNickname()));
            MapUtils.findAndThen(userMap, entryVO.getAuditorId(), user -> entryVO.setAuditorName(user.getNickname()));
        });
    }

}
