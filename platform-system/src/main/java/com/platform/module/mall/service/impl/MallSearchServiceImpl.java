package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.dto.ProductListVO;
import com.platform.module.mall.entity.MallSearchHistory;
import com.platform.module.mall.mapper.MallSearchHistoryMapper;
import com.platform.module.mall.service.MallSearchService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商城搜索 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallSearchServiceImpl implements MallSearchService {

    private final ProductMapper productMapper;
    private final MallSearchHistoryMapper searchHistoryMapper;

    @Override
    public IPage<ProductListVO> search(String keyword, Integer current, Integer size,
                                        Long userId, String sortBy,
                                        Double minPrice, Double maxPrice) {
        // 记录搜索历史
        if (keyword != null && !keyword.trim().isEmpty()) {
            saveSearchHistory(userId, keyword.trim());
        }

        Page<Product> page = new Page<>(current, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        // 关键词匹配
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Product::getProductName, keyword.trim())
                              .or()
                              .like(Product::getProductCode, keyword.trim()));
        }

        // 价格区间
        if (minPrice != null) {
            wrapper.ge(Product::getSalePrice, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(Product::getSalePrice, maxPrice);
        }

        // 排序
        if ("price_asc".equals(sortBy)) {
            wrapper.orderByAsc(Product::getSalePrice);
        } else if ("price_desc".equals(sortBy)) {
            wrapper.orderByDesc(Product::getSalePrice);
        } else {
            // 默认按创建时间倒序（新品优先）
            wrapper.orderByDesc(Product::getCreateTime);
        }

        IPage<Product> productPage = productMapper.selectPage(page, wrapper);
        return productPage.convert(this::convertToVO);
    }

    @Override
    public List<String> getSearchHistory(Long userId, int limit) {
        if (userId == null) {
            return List.of();
        }
        LambdaQueryWrapper<MallSearchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallSearchHistory::getUserId, userId)
               .orderByDesc(MallSearchHistory::getUpdateTime)
               .last("LIMIT " + limit);
        return searchHistoryMapper.selectList(wrapper)
                .stream()
                .map(MallSearchHistory::getKeyword)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteSearchHistory(Long userId, String keyword) {
        if (userId == null) {
            return;
        }
        LambdaQueryWrapper<MallSearchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallSearchHistory::getUserId, userId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.eq(MallSearchHistory::getKeyword, keyword.trim());
        }
        searchHistoryMapper.delete(wrapper);
    }

    @Override
    public List<String> getHotKeywords(int limit) {
        LambdaQueryWrapper<MallSearchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(MallSearchHistory::getKeyword)
               .orderByDesc(MallSearchHistory::getSearchCount)
               .last("LIMIT " + limit);
        return searchHistoryMapper.selectList(wrapper)
                .stream()
                .map(MallSearchHistory::getKeyword)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getSuggest(String prefix, int limit) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<MallSearchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(MallSearchHistory::getKeyword, prefix.trim())
               .orderByDesc(MallSearchHistory::getSearchCount)
               .last("LIMIT " + limit);
        return searchHistoryMapper.selectList(wrapper)
                .stream()
                .map(MallSearchHistory::getKeyword)
                .distinct()
                .collect(Collectors.toList());
    }

    // ==================== 私有方法 ====================

    /**
     * 保存搜索历史（同一用户同一关键词合并，增加搜索次数）
     */
    private void saveSearchHistory(Long userId, String keyword) {
        try {
            if (userId != null) {
                // 用户有登录，查找已有记录
                LambdaQueryWrapper<MallSearchHistory> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(MallSearchHistory::getUserId, userId)
                       .eq(MallSearchHistory::getKeyword, keyword);
                MallSearchHistory existing = searchHistoryMapper.selectOne(wrapper);
                if (existing != null) {
                    existing.setSearchCount(existing.getSearchCount() + 1);
                    searchHistoryMapper.updateById(existing);
                } else {
                    MallSearchHistory history = new MallSearchHistory();
                    history.setUserId(userId);
                    history.setKeyword(keyword);
                    history.setSearchCount(1);
                    searchHistoryMapper.insert(history);
                }
            }
            // 全局热搜统计（userId=null 的汇总记录）
            LambdaQueryWrapper<MallSearchHistory> globalWrapper = new LambdaQueryWrapper<>();
            globalWrapper.isNull(MallSearchHistory::getUserId)
                         .eq(MallSearchHistory::getKeyword, keyword);
            MallSearchHistory globalRecord = searchHistoryMapper.selectOne(globalWrapper);
            if (globalRecord != null) {
                globalRecord.setSearchCount(globalRecord.getSearchCount() + 1);
                searchHistoryMapper.updateById(globalRecord);
            } else {
                MallSearchHistory globalHistory = new MallSearchHistory();
                globalHistory.setKeyword(keyword);
                globalHistory.setSearchCount(1);
                searchHistoryMapper.insert(globalHistory);
            }
        } catch (Exception e) {
            log.warn("保存搜索历史失败: keyword={}, error={}", keyword, e.getMessage());
        }
    }

    private ProductListVO convertToVO(Product product) {
        if (product == null) {
            return null;
        }
        ProductListVO vo = new ProductListVO();
        vo.setId(product.getId());
        vo.setProductCode(product.getProductCode());
        vo.setProductName(product.getProductName());
        vo.setSpecification(product.getProductSpec());
        vo.setUnit(product.getUnit());
        vo.setSalePrice(product.getSalePrice());
        vo.setImage(product.getProductImage());
        return vo;
    }
}
