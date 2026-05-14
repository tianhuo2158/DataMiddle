package com.platform.module.finance.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 销售实际数据读取服务
 * 从Excel文件中读取真实的模拟销售数据
 */
@Slf4j
@Service
public class SalesActualDataService {

    // 机构名称 -> 渠道代码映射（完整覆盖销售流水中的所有机构）
    private static final Map<String, String> CHANNEL_MAP = new LinkedHashMap<>();
    static {
        // 克西路店
        CHANNEL_MAP.put("小巴依-KXL1", "KXL");
        CHANNEL_MAP.put("KF(kxl)", "KXL");
        CHANNEL_MAP.put("KF（玛园)", "KXL");
        // 北京路店
        CHANNEL_MAP.put("小巴依-BJL", "BJL");
        // 青年路店
        CHANNEL_MAP.put("小巴依-QNL", "QNL");
        // 河北路店
        CHANNEL_MAP.put("小巴依-HBL", "HBL");
        // 南湖店
        CHANNEL_MAP.put("小巴依-NHL", "NHL");
        // 私域+微商城
        CHANNEL_MAP.put("哪哒达尔-DS", "DS");
        CHANNEL_MAP.put("DS(MNY)", "DS");
        CHANNEL_MAP.put("玛挪亚-KF", "DS");
        CHANNEL_MAP.put("上海供应链", "DS");
        CHANNEL_MAP.put("新疆供应链", "DS");
        // 天猫京东
        CHANNEL_MAP.put("天猫京东", "TM");
    }

    // 销售分类 -> 品类代码映射
    private static final Map<String, String> GROUP_MAP = new LinkedHashMap<>();
    static {
        // 礼盒类 - 关键映射！销售流水中的"礼盒"分类
        GROUP_MAP.put("羊肉类礼盒", "礼盒");
        GROUP_MAP.put("牛肉类礼盒", "礼盒");
        GROUP_MAP.put("鸡肉类礼盒", "礼盒");
        // 生鲜类
        GROUP_MAP.put("冷鲜羊肉", "生鲜");
        GROUP_MAP.put("冷鲜牛肉", "生鲜");
        GROUP_MAP.put("羊杂", "生鲜");
        GROUP_MAP.put("牛杂", "生鲜");
        // 熟食及其他
        GROUP_MAP.put("熟食拼盘", "熟食+其他");
        GROUP_MAP.put("烧烤半成品", "熟食+其他");
        GROUP_MAP.put("调味品套装", "熟食+其他");
        GROUP_MAP.put("酱卤制品", "熟食+其他");
        GROUP_MAP.put("果蔬类", "熟食+其他"); // 果蔬也归入熟食+其他
    }

    // 渠道代码 -> 渠道名称
    private static final Map<String, String> CHANNEL_NAMES = new LinkedHashMap<>();
    static {
        CHANNEL_NAMES.put("KXL", "克西路店");
        CHANNEL_NAMES.put("BJL", "北京路店");
        CHANNEL_NAMES.put("QNL", "青年路店");
        CHANNEL_NAMES.put("HBL", "河北路店");
        CHANNEL_NAMES.put("NHL", "南湖店");
        CHANNEL_NAMES.put("DS", "私域+抖音");
        CHANNEL_NAMES.put("TM", "天猫京东");
    }

    // 销售流水数据结构
    // Key: 日期 (yyyy-MM-dd)
    // Value: 销售记录列表
    private final Map<LocalDate, List<SalesRecord>> dailySales = new LinkedHashMap<>();

    // 按日期+渠道汇总
    private final Map<LocalDate, Map<String, BigDecimal>> dailyByChannel = new LinkedHashMap<>();

    // 按日期+品类汇总
    private final Map<LocalDate, Map<String, BigDecimal>> dailyByGroup = new LinkedHashMap<>();

    // 按日期+渠道+品类汇总
    private final Map<LocalDate, Map<String, Map<String, BigDecimal>>> dailyByChannelGroup = new LinkedHashMap<>();

    // 月度汇总 (yyyy-MM -> amount)
    private final Map<String, BigDecimal> monthlyTotal = new LinkedHashMap<>();

