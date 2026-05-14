package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.entity.ProductAttribute;
import com.platform.module.masterdata.entity.ProductAttributeValue;

import java.util.List;

/**
 * 商品属性 Service 接口
 */
public interface ProductAttributeService extends IService<ProductAttribute> {

    /**
     * 分页查询属性
     */
    IPage<ProductAttribute> pageList(Page<ProductAttribute> page, String attrName, Long categoryId, Integer status);

    /**
     * 根据分类查询属性列表
     */
    List<ProductAttribute> listByCategoryId(Long categoryId);

    /**
     * 创建属性
     */
    Long createAttribute(ProductAttribute attribute);

    /**
     * 更新属性
     */
    boolean updateAttribute(ProductAttribute attribute);

    /**
     * 删除属性
     */
    boolean deleteAttribute(Long id);

    // ===== 属性值相关 =====

    /**
     * 查询属性的所有值
     */
    List<ProductAttributeValue> listValuesByAttributeId(Long attributeId);

    /**
     * 新增属性值
     */
    Long createAttributeValue(ProductAttributeValue value);

    /**
     * 更新属性值
     */
    boolean updateAttributeValue(ProductAttributeValue value);

    /**
     * 删除属性值
     */
    boolean deleteAttributeValue(Long id);

    /**
     * 批量新增属性值
     */
    boolean batchCreateValues(Long attributeId, List<String> values);
}
