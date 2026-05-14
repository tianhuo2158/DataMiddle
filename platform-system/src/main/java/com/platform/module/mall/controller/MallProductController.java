package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.inventory.service.InventoryService;
import com.platform.module.mall.context.StoreContext;
import com.platform.module.mall.dto.ProductDetailVO;
import com.platform.module.mall.dto.ProductListVO;
import com.platform.module.mall.entity.Store;
import com.platform.module.mall.entity.StoreProduct;
import com.platform.module.mall.service.IStoreProductService;
import com.platform.module.mall.service.IStoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 小程序商城 - 商品Controller（多商家版）
 *
 * 核心变化（v2.0）：
 *   - 如果请求携带 storeId（通过 X-Store-Id Header 或 Token），只返回该门店圈选的商品
 *   - 商品价格优先使用门店专属价格（store_price），无则降级到 sale_price
 *   - 商品详情增加 storeId/storeName 字段
 */
@Slf4j
@RestController
@RequestMapping("/mall/product")
@RequiredArgsConstructor
@Tag(name = "小程序商城 - 商品管理", description = "商品列表、详情、搜索、分类等接口")
public class MallProductController {

    private final ProductMapper productMapper;
    private final InventoryService inventoryService;
    private final IStoreService storeService;
    private final IStoreProductService storeProductService;

    // ──────────────────────────────────────────────────────────
    // 商品列表（分页）
    // ──────────────────────────────────────────────────────────

