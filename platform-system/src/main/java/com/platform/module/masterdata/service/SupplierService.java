package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.dto.SupplierDTO;
import com.platform.module.masterdata.entity.Supplier;
import com.platform.module.masterdata.vo.SupplierVO;

/**
 * 供应商服务接口
 *
 * @author platform
 * @since 2026-01-02
 */
public interface SupplierService extends IService<Supplier> {

    /**
     * 分页查询供应商列表
     */
    IPage<SupplierVO> pageList(Page<Supplier> page, String supplierName, Integer supplierType, Integer status);

    /**
     * 根据ID查询供应商详情
     */
    SupplierVO getDetailById(Long id);

    /**
     * 创建供应商
     */
    Long createSupplier(SupplierDTO dto);

    /**
     * 更新供应商
     */
    boolean updateSupplier(SupplierDTO dto);

    /**
     * 删除供应商
     */
    boolean deleteSupplier(Long id);

    /**
     * 根据供应商编码查询
     */
    SupplierVO getBySupplierCode(String supplierCode);

    /**
     * 批量修改供应商状态
     */
    boolean batchUpdateStatus(java.util.List<Long> ids, Integer status);

    /**
     * 批量设置信用等级
     */
    boolean batchUpdateCreditRating(java.util.List<Long> ids, Integer creditRating);

    /**
     * 按类型统计供应商数量
     */
    java.util.Map<String, Long> countByType();

    /**
     * 按状态统计供应商数量
     */
    java.util.Map<String, Long> countByStatus();

    /**
     * 按信用等级统计供应商数量
     */
    java.util.Map<String, Long> countByCreditRating();

    /**
     * 按信用等级查询供应商
     */
    IPage<SupplierVO> queryByCreditRating(Page<Supplier> page, Integer creditRating);

    /**
     * 按类型查询供应商
     */
    IPage<SupplierVO> queryByType(Page<Supplier> page, Integer supplierType);

    /**
     * 导出供应商列表
     */
    void exportSuppliers(String supplierName, Integer supplierType, Integer status, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 下载导入模板
     */
    void downloadTemplate(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 批量导入供应商
     */
    String importSuppliers(org.springframework.web.multipart.MultipartFile file);
}
