package com.yueshu.busi.inventory.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.busi.customer.domain.entity.CustomerDO;
import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.customer.mapper.CustomerMapper;
import com.yueshu.busi.inventory.domain.dto.PricingSpecialPriceExcelRowDTO;
import com.yueshu.busi.inventory.domain.dto.PricingRuleItemSaveDTO;
import com.yueshu.busi.inventory.domain.dto.PricingQuoteDTO;
import com.yueshu.busi.inventory.domain.entity.PriceRuleDO;
import com.yueshu.busi.inventory.domain.entity.PriceRuleItemDO;
import com.yueshu.busi.inventory.domain.entity.Sku;
import com.yueshu.busi.inventory.domain.vo.PricingQuoteVO;
import com.yueshu.busi.inventory.enumclass.PriceCalcType;
import com.yueshu.busi.inventory.enumclass.PriceRuleType;
import com.yueshu.busi.inventory.mapper.PriceRuleItemMapper;
import com.yueshu.busi.inventory.mapper.PriceRuleMapper;
import com.yueshu.busi.inventory.mapper.SkuMapper;
import com.yueshu.busi.inventory.service.PricingEngineService;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;

import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.util.CellRangeAddressList;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/inventory/pricing")
public class PricingController {
    @Autowired
    private PricingEngineService pricingEngineService;
    @Autowired
    private PriceRuleMapper priceRuleMapper;
    @Autowired
    private PriceRuleItemMapper priceRuleItemMapper;
    @Autowired
    private CustomerMapper customerMapper;
    @Autowired
    private SkuMapper skuMapper;

    @SaCheckPermission("pricing:view")
    @PostMapping("/quote")
    @Operation(summary = "价格试算")
    public Result<PricingQuoteVO> quote(@Valid @RequestBody PricingQuoteDTO dto) {
        return Result.success(pricingEngineService.quote(dto));
    }