    // 月度按渠道汇总
    private final Map<String, Map<String, BigDecimal>> monthlyByChannel = new LinkedHashMap<>();

    // 月度按品类汇总
    private final Map<String, Map<String, BigDecimal>> monthlyByGroup = new LinkedHashMap<>();

    // SKU销售汇总
    private final Map<String, Map<String, BigDecimal>> skuAmounts = new LinkedHashMap<>();

    @Value("${sales.data.path:D:\\gongyinglian\\2026预算编制\\C_2026年模拟销售流水.xlsx}")
    private String excelFilePath;

    // 真实数据文件路径（2026年3月销售流水）
    @Value("${sales.data.real:D:\\gongyinglian\\2026预算编制\\4、2026年3月1日至3月26日销售流水.xlsx}")
    private String realDataFilePath;

    /**
     * 销售记录
     */
    public static class SalesRecord {
        public LocalDate saleDate;
        public String channelCode;
        public String channelName;
        public String skuCode;
        public String skuName;
        public String group;
        public BigDecimal amount;
        public BigDecimal qty;
        public BigDecimal cost;

        public SalesRecord() {}
    }

    @PostConstruct
    public void init() {
        loadSalesData();
    }

    /**
     * 加载销售数据（同时加载真实数据和模拟数据）
     */
    public void loadSalesData() {
        int totalRecords = 0;

        // 1. 先加载真实数据文件（2026年3月销售流水）
        totalRecords += loadExcelFile(realDataFilePath, false);

        // 2. 再加载模拟数据文件（2026年3月-2027年2月）
        totalRecords += loadExcelFile(excelFilePath, true);

        log.info("Sales data loaded: {} days, {} monthly records, {} total rows",
                dailySales.size(), monthlyTotal.size(), totalRecords);
    }

    /**
     * 加载Excel文件
     * @param filePath 文件路径
     * @param isSimulated 是否是模拟数据（模拟数据有多个月份sheet）
     * @return 加载的记录数
     */
    private int loadExcelFile(String filePath, boolean isSimulated) {
        if (filePath == null || filePath.isEmpty()) {
            return 0;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            log.warn("Sales data file not found: {}", filePath);
            return 0;
        }

        log.info("Loading {} data from: {}", isSimulated ? "simulated" : "real", filePath);
        int recordCount = 0;

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            if (isSimulated) {
                // 模拟数据格式：多个sheet按月份组织
                for (int i = 1; i < workbook.getNumberOfSheets(); i++) {
                    Sheet sheet = workbook.getSheetAt(i);
                    String sheetName = sheet.getSheetName();
                    if (sheetName.contains("汇总")) continue;
                    recordCount += readMonthSheet(sheet, sheetName);
                }
            } else {
                // 真实数据格式：单个sheet名为"销售流水"
                Sheet sheet = workbook.getSheetAt(0);
                String sheetName = sheet.getSheetName();
                // 解析真实数据的月份
                recordCount += readRealDataSheet(sheet);
            }

            log.info("Loaded {} rows from {}", recordCount, filePath);

        } catch (Exception e) {
            log.error("Failed to load file {}: {}", filePath, e.getMessage());
        }

