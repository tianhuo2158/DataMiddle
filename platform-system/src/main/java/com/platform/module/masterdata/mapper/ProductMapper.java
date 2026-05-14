package com.platform.module.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.masterdata.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品数据访问层
 *
 * @author platform
 * @since 2026-01-02
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    // 继承 BaseMapper 即可获得 CRUD 方法
    // 可以在这里添加自定义的SQL方法
}
