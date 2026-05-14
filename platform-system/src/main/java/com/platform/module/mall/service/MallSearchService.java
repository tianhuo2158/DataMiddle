package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.module.mall.dto.ProductListVO;

import java.util.List;

/**
 * 商城搜索 Service 接口
 */
public interface MallSearchService {

    /**
     * 搜索商品（分页）
     *
     * @param keyword  关键词
     * @param current  当前页
     * @param size     每页大小
     * @param userId   用户ID（用于记录搜索历史，可为null）
     * @param sortBy   排序字段（price_asc / price_desc / new / default）
     * @param minPrice 最低价格（可为null）
     * @param maxPrice 最高价格（可为null）
     * @return 分页商品列表
     */
    IPage<ProductListVO> search(String keyword, Integer current, Integer size,
                                 Long userId, String sortBy,
                                 Double minPrice, Double maxPrice);

    /**
     * 获取用户搜索历史（最近N条）
     *
     * @param userId 用户ID
     * @param limit  条数
     * @return 搜索历史关键词列表
     */
    List<String> getSearchHistory(Long userId, int limit);

    /**
     * 删除用户搜索历史
     *
     * @param userId  用户ID
     * @param keyword 关键词（null 表示删除全部）
     */
    void deleteSearchHistory(Long userId, String keyword);

    /**
     * 获取热搜词（按搜索次数排序）
     *
     * @param limit 条数
     * @return 热搜词列表
     */
    List<String> getHotKeywords(int limit);

    /**
     * 获取搜索联想词（基于已有关键词前缀匹配）
     *
     * @param prefix 前缀
     * @param limit  条数
     * @return 联想词列表
     */
    List<String> getSuggest(String prefix, int limit);
}
