package com.platform.module.masterdata.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.masterdata.dto.SupplierDTO;
import com.platform.module.masterdata.entity.Supplier;
import com.platform.module.masterdata.mapper.SupplierMapper;
import com.platform.module.masterdata.service.SupplierService;
import com.platform.module.masterdata.vo.SupplierVO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 供应商服务实现类
 *
 * @author platform
 * @since 2026-01-02
 */
@Slf4j
@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    // 供应商类型映射
    private static final Map<Integer, String> SUPPLIER_TYPE_MAP = new HashMap<>();
    // 信用等级映射
    private static final Map<Integer, String> CREDIT_RATING_MAP = new HashMap<>();
    // 状态映射
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();

    static {
        SUPPLIER_TYPE_MAP.put(1, "原料供应商");
        SUPPLIER_TYPE_MAP.put(2, "加工厂");
        SUPPLIER_TYPE_MAP.put(3, "其他");

        CREDIT_RATING_MAP.put(1, "优秀");
        CREDIT_RATING_MAP.put(2, "良好");
        CREDIT_RATING_MAP.put(3, "一般");
        CREDIT_RATING_MAP.put(4, "差");

        STATUS_MAP.put(0, "停用");
        STATUS_MAP.put(1, "启用");
    }

    @Override
    public IPage<SupplierVO> pageList(Page<Supplier> page, String supplierName, Integer supplierType, Integer status) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(supplierName), Supplier::getSupplierName, supplierName)
                .eq(supplierType != null, Supplier::getSupplierType, supplierType)
                .eq(status != null, Supplier::getStatus, status)
                .orderByDesc(Supplier::getCreateTime);

        IPage<Supplier> supplierPage = this.page(page, wrapper);
        return supplierPage.convert(this::convertToVO);
    }

    @Override
    public SupplierVO getDetailById(Long id) {
        Supplier supplier = this.getById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        return convertToVO(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSupplier(SupplierDTO dto) {
        // 校验供应商编码是否已存在
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Supplier::getSupplierCode, dto.getSupplierCode());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("供应商编码已存在");
        }

        // 转换并保存
        Supplier supplier = BeanUtil.copyProperties(dto, Supplier.class);
        supplier.setStatus(1); // 默认启用

        boolean success = this.save(supplier);
        if (!success) {
            throw new BusinessException("创建供应商失败");
        }

        log.info("创建供应商成功, 供应商ID: {}, 供应商编码: {}", supplier.getId(), supplier.getSupplierCode());
        return supplier.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSupplier(SupplierDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("供应商ID不能为空");
        }

        // 校验供应商是否存在
        Supplier existSupplier = this.getById(dto.getId());
        if (existSupplier == null) {
            throw new BusinessException("供应商不存在");
        }

        // 如果修改了供应商编码,校验新编码是否已存在
        if (!existSupplier.getSupplierCode().equals(dto.getSupplierCode())) {
            LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Supplier::getSupplierCode, dto.getSupplierCode())
                    .ne(Supplier::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("供应商编码已存在");
            }
        }

        // 更新
        Supplier supplier = BeanUtil.copyProperties(dto, Supplier.class);

        boolean success = this.updateById(supplier);
        if (success) {
            log.info("更新供应商成功, 供应商ID: {}, 供应商编码: {}", supplier.getId(), supplier.getSupplierCode());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSupplier(Long id) {
        Supplier supplier = this.getById(id);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }

        // 这里可以添加业务校验,如:是否有采购订单等

        boolean success = this.removeById(id);
        if (success) {
            log.info("删除供应商成功, 供应商ID: {}, 供应商编码: {}", id, supplier.getSupplierCode());
        }
        return success;
    }

    @Override
    public SupplierVO getBySupplierCode(String supplierCode) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Supplier::getSupplierCode, supplierCode);
        Supplier supplier = this.getOne(wrapper);
        if (supplier == null) {
            throw new BusinessException("供应商不存在");
        }
        return convertToVO(supplier);
    }

    /**
     * 转换为VO
     */
    private SupplierVO convertToVO(Supplier supplier) {
        SupplierVO vo = BeanUtil.copyProperties(supplier, SupplierVO.class);
        // 设置类型名称
        vo.setSupplierTypeName(SUPPLIER_TYPE_MAP.get(supplier.getSupplierType()));
        // 设置状态名称
        vo.setStatusName(STATUS_MAP.get(supplier.getStatus()));
        // 设置信用等级名称
        vo.setCreditRatingName(CREDIT_RATING_MAP.get(supplier.getCreditRating()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("供应商ID列表不能为空");
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不正确");
        }

        LambdaUpdateWrapper<Supplier> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Supplier::getId, ids).set(Supplier::getStatus, status);
        boolean success = this.update(null, wrapper);
        if (success) {
            log.info("批量修改供应商状态成功, 供应商数量: {}, 状态: {}", ids.size(), status);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateCreditRating(List<Long> ids, Integer creditRating) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("供应商ID列表不能为空");
        }
        if (creditRating == null) {
            throw new BusinessException("信用等级不能为空");
        }

        LambdaUpdateWrapper<Supplier> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Supplier::getId, ids).set(Supplier::getCreditRating, creditRating);
        boolean success = this.update(null, wrapper);
        if (success) {
            log.info("批量设置供应商信用等级成功, 供应商数量: {}, 等级: {}", ids.size(), creditRating);
        }
        return success;
    }

    @Override
    public Map<String, Long> countByType() {
        List<Supplier> suppliers = this.list();
        Map<String, Long> result = new HashMap<>();
        for (Map.Entry<Integer, String> entry : SUPPLIER_TYPE_MAP.entrySet()) {
            long count = suppliers.stream().filter(s -> entry.getKey().equals(s.getSupplierType())).count();
            if (count > 0) {
                result.put(entry.getValue(), count);
            }
        }
        return result;
    }

    @Override
    public Map<String, Long> countByStatus() {
        List<Supplier> suppliers = this.list();
        Map<String, Long> result = new HashMap<>();
        result.put("启用", suppliers.stream().filter(s -> s.getStatus() == 1).count());
        result.put("停用", suppliers.stream().filter(s -> s.getStatus() == 0).count());
        return result;
    }

    @Override
    public Map<String, Long> countByCreditRating() {
        List<Supplier> suppliers = this.list();
        Map<String, Long> result = new HashMap<>();
        for (Map.Entry<Integer, String> entry : CREDIT_RATING_MAP.entrySet()) {
            long count = suppliers.stream().filter(s -> entry.getKey().equals(s.getCreditRating())).count();
            if (count > 0) {
                result.put(entry.getValue(), count);
            }
        }
        return result;
    }

    @Override
    public IPage<SupplierVO> queryByCreditRating(Page<Supplier> page, Integer creditRating) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Supplier::getCreditRating, creditRating)
                .orderByDesc(Supplier::getCreateTime);

        IPage<Supplier> supplierPage = this.page(page, wrapper);
        return supplierPage.convert(this::convertToVO);
    }

    @Override
    public IPage<SupplierVO> queryByType(Page<Supplier> page, Integer supplierType) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Supplier::getSupplierType, supplierType)
                .orderByDesc(Supplier::getCreateTime);

        IPage<Supplier> supplierPage = this.page(page, wrapper);
        return supplierPage.convert(this::convertToVO);
    }

    @Override
    public void exportSuppliers(String supplierName, Integer supplierType, Integer status, HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(supplierName), Supplier::getSupplierName, supplierName)
                .eq(supplierType != null, Supplier::getSupplierType, supplierType)
                .eq(status != null, Supplier::getStatus, status)
                .orderByDesc(Supplier::getCreateTime);

        List<Supplier> suppliers = this.list(wrapper);
        List<SupplierVO> voList = suppliers.stream().map(this::convertToVO).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("供应商列表_" + System.currentTimeMillis(), StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        try (ServletOutputStream out = response.getOutputStream();
             ExcelWriter writer = ExcelUtil.getWriter(true)) {
            
            writer.addHeaderAlias("supplierCode", "供应商编码");
            writer.addHeaderAlias("supplierName", "供应商名称");
            writer.addHeaderAlias("supplierTypeName", "供应商类型");
            writer.addHeaderAlias("contactPerson", "联系人");
            writer.addHeaderAlias("contactPhone", "联系电话");
            writer.addHeaderAlias("contactAddress", "联系地址");
            writer.addHeaderAlias("bankName", "开户行");
            writer.addHeaderAlias("bankAccount", "银行账号");
            writer.addHeaderAlias("creditRatingName", "信用等级");
            writer.addHeaderAlias("statusName", "状态");

            writer.write(voList, true);
            writer.flush(out);
        }

        log.info("导出供应商列表成功, 供应商数量: {}", voList.size());
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("供应商导入模板", StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        try (ServletOutputStream out = response.getOutputStream();
             ExcelWriter writer = ExcelUtil.getWriter(true)) {
            
            writer.addHeaderAlias("supplierCode", "供应商编码*");
            writer.addHeaderAlias("supplierName", "供应商名称*");
            writer.addHeaderAlias("supplierType", "供应商类型(1-原料供应商 2-加工厂 3-其他)");
            writer.addHeaderAlias("contactPerson", "联系人");
            writer.addHeaderAlias("contactPhone", "联系电话");
            writer.addHeaderAlias("contactAddress", "联系地址");
            writer.addHeaderAlias("bankName", "开户行");
            writer.addHeaderAlias("bankAccount", "银行账号");
            writer.addHeaderAlias("paymentTerms", "付款条款");
            writer.addHeaderAlias("creditRating", "信用等级(1-优秀 2-良好 3-一般 4-差)");

            List<Map<String, Object>> rows = new ArrayList<>();
            Map<String, Object> row = new HashMap<>();
            row.put("supplierCode", "SUP001");
            row.put("supplierName", "Test Supplier A");
            row.put("supplierType", "1");
            row.put("contactPerson", "Li Si");
            row.put("contactPhone", "13900139000");
            row.put("contactAddress", "456 Test Avenue");
            row.put("bankName", "ICBC");
            row.put("bankAccount", "6222001234567890");
            row.put("paymentTerms", "Net 30");
            row.put("creditRating", "1");
            rows.add(row);

            writer.write(rows, true);
            writer.flush(out);
        }

        log.info("下载供应商导入模板");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importSuppliers(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        try {
            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());
            
            reader.addHeaderAlias("供应商编码*", "supplierCode");
            reader.addHeaderAlias("供应商名称*", "supplierName");
            reader.addHeaderAlias("供应商类型(1-原料供应商 2-加工厂 3-其他)", "supplierType");
            reader.addHeaderAlias("联系人", "contactPerson");
            reader.addHeaderAlias("联系电话", "contactPhone");
            reader.addHeaderAlias("联系地址", "contactAddress");
            reader.addHeaderAlias("开户行", "bankName");
            reader.addHeaderAlias("银行账号", "bankAccount");
            reader.addHeaderAlias("付款条款", "paymentTerms");
            reader.addHeaderAlias("信用等级(1-优秀 2-良好 3-一般 4-差)", "creditRating");

            List<SupplierDTO> dtoList = reader.readAll(SupplierDTO.class);
            
            if (dtoList.isEmpty()) {
                throw new BusinessException("文件中没有数据");
            }

            int successCount = 0;
            int failCount = 0;
            StringBuilder errorMsg = new StringBuilder();

            for (SupplierDTO dto : dtoList) {
                try {
                    if (StrUtil.isBlank(dto.getSupplierCode()) || StrUtil.isBlank(dto.getSupplierName())) {
                        failCount++;
                        errorMsg.append("供应商编码或名称为空; ");
                        continue;
                    }

                    LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(Supplier::getSupplierCode, dto.getSupplierCode());
                    if (this.count(wrapper) > 0) {
                        failCount++;
                        errorMsg.append(dto.getSupplierCode()).append("已存在; ");
                        continue;
                    }

                    Supplier supplier = BeanUtil.copyProperties(dto, Supplier.class);
                    supplier.setStatus(1);
                    supplier.setSyncToWdt(0);
                    this.save(supplier);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    errorMsg.append(dto.getSupplierCode()).append("导入失败: ").append(e.getMessage()).append("; ");
                }
            }

            String result = String.format("导入完成! 成功: %d条, 失败: %d条", successCount, failCount);
            if (failCount > 0) {
                result += ". 失败原因: " + errorMsg.toString();
            }

            log.info("批量导入供应商, 成功: {}, 失败: {}", successCount, failCount);
            return result;

        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            throw new BusinessException("读取Excel文件失败: " + e.getMessage());
        }
    }
}