    @Operation(summary = "商品列表", description = "分页查询商品列表，有门店上下文时只返回门店圈选商品")
    @GetMapping("/list")
    public Result<IPage<ProductListVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword) {

        Long storeId = StoreContext.getStoreId();
        log.info("商品列表: current={}, size={}, keyword={}, storeId={}", current, size, keyword, storeId);

        // 获取当前门店可售商品ID列表
        List<Long> storeProductIds = null;
        if (storeId != null) {
            storeProductIds = storeProductService.getProductIdsByStoreId(storeId);
            if (storeProductIds.isEmpty()) {
                // 门店未绑定任何商品，返回空列表
                Page<ProductListVO> emptyPage = new Page<>(current, size);
                emptyPage.setTotal(0);
                return Result.success(emptyPage);
            }
        }

        Page<Product> page = new Page<>(current, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        // 门店过滤
        if (storeProductIds != null) {
            wrapper.in(Product::getId, storeProductIds);
        }

        // 关键词搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Product::getProductName, keyword)
                              .or().like(Product::getProductCode, keyword));
        }

        wrapper.orderByDesc(Product::getCreateTime);
        IPage<Product> productPage = productMapper.selectPage(page, wrapper);

        // 加载门店商品配置（批量）
        Map<Long, StoreProduct> spMap = buildStoreProductMap(storeId, productPage.getRecords());

        // 门店信息
        Store store = (storeId != null) ? storeService.getById(storeId) : null;

        IPage<ProductListVO> voPage = productPage.convert(p -> convertToListVO(p, store, spMap.get(p.getId())));
        return Result.success(voPage);
    }

    // ──────────────────────────────────────────────────────────
    // 商品详情
    // ──────────────────────────────────────────────────────────

    @Operation(summary = "商品详情", description = "根据商品ID查询详细信息，有门店上下文时校验可售性")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@Parameter(description = "商品ID", required = true) @PathVariable Long id) {

        Long storeId = StoreContext.getStoreId();
        log.info("商品详情: id={}, storeId={}", id, storeId);

        Product product = productMapper.selectById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }

        // 如果有门店上下文，校验商品是否在本店上架
        if (storeId != null && !storeProductService.isProductAvailableInStore(storeId, id)) {
            return Result.error("该商品在当前门店不可购买");
        }

        StoreProduct sp = (storeId != null) ? storeProductService.getByStoreAndProduct(storeId, id) : null;
        Store store = (storeId != null) ? storeService.getById(storeId) : null;

        ProductDetailVO vo = convertToDetailVO(product, store, sp);
        return Result.success(vo);
    }

    // ──────────────────────────────────────────────────────────
    // 热门商品 / 新品推荐
    // ──────────────────────────────────────────────────────────

    @Operation(summary = "热门商品", description = "查询热门商品推荐列表（有门店上下文时只返回本店商品）")
    @GetMapping("/hot")
    public Result<List<ProductListVO>> hot(@Parameter(description = "数量") @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(queryProductList(null, limit, true, false));
    }

    @Operation(summary = "新品推荐", description = "查询最新上架商品（有门店上下文时只返回本店商品）")
    @GetMapping("/new")
    public Result<List<ProductListVO>> newProducts(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(queryProductList(null, limit, false, false));
    }

    @Operation(summary = "门店精选商品", description = "首页精选（is_featured=1）")
    @GetMapping("/featured")
    public Result<List<ProductListVO>> featured(@RequestParam(defaultValue = "8") Integer limit) {
        return Result.success(queryProductList(null, limit, false, true));
    }

    // ──────────────────────────────────────────────────────────
    // 搜索
    // ──────────────────────────────────────────────────────────

    @Operation(summary = "搜索商品", description = "根据关键词搜索商品（有门店上下文时只搜索本店商品）")
    @GetMapping("/search")
    public Result<List<ProductListVO>> search(
            @Parameter(description = "关键词", required = true) @RequestParam String keyword,
            @RequestParam(defaultValue = "20") Integer limit) {

        Long storeId = StoreContext.getStoreId();
        log.info("搜索商品: keyword={}, storeId={}", keyword, storeId);

        List<Long> storeProductIds = (storeId != null) ? storeProductService.getProductIdsByStoreId(storeId) : null;

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
               .and(w -> w.like(Product::getProductName, keyword).or().like(Product::getProductCode, keyword))
               .orderByDesc(Product::getCreateTime)
               .last("LIMIT " + limit);

        if (storeProductIds != null) {
            if (storeProductIds.isEmpty()) return Result.success(new ArrayList<>());
            wrapper.in(Product::getId, storeProductIds);
        }

        List<Product> products = productMapper.selectList(wrapper);
        Map<Long, StoreProduct> spMap = buildStoreProductMap(storeId, products);
        Store store = (storeId != null) ? storeService.getById(storeId) : null;

        return Result.success(products.stream()
                .map(p -> convertToListVO(p, store, spMap.get(p.getId())))
                .collect(Collectors.toList()));
    }

    // ──────────────────────────────────────────────────────────
    // 分类 / 类型查询
    // ──────────────────────────────────────────────────────────

    @Operation(summary = "商品分类列表（简版）")
    @GetMapping("/categories")
    public Result<List<String>> categories() {
        List<String> categories = List.of(
            "新鲜水果", "新鲜蔬菜", "肉禽蛋品", "海鲜水产", "米面粮油", "休闲零食"
        );
        return Result.success(categories);
    }

    @Operation(summary = "根据分类查询商品")
    @GetMapping("/by-category/{categoryId}")
    public Result<IPage<ProductListVO>> byCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {

        Long storeId = StoreContext.getStoreId();
        List<Long> storeProductIds = (storeId != null) ? storeProductService.getProductIdsByStoreId(storeId) : null;

        Page<Product> page = new Page<>(current, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1).eq(Product::getCategoryId, categoryId)
               .orderByDesc(Product::getCreateTime);
        if (storeProductIds != null) {
            if (storeProductIds.isEmpty()) {
                Page<ProductListVO> empty = new Page<>(current, size);
                empty.setTotal(0);
                return Result.success(empty);
            }
            wrapper.in(Product::getId, storeProductIds);
        }

        IPage<Product> productPage = productMapper.selectPage(page, wrapper);
        Map<Long, StoreProduct> spMap = buildStoreProductMap(storeId, productPage.getRecords());
        Store store = (storeId != null) ? storeService.getById(storeId) : null;
        return Result.success(productPage.convert(p -> convertToListVO(p, store, spMap.get(p.getId()))));
    }

    @Operation(summary = "根据商品类型查询商品")
    @GetMapping("/by-type/{productType}")
    public Result<List<ProductListVO>> byType(
            @PathVariable Integer productType,
            @RequestParam(defaultValue = "20") Integer limit) {

        Long storeId = StoreContext.getStoreId();
        List<Long> storeProductIds = (storeId != null) ? storeProductService.getProductIdsByStoreId(storeId) : null;

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1).eq(Product::getProductType, productType)
               .orderByDesc(Product::getCreateTime).last("LIMIT " + limit);
        if (storeProductIds != null) {
            if (storeProductIds.isEmpty()) return Result.success(new ArrayList<>());
            wrapper.in(Product::getId, storeProductIds);
        }

        List<Product> products = productMapper.selectList(wrapper);
        Map<Long, StoreProduct> spMap = buildStoreProductMap(storeId, products);
        Store store = (storeId != null) ? storeService.getById(storeId) : null;
        return Result.success(products.stream()
                .map(p -> convertToListVO(p, store, spMap.get(p.getId())))
                .collect(Collectors.toList()));
    }

    @Operation(summary = "批量查询商品详情")
    @PostMapping("/batch")
    public Result<List<ProductDetailVO>> batch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Result.error("商品ID列表不能为空");

        Long storeId = StoreContext.getStoreId();
        Store store = (storeId != null) ? storeService.getById(storeId) : null;
        List<Product> products = productMapper.selectBatchIds(ids);
        Map<Long, StoreProduct> spMap = buildStoreProductMap(storeId, products);
        return Result.success(products.stream()
                .map(p -> convertToDetailVO(p, store, spMap.get(p.getId())))
                .collect(Collectors.toList()));
    }

    // ──────────────────────────────────────────────────────────
    // 门店商品管理（管理后台）
    // ──────────────────────────────────────────────────────────

    @Operation(summary = "门店绑定商品（管理后台）", description = "将商品加入门店可售列表")
    @PostMapping("/store-product/bind")
    public Result<Void> bindProduct(@RequestParam Long storeId, @RequestParam Long productId) {
        storeProductService.bindProduct(storeId, productId);
        return Result.success("绑定成功", null);
    }

    @Operation(summary = "门店解绑商品（管理后台）", description = "将商品从门店下架")
    @DeleteMapping("/store-product/unbind")
    public Result<Void> unbindProduct(@RequestParam Long storeId, @RequestParam Long productId) {
        storeProductService.unbindProduct(storeId, productId);
        return Result.success("解绑成功", null);
    }

    @Operation(summary = "查询门店商品列表（管理后台）")
    @GetMapping("/store-product/list")
    public Result<IPage<ProductListVO>> storeProductList(
            @RequestParam Long storeId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {

        List<Long> productIds = storeProductService.getProductIdsByStoreId(storeId);
        if (productIds.isEmpty()) {
            Page<ProductListVO> empty = new Page<>(current, size);
            empty.setTotal(0);
            return Result.success(empty);
        }

        Page<Product> page = new Page<>(current, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Product::getId, productIds).orderByAsc(Product::getId);
        IPage<Product> productPage = productMapper.selectPage(page, wrapper);

        Store store = storeService.getById(storeId);
        Map<Long, StoreProduct> spMap = buildStoreProductMap(storeId, productPage.getRecords());
        return Result.success(productPage.convert(p -> convertToListVO(p, store, spMap.get(p.getId()))));
    }

    // ──────────────────────────────────────────────────────────
    // 私有方法
    // ──────────────────────────────────────────────────────────

    /**
     * 构建 productId → StoreProduct 的 Map（批量查询，减少 N+1）
     */
    private Map<Long, StoreProduct> buildStoreProductMap(Long storeId, List<Product> products) {
        if (storeId == null || products == null || products.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        List<Long> ids = products.stream().map(Product::getId).collect(Collectors.toList());
        LambdaQueryWrapper<StoreProduct> w = new LambdaQueryWrapper<>();
        w.eq(StoreProduct::getStoreId, storeId).in(StoreProduct::getProductId, ids);
        return storeProductService.list(w).stream()
                .collect(Collectors.toMap(StoreProduct::getProductId, sp -> sp));
    }

    /**
     * 通用商品列表查询（带门店过滤 + 精选/推荐过滤）
     */
    private List<ProductListVO> queryProductList(String keyword, int limit, boolean onlyRecommend, boolean onlyFeatured) {
        Long storeId = StoreContext.getStoreId();
        List<Long> storeProductIds = (storeId != null) ? storeProductService.getProductIdsByStoreId(storeId) : null;
        if (storeProductIds != null && storeProductIds.isEmpty()) return new ArrayList<>();

        // 如需过滤推荐/精选，则先从 mall_store_product 查符合条件的 productId
        if (storeId != null && (onlyRecommend || onlyFeatured)) {
            LambdaQueryWrapper<StoreProduct> spWrapper = new LambdaQueryWrapper<>();
            spWrapper.eq(StoreProduct::getStoreId, storeId).eq(StoreProduct::getStatus, 1);
            if (onlyRecommend) spWrapper.eq(StoreProduct::getIsRecommend, 1);
            if (onlyFeatured)  spWrapper.eq(StoreProduct::getIsFeatured, 1);
            spWrapper.orderByAsc(StoreProduct::getSort);
            List<Long> featuredIds = storeProductService.list(spWrapper).stream()
                    .map(StoreProduct::getProductId).collect(Collectors.toList());
            if (featuredIds.isEmpty()) return new ArrayList<>();
            storeProductIds = featuredIds;
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        if (storeProductIds != null) wrapper.in(Product::getId, storeProductIds);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Product::getProductName, keyword).or().like(Product::getProductCode, keyword));
        }
        wrapper.orderByDesc(Product::getCreateTime).last("LIMIT " + limit);

        List<Product> products = productMapper.selectList(wrapper);
        Map<Long, StoreProduct> spMap = buildStoreProductMap(storeId, products);
        Store store = (storeId != null) ? storeService.getById(storeId) : null;
        return products.stream().map(p -> convertToListVO(p, store, spMap.get(p.getId()))).collect(Collectors.toList());
    }

    private ProductListVO convertToListVO(Product product, Store store, StoreProduct sp) {
        ProductListVO vo = new ProductListVO();
        vo.setId(product.getId());
        vo.setProductCode(product.getProductCode());
        vo.setProductName(product.getProductName());
        vo.setSpecification(product.getProductSpec());
        vo.setUnit(product.getUnit());

        // 价格：门店专属价格 > 商品原价
        if (sp != null && sp.getStorePrice() != null) {
            vo.setSalePrice(sp.getStorePrice());
            vo.setStorePrice(sp.getStorePrice());
        } else {
            vo.setSalePrice(product.getSalePrice());
        }
        vo.setImage(product.getProductImage() != null ? product.getProductImage() : "");

        // 库存
        try {
            Integer stock = inventoryService.getAvailableStock(product.getProductCode());
            vo.setStock(stock != null ? stock : 0);
        } catch (Exception e) {
            log.warn("查询库存失败: productCode={}", product.getProductCode());
            vo.setStock(0);
        }

        vo.setCategoryName(null);

        // 门店信息
        if (store != null) {
            vo.setStoreId(store.getId());
            vo.setStoreName(store.getStoreName());
        }
        if (sp != null) {
            vo.setIsRecommend(sp.getIsRecommend() != null && sp.getIsRecommend() == 1);
            vo.setIsFeatured(sp.getIsFeatured() != null && sp.getIsFeatured() == 1);
        }

        return vo;
    }

    private ProductDetailVO convertToDetailVO(Product product, Store store, StoreProduct sp) {
        ProductDetailVO vo = new ProductDetailVO();
        vo.setId(product.getId());
        vo.setProductCode(product.getProductCode());
        vo.setProductName(product.getProductName());
        vo.setSpecification(product.getProductSpec());
        vo.setUnit(product.getUnit());

        // 价格：门店专属价格 > 商品原价
        if (sp != null && sp.getStorePrice() != null) {
            vo.setSalePrice(sp.getStorePrice());
        } else {
            vo.setSalePrice(product.getSalePrice());
        }
        vo.setDescription(product.getDescription() != null ? product.getDescription() : "");

        String img = product.getProductImage();
        if (img != null && !img.isEmpty()) {
            vo.setImages(Arrays.asList(img.split(",")));
        } else {
            vo.setImages(new ArrayList<>());
        }

        try {
            Integer stock = inventoryService.getAvailableStock(product.getProductCode());
            vo.setStock(stock != null ? stock : 0);
        } catch (Exception e) {
            log.warn("查询库存失败: productCode={}", product.getProductCode());
            vo.setStock(0);
        }

        vo.setCategoryName(null);
        vo.setAttributes(null);

        // 门店信息
        if (store != null) {
            vo.setStoreId(store.getId());
            vo.setStoreName(store.getStoreName());
        }

        return vo;
    }
}