    @SaCheckPermission("pricing:add")
    @PostMapping("/save-special-item")
    @Operation(summary = "保存客户专属价（强校验）")
    public Result<Long> saveSpecialItem(@Valid @RequestBody PricingRuleItemSaveDTO dto) {
        if (dto.getCustomerId() == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "客户不能为空");
        }
        if (dto.getSettlementType() == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "结算方式不能为空");
        }
        CustomerDO customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "客户不存在");
        }
        Sku sku = skuMapper.selectById(dto.getSkuId());
        if (sku == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "SKU不存在");
        }
        Long ruleId = ensureRule(PriceRuleType.CUSTOMER_SPECIAL, "系统默认-客户专属价", 10);
        checkDuplicate(ruleId, dto.getId(), dto.getSkuId(), dto.getCustomerId(), null, dto.getSettlementType());

        PriceRuleItemDO row = PriceRuleItemDO.builder()
                .ruleId(ruleId)
                .skuId(dto.getSkuId())
                .customerId(dto.getCustomerId())
                .settlementType(dto.getSettlementType())
                .calcType(PriceCalcType.FIXED)
                .priceValue(dto.getPriceValue())
                .enabled(true)
                .build();
        if (dto.getId() == null) {
            priceRuleItemMapper.insert(row);
            return Result.success(row.getId());
        }
        row.setId(dto.getId());
        priceRuleItemMapper.updateById(row);
        return Result.success(row.getId());
    }

    @SaCheckPermission("pricing:add")
    @PostMapping("/save-level-item")
    @Operation(summary = "保存客户等级价（强校验）")
    public Result<Long> saveLevelItem(@Valid @RequestBody PricingRuleItemSaveDTO dto) {
        if (dto.getCustomerLevel() == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "客户等级不能为空");
        }
        Sku sku = skuMapper.selectById(dto.getSkuId());
        if (sku == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "SKU不存在");
        }
        Long ruleId = ensureRule(PriceRuleType.CUSTOMER_LEVEL, "系统默认-客户等级价", 20);
        checkDuplicate(ruleId, dto.getId(), dto.getSkuId(), null, dto.getCustomerLevel(), null);

        PriceRuleItemDO row = PriceRuleItemDO.builder()
                .ruleId(ruleId)
                .skuId(dto.getSkuId())
                .customerLevel(dto.getCustomerLevel())
                .calcType(PriceCalcType.FIXED)
                .priceValue(dto.getPriceValue())
                .enabled(true)
                .build();
        if (dto.getId() == null) {
            priceRuleItemMapper.insert(row);
            return Result.success(row.getId());
        }
        row.setId(dto.getId());
        priceRuleItemMapper.updateById(row);
        return Result.success(row.getId());
    }

    @SaCheckPermission("pricing:add")
    @PostMapping("/preview-special-prices")
    @Operation(summary = "预校验客户专属价导入（不落库）")
    public Result<Map<String, Object>> previewSpecialPrices(@RequestParam("file") MultipartFile file) throws IOException {
        List<PricingSpecialPriceExcelRowDTO> rows = readImportRows(file);
        Long ruleId = ensureRule(PriceRuleType.CUSTOMER_SPECIAL, "系统默认-客户专属价", 10);
        List<Map<String, Object>> errors = validateImportRows(rows, ruleId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalRows", rows.size());
        data.put("errorCount", errors.size());
        data.put("pass", errors.isEmpty());
        data.put("errors", errors);
        return Result.success(data);
    }

    @SaCheckPermission("pricing:add")
    @PostMapping("/import-special-prices")
    @Operation(summary = "导入客户专属价（强校验）")
    public Result<Integer> importSpecialPrices(@RequestParam("file") MultipartFile file) throws IOException {
        List<PricingSpecialPriceExcelRowDTO> rows = readImportRows(file);
        Long ruleId = ensureRule(PriceRuleType.CUSTOMER_SPECIAL, "系统默认-客户专属价", 10);
        List<Map<String, Object>> errors = validateImportRows(rows, ruleId);
        if (!errors.isEmpty()) {
            Map<String, Object> first = errors.get(0);
            throw new BusinessException(
                    ResultCode.VALIDATE_FAILED,
                    "导入校验失败：第" + first.get("rowNo") + "行[" + first.get("field") + "] " + first.get("message")
            );
        }
        int count = 0;
        for (PricingSpecialPriceExcelRowDTO row : rows) {
            String customerName = row.getCustomerName() == null ? "" : row.getCustomerName().trim();
            String skuCode = row.getSkuCode() == null ? "" : row.getSkuCode().trim();
            String settlementRaw = row.getSettlementType() == null ? "" : row.getSettlementType().trim();
            SettlementType settlementType = SettlementType.valueOf(settlementRaw);
            CustomerDO customer = customerMapper.selectOne(new LambdaQueryWrapper<CustomerDO>().eq(CustomerDO::getShopName, customerName));
            Sku sku = skuMapper.selectOne(new LambdaQueryWrapper<Sku>().eq(Sku::getSkuCode, skuCode));
            PriceRuleItemDO item = PriceRuleItemDO.builder()
                    .ruleId(ruleId)
                    .skuId(sku.getId())
                    .customerId(customer.getId())
                    .settlementType(settlementType)
                    .calcType(PriceCalcType.FIXED)
                    .priceValue(row.getPriceValue())
                    .enabled(true)
                    .build();
            priceRuleItemMapper.insert(item);
            count++;
        }
        return Result.success(count);
    }

    @SaCheckPermission("pricing:view")
    @GetMapping("/special-price-template")
    @Operation(summary = "下载客户专属价导入模板")
    public void downloadSpecialPriceTemplate(HttpServletResponse response) throws IOException {
        String fileName = URLEncoder.encode("客户专属价导入模板.xlsx", StandardCharsets.UTF_8);
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName);
        List<PricingSpecialPriceExcelRowDTO> demo = new ArrayList<>();
        PricingSpecialPriceExcelRowDTO sample = new PricingSpecialPriceExcelRowDTO();
        sample.setCustomerName("示例客户");
        sample.setSettlementType("CASH");
        sample.setSkuCode("SKU001");
        sample.setPriceValue(null);
        demo.add(sample);
        var writer = EasyExcel.write(response.getOutputStream(), PricingSpecialPriceExcelRowDTO.class)
                .registerWriteHandler(settlementTypeValidationHandler())
                .build();
        try {
            writer.write(demo, EasyExcel.writerSheet("导入模板").build());
            List<Map<String, String>> dictRows = new ArrayList<>();
            dictRows.add(map("字段", "客户名称", "说明", "必须与系统客户名称完全一致", "示例", "示例客户"));
            dictRows.add(map("字段", "结算方式", "说明", "仅允许 CASH/MONTHLY_30/MONTHLY_60", "示例", "CASH"));
            dictRows.add(map("字段", "SKU编码", "说明", "必须与系统SKU编码完全一致", "示例", "SKU001"));
            dictRows.add(map("字段", "价格", "说明", "大于0，支持2位小数", "示例", "52.00"));
            writer.write(dictRows, EasyExcel.writerSheet("字典说明").build());
        } finally {
            writer.finish();
        }
    }

    private SheetWriteHandler settlementTypeValidationHandler() {
        return new SheetWriteHandler() {
            @Override
            public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
                DataValidationHelper helper = writeSheetHolder.getSheet().getDataValidationHelper();
                DataValidationConstraint constraint = helper.createExplicitListConstraint(
                        new String[]{"CASH", "MONTHLY_30", "MONTHLY_60"}
                );
                CellRangeAddressList range = new CellRangeAddressList(1, 10000, 1, 1);
                DataValidation validation = helper.createValidation(constraint, range);
                validation.setSuppressDropDownArrow(false);
                validation.setShowErrorBox(true);
                validation.createErrorBox("输入无效", "结算方式只允许：CASH、MONTHLY_30、MONTHLY_60");
                writeSheetHolder.getSheet().addValidationData(validation);
            }
        };
    }

    private Long ensureRule(PriceRuleType type, String defaultName, int priority) {
        PriceRuleDO hit = priceRuleMapper.selectOne(new LambdaQueryWrapper<PriceRuleDO>()
                .eq(PriceRuleDO::getRuleType, type)
                .orderByAsc(PriceRuleDO::getPriority)
                .last("limit 1"));
        if (hit != null) return hit.getId();
        PriceRuleDO row = PriceRuleDO.builder()
                .ruleName(defaultName)
                .ruleType(type)
                .priority(priority)
                .enabled(true)
                .build();
        priceRuleMapper.insert(row);
        return row.getId();
    }

    private void checkDuplicate(Long ruleId, Long selfId, Long skuId, Long customerId,
                                com.yueshu.busi.customer.enumclass.CustomerLevel customerLevel,
                                SettlementType settlementType) {
        LambdaQueryWrapper<PriceRuleItemDO> q = new LambdaQueryWrapper<PriceRuleItemDO>()
                .eq(PriceRuleItemDO::getRuleId, ruleId)
                .eq(PriceRuleItemDO::getSkuId, skuId);
        if (customerId == null) {
            q.isNull(PriceRuleItemDO::getCustomerId);
        } else {
            q.eq(PriceRuleItemDO::getCustomerId, customerId);
        }
        if (customerLevel == null) {
            q.isNull(PriceRuleItemDO::getCustomerLevel);
        } else {
            q.eq(PriceRuleItemDO::getCustomerLevel, customerLevel);
        }
        if (settlementType == null) {
            q.isNull(PriceRuleItemDO::getSettlementType);
        } else {
            q.eq(PriceRuleItemDO::getSettlementType, settlementType);
        }
        if (selfId != null) {
            q.ne(PriceRuleItemDO::getId, selfId);
        }
        Long count = priceRuleItemMapper.selectCount(q);
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "存在重复价格规则，请勿重复新增");
        }
    }

    private List<PricingSpecialPriceExcelRowDTO> readImportRows(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "请上传Excel文件");
        }
        List<PricingSpecialPriceExcelRowDTO> rows = EasyExcel.read(file.getInputStream())
                .head(PricingSpecialPriceExcelRowDTO.class)
                .sheet("导入模板")
                .doReadSync();
        if (rows == null || rows.isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "导入文件为空");
        }
        return rows;
    }

    private List<Map<String, Object>> validateImportRows(List<PricingSpecialPriceExcelRowDTO> rows, Long ruleId) {
        List<Map<String, Object>> errors = new ArrayList<>();
        Set<String> fileDup = new HashSet<>();
        int rowNo = 0;
        for (PricingSpecialPriceExcelRowDTO row : rows) {
            rowNo++;
            String customerName = row.getCustomerName() == null ? "" : row.getCustomerName().trim();
            String skuCode = row.getSkuCode() == null ? "" : row.getSkuCode().trim();
            String settlementRaw = row.getSettlementType() == null ? "" : row.getSettlementType().trim();
            if (customerName.isEmpty() || skuCode.isEmpty() || settlementRaw.isEmpty() || row.getPriceValue() == null) {
                errors.add(err(rowNo, "必填项", "数据不完整（客户名称/结算方式/SKU编码/价格 必填）"));
                continue;
            }
            if (row.getPriceValue().signum() <= 0) {
                errors.add(err(rowNo, "价格", "价格必须大于0"));
                continue;
            }
            SettlementType settlementType;
            try {
                settlementType = SettlementType.valueOf(settlementRaw);
            } catch (Exception e) {
                errors.add(err(rowNo, "结算方式", "无效，必须是 CASH/MONTHLY_30/MONTHLY_60"));
                continue;
            }
            String fileKey = customerName + "|" + skuCode + "|" + settlementType.name();
            if (!fileDup.add(fileKey)) {
                errors.add(err(rowNo, "重复", "与文件内其他行重复: " + fileKey));
                continue;
            }
            CustomerDO customer = customerMapper.selectOne(new LambdaQueryWrapper<CustomerDO>().eq(CustomerDO::getShopName, customerName));
            if (customer == null) {
                errors.add(err(rowNo, "客户名称", "客户不存在: " + customerName));
                continue;
            }
            Sku sku = skuMapper.selectOne(new LambdaQueryWrapper<Sku>().eq(Sku::getSkuCode, skuCode));
            if (sku == null) {
                errors.add(err(rowNo, "SKU编码", "SKU不存在: " + skuCode));
                continue;
            }
            LambdaQueryWrapper<PriceRuleItemDO> q = new LambdaQueryWrapper<PriceRuleItemDO>()
                    .eq(PriceRuleItemDO::getRuleId, ruleId)
                    .eq(PriceRuleItemDO::getSkuId, sku.getId())
                    .eq(PriceRuleItemDO::getCustomerId, customer.getId())
                    .eq(PriceRuleItemDO::getSettlementType, settlementType);
            Long c = priceRuleItemMapper.selectCount(q);
            if (c != null && c > 0) {
                errors.add(err(rowNo, "重复", "数据库已存在相同规则"));
            }
        }
        return errors;
    }

    private Map<String, Object> err(int rowNo, String field, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("rowNo", rowNo);
        m.put("field", field);
        m.put("message", message);
        return m;
    }

    private Map<String, String> map(String k1, String v1, String k2, String v2, String k3, String v3) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(k1, v1);
        m.put(k2, v2);
        m.put(k3, v3);
        return m;
    }
}

