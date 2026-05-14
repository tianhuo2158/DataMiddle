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
import com.platform.module.masterdata.dto.ProductDTO;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.masterdata.service.ProductService;
import com.platform.module.masterdata.vo.ProductVO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 *
 * @author platform
 * @since 2026-01-02
 */
@Slf4j
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    // 状态映射
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();

    static {
        STATUS_MAP.put(0, "停用");
        STATUS_MAP.put(1, "启用");
    }

    @Override
    public IPage<ProductVO> pageList(Page<Product> page, String productName, String productType, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(productName), Product::getProductName, productName)
                .eq(StrUtil.isNotBlank(productType), Product::getProductType, productType)
                .eq(status != null, Product::getStatus, status)
                .orderByDesc(Product::getCreateTime);

        IPage<Product> productPage = this.page(page, wrapper);
        return productPage.convert(this::convertToVO);
    }

    @Override
    public ProductVO getDetailById(Long id) {
        Product product = this.getById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return convertToVO(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProduct(ProductDTO dto) {
        // 校验商品编码是否已存在
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getProductCode, dto.getProductCode());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("商品编码已存在");
        }

        // 转换并保存
        Product product = BeanUtil.copyProperties(dto, Product.class);
        product.setStatus(1); // 默认启用
        // createBy 和 createTime 由 MetaObjectHandler 自动填充

        boolean success = this.save(product);
        if (!success) {
            throw new BusinessException("创建商品失败");
        }

        log.info("创建商品成功, 商品ID: {}, 商品编码: {}", product.getId(), product.getProductCode());
        return product.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProduct(ProductDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("商品ID不能为空");
        }

        // 校验商品是否存在
        Product existProduct = this.getById(dto.getId());
        if (existProduct == null) {
            throw new BusinessException("商品不存在");
        }

        // 如果修改了商品编码,校验新编码是否已存在
        if (!existProduct.getProductCode().equals(dto.getProductCode())) {
            LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Product::getProductCode, dto.getProductCode())
                    .ne(Product::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("商品编码已存在");
            }
        }

        // 更新
        Product product = BeanUtil.copyProperties(dto, Product.class);
        // updateBy 和 updateTime 由 MetaObjectHandler 自动填充

        boolean success = this.updateById(product);
        if (success) {
            log.info("更新商品成功, 商品ID: {}, 商品编码: {}", product.getId(), product.getProductCode());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProduct(Long id) {
        Product product = this.getById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        // 这里可以添加业务校验,如:是否有库存、是否有订单等

        boolean success = this.removeById(id);
        if (success) {
            log.info("删除商品成功, 商品ID: {}, 商品编码: {}", id, product.getProductCode());
        }
        return success;
    }

    @Override
    public ProductVO getByProductCode(String productCode) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getProductCode, productCode);
        Product product = this.getOne(wrapper);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return convertToVO(product);
    }

    /**
     * 转换为VO
     */
    private ProductVO convertToVO(Product product) {
        ProductVO vo = BeanUtil.copyProperties(product, ProductVO.class);
        // 设置状态名称
        vo.setStatusName(STATUS_MAP.get(product.getStatus()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("商品ID列表不能为空");
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不正确");
        }

        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Product::getId, ids).set(Product::getStatus, status);
        boolean success = this.update(wrapper);
        if (success) {
            log.info("批量修改商品状态成功, 商品数量: {}, 状态: {}", ids.size(), status);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateCategory(List<Long> ids, String category) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("商品ID列表不能为空");
        }
        if (StrUtil.isBlank(category)) {
            throw new BusinessException("分类不能为空");
        }

        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Product::getId, ids).set(Product::getCategory, category);
        boolean success = this.update(wrapper);
        if (success) {
            log.info("批量设置商品分类成功, 商品数量: {}, 分类: {}", ids.size(), category);
        }
        return success;
    }

    @Override
    public Map<String, Long> countByCategory() {
        List<Product> products = this.list();
        return products.stream()
                .collect(Collectors.groupingBy(
                        p -> StrUtil.isBlank(p.getCategory()) ? "未分类" : p.getCategory(),
                        Collectors.counting()
                ));
    }

    @Override
    public Map<String, Long> countByType() {
        List<Product> products = this.list();
        return products.stream()
                .collect(Collectors.groupingBy(
                        p -> StrUtil.isBlank(p.getProductType()) ? "未知类型" : p.getProductType(),
                        Collectors.counting()
                ));
    }

    @Override
    public Map<String, Long> countByStatus() {
        List<Product> products = this.list();
        Map<String, Long> result = new HashMap<>();
        result.put("启用", products.stream().filter(p -> p.getStatus() == 1).count());
        result.put("停用", products.stream().filter(p -> p.getStatus() == 0).count());
        return result;
    }

    @Override
    public IPage<ProductVO> queryByPriceRange(Page<Product> page, BigDecimal minPrice, BigDecimal maxPrice) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(minPrice != null, Product::getSalePrice, minPrice)
                .le(maxPrice != null, Product::getSalePrice, maxPrice)
                .orderByDesc(Product::getCreateTime);

        IPage<Product> productPage = this.page(page, wrapper);
        return productPage.convert(this::convertToVO);
    }

    @Override
    public IPage<ProductVO> queryByLegalEntity(Page<Product> page, Long legalEntityId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getLegalEntityId, legalEntityId)
                .orderByDesc(Product::getCreateTime);

        IPage<Product> productPage = this.page(page, wrapper);
        return productPage.convert(this::convertToVO);
    }

    @Override
    public void exportProducts(String productName, String productType, Integer status, HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(productName), Product::getProductName, productName)
                .eq(StrUtil.isNotBlank(productType), Product::getProductType, productType)
                .eq(status != null, Product::getStatus, status)
                .orderByDesc(Product::getCreateTime);

        List<Product> products = this.list(wrapper);
        List<ProductVO> voList = products.stream().map(this::convertToVO).collect(Collectors.toList());

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("商品列表_" + System.currentTimeMillis(), StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        // 写入Excel
        try (ServletOutputStream out = response.getOutputStream();
             ExcelWriter writer = ExcelUtil.getWriter(true)) {
            
            // 自定义列名
            writer.addHeaderAlias("productCode", "商品编码");
            writer.addHeaderAlias("productName", "商品名称");
            writer.addHeaderAlias("productType", "商品类型");
            writer.addHeaderAlias("productSpec", "规格");
            writer.addHeaderAlias("unit", "单位");
            writer.addHeaderAlias("category", "分类");
            writer.addHeaderAlias("purchasePrice", "采购价");
            writer.addHeaderAlias("salePrice", "销售价");
            writer.addHeaderAlias("statusName", "状态");
            writer.addHeaderAlias("createTime", "创建时间");

            // 写出数据
            writer.write(voList, true);
            writer.flush(out);
        }

        log.info("导出商品列表成功, 商品数量: {}", voList.size());
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("商品导入模板", StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        try (ServletOutputStream out = response.getOutputStream();
             ExcelWriter writer = ExcelUtil.getWriter(true)) {
            
            // 写入表头
            writer.addHeaderAlias("productCode", "商品编码*");
            writer.addHeaderAlias("productName", "商品名称*");
            writer.addHeaderAlias("productType", "商品类型");
            writer.addHeaderAlias("productSpec", "规格");
            writer.addHeaderAlias("unit", "单位");
            writer.addHeaderAlias("category", "分类");
            writer.addHeaderAlias("purchasePrice", "采购价");
            writer.addHeaderAlias("salePrice", "销售价");
            writer.addHeaderAlias("legalEntityId", "法人主体ID");

            // 写入示例数据
            List<Map<String, Object>> rows = new ArrayList<>();
            Map<String, Object> row = new HashMap<>();
            row.put("productCode", "PROD001");
            row.put("productName", "Test Product C");
            row.put("productType", "NORMAL");
            row.put("productSpec", "10kg");
            row.put("unit", "pc");
            row.put("category", "Electronics");
            row.put("purchasePrice", "100.00");
            row.put("salePrice", "150.00");
            row.put("legalEntityId", "1");
            rows.add(row);

            writer.write(rows, true);
            writer.flush(out);
        }

        log.info("下载商品导入模板");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importProducts(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        try {
            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());
            
            // 设置列名映射
            reader.addHeaderAlias("商品编码*", "productCode");
            reader.addHeaderAlias("商品名称*", "productName");
            reader.addHeaderAlias("商品类型", "productType");
            reader.addHeaderAlias("规格", "productSpec");
            reader.addHeaderAlias("单位", "unit");
            reader.addHeaderAlias("分类", "category");
            reader.addHeaderAlias("采购价", "purchasePrice");
            reader.addHeaderAlias("销售价", "salePrice");
            reader.addHeaderAlias("法人主体ID", "legalEntityId");

            // 读取数据
            List<ProductDTO> dtoList = reader.readAll(ProductDTO.class);
            
            if (dtoList.isEmpty()) {
                throw new BusinessException("文件中没有数据");
            }

            // 批量保存
            int successCount = 0;
            int failCount = 0;
            StringBuilder errorMsg = new StringBuilder();

            for (ProductDTO dto : dtoList) {
                try {
                    // 检查必填项
                    if (StrUtil.isBlank(dto.getProductCode()) || StrUtil.isBlank(dto.getProductName())) {
                        failCount++;
                        errorMsg.append("商品编码或名称为空; ");
                        continue;
                    }

                    // 检查商品编码是否已存在
                    LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(Product::getProductCode, dto.getProductCode());
                    if (this.count(wrapper) > 0) {
                        failCount++;
                        errorMsg.append(dto.getProductCode()).append("已存在; ");
                        continue;
                    }

                    // 保存
                    Product product = BeanUtil.copyProperties(dto, Product.class);
                    product.setStatus(1); // 默认启用
                    this.save(product);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    errorMsg.append(dto.getProductCode()).append("导入失败: ").append(e.getMessage()).append("; ");
                }
            }

            String result = String.format("导入完成! 成功: %d条, 失败: %d条", successCount, failCount);
            if (failCount > 0) {
                result += ". 失败原因: " + errorMsg.toString();
            }

            log.info("批量导入商品, 成功: {}, 失败: {}", successCount, failCount);
            return result;

        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            throw new BusinessException("读取Excel文件失败: " + e.getMessage());
        }
    }

    /**
     * 从云牧联ERP生产库（tb_SPJCB）导入商品主数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> importFromProduction(
            List<Map<String, Object>> rows,
            Map<String, Long> categoryCodeMap,
            Map<String, Long> productCodeToId) {

        int newCount = 0;
        int skipCount = 0;

        if (rows == null || rows.isEmpty()) {
            return Map.of("new", 0, "skip", 0, "total", 0);
        }

        // 查询已存在的商品编码
        List<Product> existList = this.list(new LambdaQueryWrapper<Product>()
                .select(Product::getProductCode, Product::getId));
        Map<String, Long> existCodeMap = new HashMap<>();
        for (Product p : existList) {
            if (p.getProductCode() != null) {
                existCodeMap.put(p.getProductCode(), p.getId());
                productCodeToId.put(p.getProductCode(), p.getId());
            }
        }

        for (Map<String, Object> row : rows) {
            String productCode = str(row.get("sCPBM"));
            if (productCode.isEmpty()) continue;

            if (existCodeMap.containsKey(productCode)) {
                productCodeToId.put(productCode, existCodeMap.get(productCode));
                skipCount++;
                continue;
            }

            try {
                Product product = new Product();
                product.setProductCode(productCode);
                product.setProductName(str(row.get("sCPMC")));
                product.setProductSpec(str(row.get("sGG")));
                product.setUnit(str(row.get("sJLDW")));

                // 商品类型映射：sCPSX 01=成品 02=原料 03=耗材
                String cpsx = str(row.get("sCPSX"));
                product.setProductType(mapProductType(cpsx));

                // 分类：优先sCPFL（二级），其次sCPLB（一级）
                String fl = str(row.get("sCPFL"));
                String lb = str(row.get("sCPLB"));
                product.setCategory(fl.isEmpty() ? lb : fl);
                Long categoryId = categoryCodeMap.get(fl);
                if (categoryId == null && !lb.isEmpty()) {
                    categoryId = categoryCodeMap.get(lb);
                }
                product.setCategoryId(categoryId);

                // 价格
                Object purchasePrice = row.get("fJHSJ");
                if (purchasePrice != null) {
                    try {
                        product.setPurchasePrice(new BigDecimal(purchasePrice.toString()));
                    } catch (Exception ignored) {}
                }

                // 状态
                Object syBz = row.get("iSYBZ");
                product.setStatus(syBz != null && "1".equals(syBz.toString()) ? 1 : 0);
                product.setHasSku(0);

                this.save(product);
                existCodeMap.put(productCode, product.getId());
                productCodeToId.put(productCode, product.getId());
                newCount++;

            } catch (Exception e) {
                log.warn("导入商品失败: code={}, err={}", productCode, e.getMessage());
                skipCount++;
            }
        }

        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("new", newCount);
        result.put("skip", skipCount);
        result.put("total", newCount + skipCount);
        log.info("商品导入完成: 新增={}, 跳过={}", newCount, skipCount);
        return result;
    }

    /** sCPSX → productType 映射 */
    private String mapProductType(String cpsx) {
        switch (cpsx) {
            case "01": return "成品";
            case "02": return "原料";
            case "03": return "耗材";
            case "04": return "半成品";
            default:   return cpsx.isEmpty() ? "其他" : cpsx;
        }
    }

    private String str(Object val) {
        if (val == null) return "";
        return val.toString().trim();
    }
}