        return recordCount;
    }

    private int readMonthSheet(Sheet sheet, String sheetName) {
        int recordCount = 0;
        try {
            // 解析月份
            String month = sheetName; // e.g., "2026-03"
            DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM");

            // 读取表头
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> colIndex = new HashMap<>();
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                if (cell != null) {
                    colIndex.put(cell.getStringCellValue().trim(), i);
                }
            }

            // 读取数据行
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null) continue;

                try {
                    SalesRecord record = new SalesRecord();

                    // 当班日期
                    Cell dateCell = row.getCell(colIndex.getOrDefault("当班日期", -1));
                    if (dateCell == null) continue;
                    record.saleDate = parseDate(dateCell);
                    if (record.saleDate == null) continue;

                    // 机构名称 -> 渠道代码
                    Cell orgCell = row.getCell(colIndex.getOrDefault("机构名称", -1));
                    String orgName = getCellValue(orgCell);
                    record.channelCode = CHANNEL_MAP.getOrDefault(orgName, "UNKNOWN");
                    record.channelName = CHANNEL_NAMES.getOrDefault(record.channelCode, orgName);

                    // 销售分类 -> 品类
                    Cell typeCell = row.getCell(colIndex.getOrDefault("销售分类", -1));
                    String saleType = getCellValue(typeCell);
                    record.group = GROUP_MAP.getOrDefault(saleType, "其他");

                    // 商品编码
                    Cell skuCell = row.getCell(colIndex.getOrDefault("商品编码", -1));
                    record.skuCode = getCellValue(skuCell);

                    // 商品名称
                    Cell nameCell = row.getCell(colIndex.getOrDefault("商品名称", -1));
                    record.skuName = getCellValue(nameCell);

                    // 金额
                    Cell amtCell = row.getCell(colIndex.getOrDefault("金额", -1));
                    record.amount = parseAmount(amtCell);

                    // 数量
                    Cell qtyCell = row.getCell(colIndex.getOrDefault("数量", -1));
                    record.qty = parseAmount(qtyCell);

                    // 成本
                    Cell costCell = row.getCell(colIndex.getOrDefault("成本金额", -1));
                    record.cost = parseAmount(costCell);

                    // 跳过金额为0或无效的记录
                    if (record.amount == null || record.amount.compareTo(BigDecimal.ZERO) == 0) continue;

                    // 保存到每日列表
                    dailySales.computeIfAbsent(record.saleDate, k -> new ArrayList<>()).add(record);

                    // 更新每日汇总
                    dailyByChannel.computeIfAbsent(record.saleDate, k -> new LinkedHashMap<>())
                            .merge(record.channelCode, record.amount, BigDecimal::add);
                    dailyByGroup.computeIfAbsent(record.saleDate, k -> new LinkedHashMap<>())
                            .merge(record.group, record.amount, BigDecimal::add);
                    dailyByChannelGroup.computeIfAbsent(record.saleDate, k -> new LinkedHashMap<>())
                            .computeIfAbsent(record.channelCode, k -> new LinkedHashMap<>())
                            .merge(record.group, record.amount, BigDecimal::add);

                    // 更新月度汇总
                    String monthKey = record.saleDate.format(monthFormatter);
                    monthlyTotal.merge(monthKey, record.amount, BigDecimal::add);
                    monthlyByChannel.computeIfAbsent(monthKey, k -> new LinkedHashMap<>())
                            .merge(record.channelCode, record.amount, BigDecimal::add);
                    monthlyByGroup.computeIfAbsent(monthKey, k -> new LinkedHashMap<>())
                            .merge(record.group, record.amount, BigDecimal::add);

                    // 更新SKU汇总
                    if (record.skuCode != null && !record.skuCode.isEmpty()) {
                        skuAmounts.computeIfAbsent(record.skuCode, k -> new LinkedHashMap<>())
                                .merge(record.channelCode, record.amount, BigDecimal::add);
                    }

                    recordCount++;

                } catch (Exception e) {
                    // 跳过解析错误的行
                    log.trace("Error parsing row {} in sheet {}: {}", rowNum, sheetName, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Error reading sheet {}: {}", sheetName, e.getMessage());
        }
        return recordCount;
    }

    /**
     * 读取真实数据格式（2026年3月销售流水）
     * 真实数据只有一个sheet，表头和模拟数据略有不同
     */
    private int readRealDataSheet(Sheet sheet) {
        int recordCount = 0;
        try {
            DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM");

            // 读取表头
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> colIndex = new HashMap<>();
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                if (cell != null) {
                    String colName = cell.getStringCellValue().trim();
                    // 处理列名中的空格
                    colName = colName.replace(" ", "");
                    colIndex.put(colName, i);
                }
            }

            // 读取数据行
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null) continue;

                try {
                    SalesRecord record = new SalesRecord();

                    // 当班日期
                    Cell dateCell = row.getCell(colIndex.getOrDefault("当班日期", -1));
                    if (dateCell == null) continue;
                    record.saleDate = parseDate(dateCell);
                    if (record.saleDate == null) continue;

                    // 机构名称 -> 渠道代码
                    Cell orgCell = row.getCell(colIndex.getOrDefault("机构名称", -1));
                    String orgName = getCellValue(orgCell);
                    record.channelCode = CHANNEL_MAP.getOrDefault(orgName, "UNKNOWN");
                    record.channelName = CHANNEL_NAMES.getOrDefault(record.channelCode, orgName);

                    // 销售分类 -> 品类
                    Cell typeCell = row.getCell(colIndex.getOrDefault("销售分类", -1));
                    String saleType = getCellValue(typeCell);
                    record.group = GROUP_MAP.getOrDefault(saleType, "其他");

                    // 商品编码
                    Cell skuCell = row.getCell(colIndex.getOrDefault("商品编码", -1));
                    record.skuCode = getCellValue(skuCell);

                    // 商品名称
                    Cell nameCell = row.getCell(colIndex.getOrDefault("商品名称", -1));
                    record.skuName = getCellValue(nameCell);

                    // 金额
                    Cell amtCell = row.getCell(colIndex.getOrDefault("金额", -1));
                    record.amount = parseAmount(amtCell);

                    // 数量
                    Cell qtyCell = row.getCell(colIndex.getOrDefault("数量", -1));
                    record.qty = parseAmount(qtyCell);

                    // 跳过金额为0或无效的记录
                    if (record.amount == null || record.amount.compareTo(BigDecimal.ZERO) == 0) continue;

                    // 保存到每日列表
                    dailySales.computeIfAbsent(record.saleDate, k -> new ArrayList<>()).add(record);

                    // 更新每日汇总
                    dailyByChannel.computeIfAbsent(record.saleDate, k -> new LinkedHashMap<>())
                            .merge(record.channelCode, record.amount, BigDecimal::add);
                    dailyByGroup.computeIfAbsent(record.saleDate, k -> new LinkedHashMap<>())
                            .merge(record.group, record.amount, BigDecimal::add);
                    dailyByChannelGroup.computeIfAbsent(record.saleDate, k -> new LinkedHashMap<>())
                            .computeIfAbsent(record.channelCode, k -> new LinkedHashMap<>())
                            .merge(record.group, record.amount, BigDecimal::add);

                    // 更新月度汇总
                    String monthKey = record.saleDate.format(monthFormatter);
                    monthlyTotal.merge(monthKey, record.amount, BigDecimal::add);
                    monthlyByChannel.computeIfAbsent(monthKey, k -> new LinkedHashMap<>())
                            .merge(record.channelCode, record.amount, BigDecimal::add);
                    monthlyByGroup.computeIfAbsent(monthKey, k -> new LinkedHashMap<>())
                            .merge(record.group, record.amount, BigDecimal::add);

                    // 更新SKU汇总
                    if (record.skuCode != null && !record.skuCode.isEmpty()) {
                        skuAmounts.computeIfAbsent(record.skuCode, k -> new LinkedHashMap<>())
                                .merge(record.channelCode, record.amount, BigDecimal::add);
                    }

                    recordCount++;

                } catch (Exception e) {
                    log.trace("Error parsing row {} in real data: {}", rowNum, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Error reading real data sheet: {}", e.getMessage());
        }
        return recordCount;
    }

    private LocalDate parseDate(Cell cell) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                return cell.getLocalDateTimeCellValue().toLocalDate();
            } else if (cell.getCellType() == CellType.STRING) {
                String val = cell.getStringCellValue().trim();
                if (val.length() >= 10) {
                    return LocalDate.parse(val.substring(0, 10));
                }
            }
        } catch (Exception e) {
            log.trace("Error parsing date: {}", e.getMessage());
        }
        return null;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        try {
            if (cell.getCellType() == CellType.STRING) {
                return cell.getStringCellValue().trim();
            } else if (cell.getCellType() == CellType.NUMERIC) {
                return String.valueOf((long) cell.getNumericCellValue());
            }
        } catch (Exception e) {
            log.trace("Error getting cell value: {}", e.getMessage());
        }
        return "";
    }

    private BigDecimal parseAmount(Cell cell) {
        if (cell == null) return BigDecimal.ZERO;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);
            } else if (cell.getCellType() == CellType.STRING) {
                String val = cell.getStringCellValue().trim().replace(",", "");
                return new BigDecimal(val).setScale(2, RoundingMode.HALF_UP);
            }
        } catch (Exception e) {
            log.trace("Error parsing amount: {}", e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    /**
     * 获取日期范围内的日销售数据
     */
    public List<Map<String, Object>> getDailySales(LocalDate startDate, LocalDate endDate,
            String channelCode, String budgetGroup) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate d = startDate;
        while (!d.isAfter(endDate)) {
            BigDecimal amount = BigDecimal.ZERO;
            if (dailySales.containsKey(d)) {
                for (SalesRecord r : dailySales.get(d)) {
                    boolean channelMatch = channelCode == null || channelCode.isEmpty()
                            || "ALL".equals(channelCode) || channelCode.equals(r.channelCode);
                    boolean groupMatch = budgetGroup == null || budgetGroup.isEmpty()
                            || "ALL".equals(budgetGroup) || budgetGroup.equals(r.group);
                    if (channelMatch && groupMatch) {
                        amount = amount.add(r.amount);
                    }
                }
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("saleDate", d.toString());
            row.put("actualAmount", amount);
            result.add(row);
            d = d.plusDays(1);
        }
        return result;
    }

    /**
     * 获取指定日期的实际销售总额
     */
    public BigDecimal getDayActual(LocalDate date, String channelCode, String budgetGroup) {
        if (!dailySales.containsKey(date)) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (SalesRecord r : dailySales.get(date)) {
            boolean channelMatch = channelCode == null || channelCode.isEmpty()
                    || "ALL".equals(channelCode) || channelCode.equals(r.channelCode);
            boolean groupMatch = budgetGroup == null || budgetGroup.isEmpty()
                    || "ALL".equals(budgetGroup) || budgetGroup.equals(r.group);
            if (channelMatch && groupMatch) {
                total = total.add(r.amount);
            }
        }
        return total;
    }

    /**
     * 获取日期范围内的实际销售总额
     */
    public BigDecimal getPeriodActual(LocalDate startDate, LocalDate endDate,
            String channelCode, String budgetGroup) {
        BigDecimal total = BigDecimal.ZERO;
        LocalDate d = startDate;
        while (!d.isAfter(endDate)) {
            total = total.add(getDayActual(d, channelCode, budgetGroup));
            d = d.plusDays(1);
        }
        return total;
    }

    /**
     * 获取月度实际销售
     */
    public BigDecimal getMonthActual(String yearMonth, String channelCode, String budgetGroup) {
        String key = yearMonth; // e.g., "2026-03"
        if (channelCode == null || channelCode.isEmpty() || "ALL".equals(channelCode)) {
            if (budgetGroup == null || budgetGroup.isEmpty() || "ALL".equals(budgetGroup)) {
                return monthlyTotal.getOrDefault(key, BigDecimal.ZERO);
            } else {
                return monthlyByGroup.getOrDefault(key, Collections.emptyMap())
                        .getOrDefault(budgetGroup, BigDecimal.ZERO);
            }
        } else {
            if (budgetGroup == null || budgetGroup.isEmpty() || "ALL".equals(budgetGroup)) {
                return monthlyByChannel.getOrDefault(key, Collections.emptyMap())
                        .getOrDefault(channelCode, BigDecimal.ZERO);
            } else {
                // 需要遍历dailyByChannelGroup
                LocalDate start = LocalDate.parse(key + "-01");
                LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
                return getPeriodActual(start, end, channelCode, budgetGroup);
            }
        }
    }

    /**
     * 获取最新销售日期
     */
    public LocalDate getLatestDate() {
        return dailySales.keySet().stream()
                .max(LocalDate::compareTo)
                .orElse(null);
    }

    /**
     * 检查数据是否已加载
     */
    public boolean hasData() {
        return !dailySales.isEmpty();
    }

    /**
     * 获取数据统计
     */
    public Map<String, Object> getDataStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("loaded", hasData());
        stats.put("totalDays", dailySales.size());
        stats.put("totalMonthly", monthlyTotal.size());
        stats.put("latestDate", getLatestDate());
        if (!monthlyTotal.isEmpty()) {
            BigDecimal total = monthlyTotal.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalAmount", total);
        }
        return stats;
    }

    /**
     * 获取渠道名称映射
     */
    public Map<String, String> getChannelNames() {
        return CHANNEL_NAMES;
    }
}
