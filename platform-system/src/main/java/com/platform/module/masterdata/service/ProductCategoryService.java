package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.entity.ProductCategory;

import java.util.List;
import java.util.Map;

/**
 * 商品分类 Service 接口
 */
public interface ProductCategoryService extends IService<ProductCategory> {

    /**
     * 分页查询
     */
    IPage<ProductCategory> pageList(Page<ProductCategory> page, String categoryName, Integer status, Long parentId);

    /**
     * 查询树形结构
     */
    List<ProductCategory> listTree();

    /**
     * 根据父ID查询子分类
     */
    List<ProductCategory> listByParentId(Long parentId);

    /**
     * 创建分类
     */
    Long createCategory(ProductCategory category);

    /**
     * 更新分类
     */
    boolean updateCategory(ProductCategory category);

    /**
     * 删除分类（检查是否有子分类和商品）
     */
    boolean deleteCategory(Long id);

    /**
     * 批量启用/禁用
     */
    boolean batchUpdateStatus(List<Long> ids, Integer status);

    /**
     * 从云牧联ERP生产库（tb_SPJCB）导入商品分类
     * sCPLB → 一级分类（大类）, sCPFL → 二级分类（小类）
     *
     * @param rows 从生产库读取的tb_SPJCB数据行（含sCPLB/sCPFL/sCPMC字段）
     * @return 导入结果统计：new=新增, skip=跳过(已存在), total=处理总数
     */
    Map<String, Integer> importFromProduction(List<Map<String, Object>> rows);
}
