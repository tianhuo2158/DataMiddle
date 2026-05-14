package com.platform.module.distributor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.distributor.entity.DistDistributor;
import com.platform.module.distributor.mapper.DistDistributorMapper;
import com.platform.module.distributor.service.IDistDistributorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DistDistributorServiceImpl implements IDistDistributorService {

    private final DistDistributorMapper distributorMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public IPage<DistDistributor> page(int pageNum, int pageSize,
                                       String distributorName, Integer distributorType,
                                       String city, Integer status) {
        LambdaQueryWrapper<DistDistributor> wrapper = new LambdaQueryWrapper<DistDistributor>()
                .like(StringUtils.hasText(distributorName), DistDistributor::getDistributorName, distributorName)
                .eq(distributorType != null, DistDistributor::getDistributorType, distributorType)
                .like(StringUtils.hasText(city), DistDistributor::getCity, city)
                .eq(status != null, DistDistributor::getStatus, status)
                .orderByDesc(DistDistributor::getCreateTime);
        return distributorMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public List<DistDistributor> listAll(Integer status) {
        LambdaQueryWrapper<DistDistributor> wrapper = new LambdaQueryWrapper<DistDistributor>()
                .eq(status != null, DistDistributor::getStatus, status)
                .orderByAsc(DistDistributor::getDistributorCode);
        return distributorMapper.selectList(wrapper);
    }

    @Override
    public DistDistributor getById(Long id) {
        return distributorMapper.selectById(id);
    }

    @Override
    public DistDistributor getByCode(String distributorCode) {
        return distributorMapper.selectOne(
                new LambdaQueryWrapper<DistDistributor>()
                        .eq(DistDistributor::getDistributorCode, distributorCode));
    }

    @Override
    public void create(DistDistributor distributor) {
        // 检查编码唯一性
        Long count = distributorMapper.selectCount(
                new LambdaQueryWrapper<DistDistributor>()
                        .eq(DistDistributor::getDistributorCode, distributor.getDistributorCode()));
        if (count != null && count > 0) {
            throw new RuntimeException("分销商编码已存在: " + distributor.getDistributorCode());
        }
        // 加密密码
        if (StringUtils.hasText(distributor.getPassword())) {
            distributor.setPassword(passwordEncoder.encode(distributor.getPassword()));
        }
        // 初始化可用额度
        if (distributor.getCreditLimit() != null && distributor.getAvailableCredit() == null) {
            distributor.setAvailableCredit(distributor.getCreditLimit());
        }
        distributorMapper.insert(distributor);
    }

    @Override
    public void update(DistDistributor distributor) {
        DistDistributor existing = distributorMapper.selectById(distributor.getId());
        if (existing == null) {
            throw new RuntimeException("分销商不存在");
        }
        // 密码字段不通过此接口更新
        distributor.setPassword(null);
        distributorMapper.updateById(distributor);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        DistDistributor distributor = new DistDistributor();
        distributor.setId(id);
        distributor.setStatus(status);
        distributorMapper.updateById(distributor);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        DistDistributor distributor = new DistDistributor();
        distributor.setId(id);
        distributor.setPassword(passwordEncoder.encode(newPassword));
        distributorMapper.updateById(distributor);
    }

    @Override
    public DistDistributor login(String username, String password) {
        DistDistributor distributor = distributorMapper.selectOne(
                new LambdaQueryWrapper<DistDistributor>()
                        .eq(DistDistributor::getUsername, username)
                        .eq(DistDistributor::getStatus, 1));
        if (distributor == null) {
            throw new RuntimeException("账号不存在或已停用");
        }
        if (!passwordEncoder.matches(password, distributor.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 更新最后登录时间
        DistDistributor update = new DistDistributor();
        update.setId(distributor.getId());
        update.setLastLoginTime(LocalDateTime.now());
        distributorMapper.updateById(update);

        distributor.setPassword(null);
        return distributor;
    }
}
