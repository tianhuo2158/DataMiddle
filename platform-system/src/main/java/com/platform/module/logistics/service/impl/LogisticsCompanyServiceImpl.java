package com.platform.module.logistics.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.logistics.entity.LogisticsCompany;
import com.platform.module.logistics.mapper.LogisticsCompanyMapper;
import com.platform.module.logistics.service.ILogisticsCompanyService;
import com.platform.module.logistics.vo.LogisticsCompanyVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 物流公司服务实现
 *
 * @author system
 * @since 2026-01-26
 */
@Service
@RequiredArgsConstructor
public class LogisticsCompanyServiceImpl extends ServiceImpl<LogisticsCompanyMapper, LogisticsCompany>
        implements ILogisticsCompanyService {

    @Override
    public List<LogisticsCompanyVO> getEnabledCompanies() {
        LambdaQueryWrapper<LogisticsCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogisticsCompany::getIsEnabled, 1)
                .orderByAsc(LogisticsCompany::getSortOrder);

        List<LogisticsCompany> list = list(wrapper);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<LogisticsCompanyVO> page(Integer current, Integer size, String companyName) {
        Page<LogisticsCompany> page = new Page<>(current, size);
        LambdaQueryWrapper<LogisticsCompany> wrapper = new LambdaQueryWrapper<>();
        
        if (companyName != null && !companyName.isEmpty()) {
            wrapper.like(LogisticsCompany::getCompanyName, companyName);
        }
        
        wrapper.orderByAsc(LogisticsCompany::getSortOrder);
        page(page, wrapper);

        Page<LogisticsCompanyVO> voPage = new Page<>(current, size, page.getTotal());
        List<LogisticsCompanyVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    public LogisticsCompanyVO getDetailById(Long id) {
        LogisticsCompany company = getById(id);
        return convertToVO(company);
    }

    @Override
    public LogisticsCompany getByCode(String companyCode) {
        LambdaQueryWrapper<LogisticsCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogisticsCompany::getCompanyCode, companyCode);
        return getOne(wrapper);
    }

    /**
     * 转换为VO
     */
    private LogisticsCompanyVO convertToVO(LogisticsCompany company) {
        LogisticsCompanyVO vo = new LogisticsCompanyVO();
        BeanUtil.copyProperties(company, vo);
        return vo;
    }
}
