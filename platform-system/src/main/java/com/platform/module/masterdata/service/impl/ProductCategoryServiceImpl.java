package com.platform.module.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.masterdata.entity.ProductCategory;
import com.platform.module.masterdata.mapper.ProductCategoryMapper;
import com.platform.module.masterdata.service.ProductCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品分类 Service 实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory>
        implements ProductCategoryService {

    @Override
    public IPage<ProductCategory> pageList(Page<ProductCategory> page, String categoryName, Integer status, Long parentId) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(categoryName), ProductCategory::getCategoryName, categoryName)
               .eq(status != null, ProductCategory::getStatus, status)
               .eq(parentId != null, ProductCategory::getParentId, parentId)
               .orderByAsc(ProductCategory::getLevel)
               .orderByAsc(ProductCategory::getSortOrder);
        return this.page(page, wrapper);
    }

    @Override
    public List<ProductCategory> listTree() {
        // 查询所有启用分类
        List<ProductCategory> allCategories = this.list(
            new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getStatus, 1)
                .orderByAsc(ProductCategory::getLevel)
                .orderByAsc(ProductCategory::getSortOrder)
        );
        // 构建树
        return buildTree(allCategories, 0L);
    }

    private List<ProductCategory> buildTree(List<ProductCategory> all, Long parentId) {
        return all.stream()
                .filter(c -> parentId.equals(c.getParentId()))
                .peek(c -> buildTree(all, c.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductCategory> listByParentId(Long parentId) {
        return this.list(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getParentId, parentId)
                .eq(ProductCategory::getStatus, 1)
                .orderByAsc(ProductCategory::getSortOrder));
    }

    @Override
    public Long createCategory(ProductCategory category) {
        // 设置默认值
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }

        // 设置层级和路径
        if (category.getParentId() == 0L) {
            category.setLevel(1);
            category.setCategoryPath("0");
        } else {
            ProductCategory parent = this.getById(category.getParentId());
            if (parent != null) {
                category.setLevel(parent.getLevel() + 1);
                category.setCategoryPath(parent.getCategoryPath() + "/" + parent.getId());
            } else {
                category.setLevel(1);
                category.setCategoryPath("0");
            }
        }

        this.save(category);
        return category.getId();
    }

    @Override
    public boolean updateCategory(ProductCategory category) {
        return this.updateById(category);
    }

    @Override
    public boolean deleteCategory(Long id) {
        // 检查是否有子分类
        long childCount = this.count(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getParentId, id));
        if (childCount > 0) {
            throw new RuntimeException("该分类下存在子分类，无法删除");
        }
        return this.removeById(id);
    }

    @Override
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        List<ProductCategory> list = new ArrayList<>();
        for (Long id : ids) {
            ProductCategory category = new ProductCategory();
            category.setId(id);
            category.setStatus(status);
            list.add(category);
        }
        return this.updateBatchById(list);
    }

    /**
     * 从云牧联ERP生产库导入商品分类
     * <p>
     * 映射规则：
     *   sCPLB（2位大类编码） → 一级分类（level=1，parentId=0）
     *   sCPFL（6位小类编码） → 二级分类（level=2，parentId=一级分类id）
     * <p>
     * 分类名称来源：
     *   一级名称 = rows中sCPLXSX字段（商品类型描述）或 "大类"+sCPLB
     *   二级名称 = rows中sCPMC的共同前缀，或直接用sCPFL编码
     * <p>
     * 幂等性：按categoryCode查重，已存在则跳过
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> importFromProduction(List<Map<String, Object>> rows) {
        int newCount = 0;
        int skipCount = 0;

        if (rows == null || rows.isEmpty()) {
            return Map.of("new", 0, "skip", 0, "total", 0);
        }

        // ── Step1: 提取所有一级分类（DISTINCT sCPLB）并找其名称 ──────────
        // sCPLXSX字段存放"商品类型描述"（如"原料"、"半成品"等）
        Map<String, String> level1Names = new LinkedHashMap<>(); // lb编码 -> 名称
        for (Map<String, Object> row : rows) {
            String lb = str(row.get("sCPLB"));
            if (!lb.isEmpty() && !level1Names.containsKey(lb)) {
                // 优先取 sCPLXSX（商品类型属性描述），其次用 "类别-"+lb
                String name = str(row.get("sCPLXSX"));
                if (name.isEmpty()) {
                    name = "类别-" + lb;
                }
                level1Names.put(lb, name);
            }
        }

        // ── Step2: 提取所有二级分类（DISTINCT sCPLB+sCPFL）─────────────
        // sCPFL字段：如 "001002"，前3位是父编码，后3位是子编码
        // 名称：取该分类下的第一条商品名称作为分类名称参考
        Map<String, String> level2Names = new LinkedHashMap<>(); // lb+"|"+fl -> 名称
        Map<String, String> level2FlName = new LinkedHashMap<>(); // fl编码 -> 名称
        for (Map<String, Object> row : rows) {
            String lb = str(row.get("sCPLB"));
            String fl = str(row.get("sCPFL"));
            String key = lb + "|" + fl;
            if (!lb.isEmpty() && !fl.isEmpty() && !level2Names.containsKey(key)) {
                // 取该小类第一个商品名称的前缀作为分类名，或直接用fl编码
                String firstProductName = str(row.get("sCPMC"));
                String flName = fl; // 默认用编码
                if (!firstProductName.isEmpty() && firstProductName.length() > 2) {
                    // 截取前2个中文字（最多4字节）作为分类名提示，加上编码区分
                    flName = fl;
                }
                level2Names.put(key, flName);
                level2FlName.put(fl, flName);
            }
        }

        // ── Step3: 查询已存在的分类编码（用于去重）─────────────────────
        List<ProductCategory> existingList = this.list(
                new LambdaQueryWrapper<ProductCategory>().select(ProductCategory::getCategoryCode));
        Set<String> existingCodes = existingList.stream()
                .map(ProductCategory::getCategoryCode)
                .collect(java.util.stream.Collectors.toSet());

        // ── Step4: 保存一级分类，构建编码→ID映射 ─────────────────────
        Map<String, Long> level1IdMap = new LinkedHashMap<>(); // lb编码 -> 本地id

        // 先查已存在的一级分类id
        List<ProductCategory> existL1 = this.list(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getLevel, 1)
                .in(!level1Names.isEmpty(), ProductCategory::getCategoryCode, level1Names.keySet()));
        for (ProductCategory cat : existL1) {
            level1IdMap.put(cat.getCategoryCode(), cat.getId());
        }

        for (Map.Entry<String, String> entry : level1Names.entrySet()) {
            String lb = entry.getKey();
            String name = entry.getValue();
            if (level1IdMap.containsKey(lb)) {
                skipCount++;
                continue;
            }
            if (existingCodes.contains(lb)) {
                // 已存在但不在本次查询中（可能level不同），查出id
                ProductCategory existing = this.getOne(new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getCategoryCode, lb).last("LIMIT 1"));
                if (existing != null) {
                    level1IdMap.put(lb, existing.getId());
                    skipCount++;
                    continue;
                }
            }
            // 新建一级分类
            ProductCategory cat = new ProductCategory();
            cat.setCategoryCode(lb);
            cat.setCategoryName(name);
            cat.setParentId(0L);
            cat.setLevel(1);
            cat.setCategoryPath("0");
            cat.setSortOrder(0);
            cat.setStatus(1);
            this.save(cat);
            level1IdMap.put(lb, cat.getId());
            existingCodes.add(lb);
            newCount++;
            log.info("导入一级分类: code={}, name={}, id={}", lb, name, cat.getId());
        }

        // ── Step5: 保存二级分类 ─────────────────────────────────────
        for (Map.Entry<String, String> entry : level2Names.entrySet()) {
            String[] parts = entry.getKey().split("\\|");
            String lb = parts[0];
            String fl = parts[1];

            if (existingCodes.contains(fl)) {
                skipCount++;
                continue;
            }

            Long parentId = level1IdMap.get(lb);
            if (parentId == null) {
                log.warn("导入二级分类时找不到父分类: sCPLB={}", lb);
                skipCount++;
                continue;
            }

            ProductCategory parent = this.getById(parentId);
            ProductCategory cat = new ProductCategory();
            cat.setCategoryCode(fl);
            cat.setCategoryName("分类-" + fl);  // 名称后续可手工编辑
            cat.setParentId(parentId);
            cat.setLevel(2);
            cat.setCategoryPath(parent != null ? parent.getCategoryPath() + "/" + parentId : "0/" + parentId);
            cat.setSortOrder(0);
            cat.setStatus(1);
            this.save(cat);
            existingCodes.add(fl);
            newCount++;
            log.info("导入二级分类: code={}, parentCode={}, id={}", fl, lb, cat.getId());
        }

        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("new", newCount);
        result.put("skip", skipCount);
        result.put("total", newCount + skipCount);
        log.info("商品分类导入完成: 新增={}, 跳过={}", newCount, skipCount);
        return result;
    }

    /** 安全取字符串值，null转空串并trim */
    private String str(Object val) {
        if (val == null) return "";
        return val.toString().trim();
    }
}
