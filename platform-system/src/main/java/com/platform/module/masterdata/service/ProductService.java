package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.dto.ProductDTO;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.vo.ProductVO;

/**
 * 商品服务接口
 *
 * @author platform
 * @since 2026-01-02
 */
public interface ProductService extends IService<Product> {

    /**
     * 分页查询商品列表
     */
    IPage<ProductVO> pageList(Page<Product> page, String productName, String productType, Integer status);

    /**
     * 根据ID查询商品详情
     */
    ProductVO getDetailById(Long id);

    /**
     * 创建商品
     */
    Long createProduct(ProductDTO dto);

    /**
     * 更新商品
     */
    boolean updateProduct(ProductDTO dto);

    /**
     * 删除商品
     */
    boolean deleteProduct(Long id);

    /**
     * 根据商品编码查询
     */
    ProductVO getByProductCode(String productCode);

    /**
     * 批量修改商品状态
     */
    boolean batchUpdateStatus(java.util.List<Long> ids, Integer status);

    /**
     * 批量设置商品分类
     */
    boolean batchUpdateCategory(java.util.List<Long> ids, String category);

    /**
     * 按分类统计商品数量
     */
    java.util.Map<String, Long> countByCategory();

    /**
     * 按类型统计商品数量
     */
    java.util.Map<String, Long> countByType();

    /**
     * 获取商品状态统计
     */
    java.util.Map<String, Long> countByStatus();

    /**
     * 按价格区间查询商品
     */
    IPage<ProductVO> queryByPriceRange(Page<Product> page, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice);

    /**
     * 按法人主体查询商品
     */
    IPage<ProductVO> queryByLegalEntity(Page<Product> page, Long legalEntityId);

    /**
     * 导出商品列表
     */
    void exportProducts(String productName, String productType, Integer status, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 下载导入模板
     */
    void downloadTemplate(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 批量导入商品
     */
    String importProducts(org.springframework.web.multipart.MultipartFile file);

    /**
     * 从云牧联ERP生产库（tb_SPJCB）导入商品主数据
     * <p>
     * 映射规则：
     *   sCPBM → productCode（唯一键，去重）
     *   sCPMC → productName
     *   sCPSX → productType（01=成品, 02=原料, 03=耗材）
     *   sGG   → productSpec
     *   sJLDW → unit
     *   fJHSJ → purchasePrice
     *   iSYBZ → status（0停用/1启用）
     *   sCPFL → category（分类编码）
     *
     * @param rows          从生产库读取的tb_SPJCB数据行
     * @param categoryCodeMap 分类编码→本地分类ID的映射
     * @param productCodeToId 输出参数：将本次导入的 productCode→id 填充进去（供BOM使用）
     * @return 导入结果统计
     */
    java.util.Map<String, Integer> importFromProduction(
            java.util.List<java.util.Map<String, Object>> rows,
            java.util.Map<String, Long> categoryCodeMap,
            java.util.Map<String, Long> productCodeToId);
}
