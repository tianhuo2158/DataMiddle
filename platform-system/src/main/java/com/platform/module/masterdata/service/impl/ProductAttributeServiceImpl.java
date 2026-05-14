package com.platform.module.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.masterdata.entity.ProductAttribute;
import com.platform.module.masterdata.entity.ProductAttributeValue;
import com.platform.module.masterdata.mapper.ProductAttributeMapper;
import com.platform.module.masterdata.mapper.ProductAttributeValueMapper;
import com.platform.module.masterdata.service.ProductAttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品属性 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class ProductAttributeServiceImpl extends ServiceImpl<ProductAttributeMapper, ProductAttribute>
        implements ProductAttributeService {

    private final ProductAttributeValueMapper attributeValueMapper;

    @Override
    public IPage<ProductAttribute> pageList(Page<ProductAttribute> page, String attrName, Long categoryId, Integer status) {
        LambdaQueryWrapper<ProductAttribute> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(attrName), ProductAttribute::getAttrName, attrName)
               .eq(categoryId != null, ProductAttribute::getCategoryId, categoryId)
               .eq(status != null, ProductAttribute::getStatus, status)
               .orderByAsc(ProductAttribute::getSortOrder);
        return this.page(page, wrapper);
    }

    @Override
    public List<ProductAttribute> listByCategoryId(Long categoryId) {
        return this.list(new LambdaQueryWrapper<ProductAttribute>()
                .eq(ProductAttribute::getCategoryId, categoryId)
                .eq(ProductAttribute::getStatus, 1)
                .orderByAsc(ProductAttribute::getSortOrder));
    }

    @Override
    public Long createAttribute(ProductAttribute attribute) {
        if (attribute.getSortOrder() == null) {
            attribute.setSortOrder(0);
        }
        if (attribute.getStatus() == null) {
            attribute.setStatus(1);
        }
        if (attribute.getIsRequired() == null) {
            attribute.setIsRequired(0);
        }
        if (attribute.getIsSearchable() == null) {
            attribute.setIsSearchable(0);
        }
        this.save(attribute);
        return attribute.getId();
    }

    @Override
    public boolean updateAttribute(ProductAttribute attribute) {
        return this.updateById(attribute);
    }

    @Override
    public boolean deleteAttribute(Long id) {
        // 删除属性同时删除属性值
        attributeValueMapper.delete(new LambdaQueryWrapper<ProductAttributeValue>()
                .eq(ProductAttributeValue::getAttributeId, id));
        return this.removeById(id);
    }

    @Override
    public List<ProductAttributeValue> listValuesByAttributeId(Long attributeId) {
        return attributeValueMapper.selectList(new LambdaQueryWrapper<ProductAttributeValue>()
                .eq(ProductAttributeValue::getAttributeId, attributeId)
                .eq(ProductAttributeValue::getStatus, 1)
                .orderByAsc(ProductAttributeValue::getSortOrder));
    }

    @Override
    public Long createAttributeValue(ProductAttributeValue value) {
        if (value.getSortOrder() == null) {
            value.setSortOrder(0);
        }
        if (value.getStatus() == null) {
            value.setStatus(1);
        }
        attributeValueMapper.insert(value);
        return value.getId();
    }

    @Override
    public boolean updateAttributeValue(ProductAttributeValue value) {
        return attributeValueMapper.updateById(value) > 0;
    }

    @Override
    public boolean deleteAttributeValue(Long id) {
        return attributeValueMapper.deleteById(id) > 0;
    }

    @Override
    public boolean batchCreateValues(Long attributeId, List<String> values) {
        if (values == null || values.isEmpty()) {
            return false;
        }
        List<ProductAttributeValue> list = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            ProductAttributeValue v = new ProductAttributeValue();
            v.setAttributeId(attributeId);
            v.setAttrValue(values.get(i));
            v.setSortOrder(i);
            v.setStatus(1);
            list.add(v);
        }
        for (ProductAttributeValue v : list) {
            attributeValueMapper.insert(v);
        }
        return true;
    }
}
