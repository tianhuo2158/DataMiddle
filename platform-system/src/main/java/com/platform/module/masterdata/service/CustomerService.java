package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.dto.CustomerDTO;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.vo.CustomerVO;

/**
 * 客户服务接口
 *
 * @author platform
 * @since 2026-01-02
 */
public interface CustomerService extends IService<Customer> {

    /**
     * 分页查询客户列表
     */
    IPage<CustomerVO> pageList(Page<Customer> page, String customerName, Integer customerType, Integer status);

    /**
     * 根据ID查询客户详情
     */
    CustomerVO getDetailById(Long id);

    /**
     * 创建客户
     */
    Long createCustomer(CustomerDTO dto);

    /**
     * 更新客户
     */
    boolean updateCustomer(CustomerDTO dto);

    /**
     * 删除客户
     */
    boolean deleteCustomer(Long id);

    /**
     * 根据客户编码查询
     */
    CustomerVO getByCustomerCode(String customerCode);

    /**
     * 批量修改客户状态
     */
    boolean batchUpdateStatus(java.util.List<Long> ids, Integer status);

    /**
     * 批量设置客户类型
     */
    boolean batchUpdateType(java.util.List<Long> ids, Integer customerType);

    /**
     * 按类型统计客户数量
     */
    java.util.Map<String, Long> countByType();

    /**
     * 按状态统计客户数量
     */
    java.util.Map<String, Long> countByStatus();

    /**
     * 按地区统计客户数量
     */
    java.util.Map<String, Long> countByRegion();

    /**
     * 按信用额度区间查询客户
     */
    IPage<CustomerVO> queryByCreditLimit(Page<Customer> page, java.math.BigDecimal minCredit, java.math.BigDecimal maxCredit);

    /**
     * 按地区查询客户
     */
    IPage<CustomerVO> queryByRegion(Page<Customer> page, String province, String city);

    /**
     * 导出客户列表
     */
    void exportCustomers(String customerName, Integer customerType, Integer status, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 下载导入模板
     */
    void downloadTemplate(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 批量导入客户
     */
    String importCustomers(org.springframework.web.multipart.MultipartFile file);
}
