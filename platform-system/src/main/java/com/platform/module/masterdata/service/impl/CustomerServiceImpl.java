package com.platform.module.masterdata.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.masterdata.dto.CustomerDTO;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.mapper.CustomerMapper;
import com.platform.module.masterdata.service.CustomerService;
import com.platform.module.masterdata.vo.CustomerVO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 客户服务实现类
 *
 * @author platform
 * @since 2026-01-02
 */
@Slf4j
@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    // 客户类型映射
    private static final Map<Integer, String> CUSTOMER_TYPE_MAP = new HashMap<>();
    // 状态映射
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();

    static {
        CUSTOMER_TYPE_MAP.put(1, "线下门店");
        CUSTOMER_TYPE_MAP.put(2, "线上客户");
        CUSTOMER_TYPE_MAP.put(3, "经销商");
        CUSTOMER_TYPE_MAP.put(4, "其他");

        STATUS_MAP.put(0, "停用");
        STATUS_MAP.put(1, "启用");
    }

    @Override
    public IPage<CustomerVO> pageList(Page<Customer> page, String customerName, Integer customerType, Integer status) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(customerName), Customer::getCustomerName, customerName)
                .eq(customerType != null, Customer::getCustomerType, customerType)
                .eq(status != null, Customer::getStatus, status)
                .orderByDesc(Customer::getCreateTime);

        IPage<Customer> customerPage = this.page(page, wrapper);
        return customerPage.convert(this::convertToVO);
    }

    @Override
    public CustomerVO getDetailById(Long id) {
        Customer customer = this.getById(id);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        return convertToVO(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCustomer(CustomerDTO dto) {
        // 校验客户编码是否已存在
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Customer::getCustomerCode, dto.getCustomerCode());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("客户编码已存在");
        }

        // 转换并保存
        Customer customer = BeanUtil.copyProperties(dto, Customer.class);
        customer.setStatus(1); // 默认启用
        customer.setSyncToWdt(0);
        customer.setSyncToWms(0);

        boolean success = this.save(customer);
        if (!success) {
            throw new BusinessException("创建客户失败");
        }

        log.info("创建客户成功, 客户ID: {}, 客户编码: {}", customer.getId(), customer.getCustomerCode());
        return customer.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCustomer(CustomerDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("客户ID不能为空");
        }

        // 校验客户是否存在
        Customer existCustomer = this.getById(dto.getId());
        if (existCustomer == null) {
            throw new BusinessException("客户不存在");
        }

        // 如果修改了客户编码,校验新编码是否已存在
        if (!existCustomer.getCustomerCode().equals(dto.getCustomerCode())) {
            LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Customer::getCustomerCode, dto.getCustomerCode())
                    .ne(Customer::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("客户编码已存在");
            }
        }

        // 更新
        Customer customer = BeanUtil.copyProperties(dto, Customer.class);

        boolean success = this.updateById(customer);
        if (success) {
            log.info("更新客户成功, 客户ID: {}, 客户编码: {}", customer.getId(), customer.getCustomerCode());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCustomer(Long id) {
        Customer customer = this.getById(id);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }

        // 这里可以添加业务校验,如:是否有订单等

        boolean success = this.removeById(id);
        if (success) {
            log.info("删除客户成功, 客户ID: {}, 客户编码: {}", id, customer.getCustomerCode());
        }
        return success;
    }

    @Override
    public CustomerVO getByCustomerCode(String customerCode) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Customer::getCustomerCode, customerCode);
        Customer customer = this.getOne(wrapper);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        return convertToVO(customer);
    }

    /**
     * 转换为VO
     */
    private CustomerVO convertToVO(Customer customer) {
        CustomerVO vo = BeanUtil.copyProperties(customer, CustomerVO.class);
        // 设置类型名称
        vo.setCustomerTypeName(CUSTOMER_TYPE_MAP.get(customer.getCustomerType()));
        // 设置状态名称
        vo.setStatusName(STATUS_MAP.get(customer.getStatus()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("客户ID列表不能为空");
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不正确");
        }

        LambdaUpdateWrapper<Customer> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Customer::getId, ids).set(Customer::getStatus, status);
        boolean success = this.update(null, wrapper);
        if (success) {
            log.info("批量修改客户状态成功, 客户数量: {}, 状态: {}", ids.size(), status);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateType(List<Long> ids, Integer customerType) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("客户ID列表不能为空");
        }
        if (customerType == null) {
            throw new BusinessException("客户类型不能为空");
        }

        LambdaUpdateWrapper<Customer> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Customer::getId, ids).set(Customer::getCustomerType, customerType);
        boolean success = this.update(null, wrapper);
        if (success) {
            log.info("批量设置客户类型成功, 客户数量: {}, 类型: {}", ids.size(), customerType);
        }
        return success;
    }

    @Override
    public Map<String, Long> countByType() {
        List<Customer> customers = this.list();
        Map<String, Long> result = new HashMap<>();
        for (Map.Entry<Integer, String> entry : CUSTOMER_TYPE_MAP.entrySet()) {
            long count = customers.stream().filter(c -> entry.getKey().equals(c.getCustomerType())).count();
            if (count > 0) {
                result.put(entry.getValue(), count);
            }
        }
        return result;
    }

    @Override
    public Map<String, Long> countByStatus() {
        List<Customer> customers = this.list();
        Map<String, Long> result = new HashMap<>();
        result.put("启用", customers.stream().filter(c -> c.getStatus() == 1).count());
        result.put("停用", customers.stream().filter(c -> c.getStatus() == 0).count());
        return result;
    }

    @Override
    public Map<String, Long> countByRegion() {
        List<Customer> customers = this.list();
        return customers.stream()
                .collect(Collectors.groupingBy(
                        c -> StrUtil.isBlank(c.getProvince()) ? "未知" : c.getProvince(),
                        Collectors.counting()
                ));
    }

    @Override
    public IPage<CustomerVO> queryByCreditLimit(Page<Customer> page, BigDecimal minCredit, BigDecimal maxCredit) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(minCredit != null, Customer::getCreditLimit, minCredit)
                .le(maxCredit != null, Customer::getCreditLimit, maxCredit)
                .orderByDesc(Customer::getCreateTime);

        IPage<Customer> customerPage = this.page(page, wrapper);
        return customerPage.convert(this::convertToVO);
    }

    @Override
    public IPage<CustomerVO> queryByRegion(Page<Customer> page, String province, String city) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(province), Customer::getProvince, province)
                .eq(StrUtil.isNotBlank(city), Customer::getCity, city)
                .orderByDesc(Customer::getCreateTime);

        IPage<Customer> customerPage = this.page(page, wrapper);
        return customerPage.convert(this::convertToVO);
    }

    @Override
    public void exportCustomers(String customerName, Integer customerType, Integer status, HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(customerName), Customer::getCustomerName, customerName)
                .eq(customerType != null, Customer::getCustomerType, customerType)
                .eq(status != null, Customer::getStatus, status)
                .orderByDesc(Customer::getCreateTime);

        List<Customer> customers = this.list(wrapper);
        List<CustomerVO> voList = customers.stream().map(this::convertToVO).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("客户列表_" + System.currentTimeMillis(), StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        try (ServletOutputStream out = response.getOutputStream();
             ExcelWriter writer = ExcelUtil.getWriter(true)) {
            
            writer.addHeaderAlias("customerCode", "客户编码");
            writer.addHeaderAlias("customerName", "客户名称");
            writer.addHeaderAlias("customerTypeName", "客户类型");
            writer.addHeaderAlias("contactPerson", "联系人");
            writer.addHeaderAlias("contactPhone", "联系电话");
            writer.addHeaderAlias("contactAddress", "联系地址");
            writer.addHeaderAlias("province", "省份");
            writer.addHeaderAlias("city", "城市");
            writer.addHeaderAlias("creditLimit", "信用额度");
            writer.addHeaderAlias("statusName", "状态");

            writer.write(voList, true);
            writer.flush(out);
        }

        log.info("导出客户列表成功, 客户数量: {}", voList.size());
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("客户导入模板", StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        try (ServletOutputStream out = response.getOutputStream();
             ExcelWriter writer = ExcelUtil.getWriter(true)) {
            
            writer.addHeaderAlias("customerCode", "客户编码*");
            writer.addHeaderAlias("customerName", "客户名称*");
            writer.addHeaderAlias("customerType", "客户类型(1-线下门店 2-线上客户 3-经销商 4-其他)");
            writer.addHeaderAlias("contactPerson", "联系人");
            writer.addHeaderAlias("contactPhone", "联系电话");
            writer.addHeaderAlias("contactAddress", "联系地址");
            writer.addHeaderAlias("province", "省份");
            writer.addHeaderAlias("city", "城市");
            writer.addHeaderAlias("district", "区县");
            writer.addHeaderAlias("creditLimit", "信用额度");

            List<Map<String, Object>> rows = new ArrayList<>();
            Map<String, Object> row = new HashMap<>();
            row.put("customerCode", "CUST001");
            row.put("customerName", "Test Customer A");
            row.put("customerType", "1");
            row.put("contactPerson", "Zhang San");
            row.put("contactPhone", "13800138000");
            row.put("contactAddress", "123 Test Street");
            row.put("province", "Guangdong");
            row.put("city", "Shenzhen");
            row.put("district", "Nanshan");
            row.put("creditLimit", "100000.00");
            rows.add(row);

            writer.write(rows, true);
            writer.flush(out);
        }

        log.info("下载客户导入模板");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importCustomers(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        try {
            ExcelReader reader = ExcelUtil.getReader(file.getInputStream());
            
            reader.addHeaderAlias("客户编码*", "customerCode");
            reader.addHeaderAlias("客户名称*", "customerName");
            reader.addHeaderAlias("客户类型(1-线下门店 2-线上客户 3-经销商 4-其他)", "customerType");
            reader.addHeaderAlias("联系人", "contactPerson");
            reader.addHeaderAlias("联系电话", "contactPhone");
            reader.addHeaderAlias("联系地址", "contactAddress");
            reader.addHeaderAlias("省份", "province");
            reader.addHeaderAlias("城市", "city");
            reader.addHeaderAlias("区县", "district");
            reader.addHeaderAlias("信用额度", "creditLimit");

            List<CustomerDTO> dtoList = reader.readAll(CustomerDTO.class);
            
            if (dtoList.isEmpty()) {
                throw new BusinessException("文件中没有数据");
            }

            int successCount = 0;
            int failCount = 0;
            StringBuilder errorMsg = new StringBuilder();

            for (CustomerDTO dto : dtoList) {
                try {
                    if (StrUtil.isBlank(dto.getCustomerCode()) || StrUtil.isBlank(dto.getCustomerName())) {
                        failCount++;
                        errorMsg.append("客户编码或名称为空; ");
                        continue;
                    }

                    LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(Customer::getCustomerCode, dto.getCustomerCode());
                    if (this.count(wrapper) > 0) {
                        failCount++;
                        errorMsg.append(dto.getCustomerCode()).append("已存在; ");
                        continue;
                    }

                    Customer customer = BeanUtil.copyProperties(dto, Customer.class);
                    customer.setStatus(1);
                    customer.setSyncToWdt(0);
                    customer.setSyncToWms(0);
                    this.save(customer);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    errorMsg.append(dto.getCustomerCode()).append("导入失败: ").append(e.getMessage()).append("; ");
                }
            }

            String result = String.format("导入完成! 成功: %d条, 失败: %d条", successCount, failCount);
            if (failCount > 0) {
                result += ". 失败原因: " + errorMsg.toString();
            }

            log.info("批量导入客户, 成功: {}, 失败: {}", successCount, failCount);
            return result;

        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            throw new BusinessException("读取Excel文件失败: " + e.getMessage());
        }
    }
}
