package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.GuideStaff;
import com.platform.module.mall.mapper.GuideStaffMapper;
import com.platform.module.mall.mapper.GuideStaffOrderMapper;
import com.platform.module.mall.service.GuideStaffService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 导购员Service实现
 */
@Slf4j
@Service
public class GuideStaffServiceImpl extends ServiceImpl<GuideStaffMapper, GuideStaff> implements GuideStaffService {

    @Autowired
    private GuideStaffOrderMapper guideStaffOrderMapper;

    @Override
    public IPage<Map<String, Object>> pageWithStats(Long pageNum, Long pageSize, Long storeId, String name, Integer status) {
        Page<Map<String, Object>> page = new Page<>(pageNum, pageSize);
        return baseMapper.pageWithStats(page, storeId, name, status);
    }

    @Override
    public GuideStaff addStaff(GuideStaff staff) {
        // 手机号唯一性校验
        Long count = baseMapper.selectCount(new LambdaQueryWrapper<GuideStaff>()
                .eq(GuideStaff::getPhone, staff.getPhone()));
        if (count > 0) {
            throw new RuntimeException("该手机号已存在导购员账号");
        }
        if (staff.getStatus() == null) {
            staff.setStatus(1);
        }
        save(staff);
        return staff;
    }

    @Override
    public boolean updateStaff(GuideStaff staff) {
        if (staff.getId() == null) {
            throw new RuntimeException("导购员ID不能为空");
        }
        // 手机号唯一性校验（排除自身）
        if (staff.getPhone() != null) {
            Long count = baseMapper.selectCount(new LambdaQueryWrapper<GuideStaff>()
                    .eq(GuideStaff::getPhone, staff.getPhone())
                    .ne(GuideStaff::getId, staff.getId()));
            if (count > 0) {
                throw new RuntimeException("该手机号已被其他导购员使用");
            }
        }
        return updateById(staff);
    }

    @Override
    public boolean toggleStatus(Long id) {
        GuideStaff staff = getById(id);
        if (staff == null) {
            throw new RuntimeException("导购员不存在");
        }
        staff.setStatus(staff.getStatus() == 1 ? 0 : 1);
        return updateById(staff);
    }

    @Override
    public boolean removeStaff(Long id) {
        GuideStaff staff = getById(id);
        if (staff == null) {
            throw new RuntimeException("导购员不存在");
        }
        return removeById(id);
    }

    @Override
    public Map<String, Object> getStaffStats(Long staffId) {
        GuideStaff staff = getById(staffId);
        if (staff == null) {
            throw new RuntimeException("导购员不存在");
        }
        Map<String, Object> result = guideStaffOrderMapper.sumByStaffId(staffId);
        if (result == null) {
            result = new HashMap<>();
            result.put("staffId", staffId);
            result.put("staffName", staff.getName());
            result.put("totalOrders", 0);
            result.put("totalAmount", 0);
        }
        result.put("nickname", staff.getNickname());
        result.put("phone", staff.getPhone());
        // 今日/本周/本月维度
        Map<String, Object> today = guideStaffOrderMapper.sumToday(staffId);
        Map<String, Object> week = guideStaffOrderMapper.sumThisWeek(staffId);
        Map<String, Object> month = guideStaffOrderMapper.sumThisMonth(staffId);
        result.put("todayOrders", today != null ? today.get("todayOrders") : 0);
        result.put("todayAmount", today != null ? today.get("todayAmount") : 0);
        result.put("weekOrders", week != null ? week.get("weekOrders") : 0);
        result.put("weekAmount", week != null ? week.get("weekAmount") : 0);
        result.put("monthOrders", month != null ? month.get("monthOrders") : 0);
        result.put("monthAmount", month != null ? month.get("monthAmount") : 0);
        return result;
    }

    @Override
    public Map<String, Object> getStaffPerformance(Long staffId) {
        GuideStaff staff = getById(staffId);
        if (staff == null) {
            throw new RuntimeException("导购员不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("staffId", staffId);
        result.put("staffName", staff.getNickname() != null ? staff.getNickname() : staff.getName());
        result.put("storeName", staff.getStoreName());
        // 汇总数据
        Map<String, Object> total = guideStaffOrderMapper.sumByStaffId(staffId);
        Map<String, Object> today = guideStaffOrderMapper.sumToday(staffId);
        Map<String, Object> week = guideStaffOrderMapper.sumThisWeek(staffId);
        Map<String, Object> month = guideStaffOrderMapper.sumThisMonth(staffId);
        result.put("totalOrders", total != null ? total.get("totalOrders") : 0);
        result.put("totalAmount", total != null ? total.get("totalAmount") : 0);
        result.put("todayOrders", today != null ? today.get("todayOrders") : 0);
        result.put("todayAmount", today != null ? today.get("todayAmount") : 0);
        result.put("weekOrders", week != null ? week.get("weekOrders") : 0);
        result.put("weekAmount", week != null ? week.get("weekAmount") : 0);
        result.put("monthOrders", month != null ? month.get("monthOrders") : 0);
        result.put("monthAmount", month != null ? month.get("monthAmount") : 0);
        // 近6个月趋势
        result.put("monthlyTrend", guideStaffOrderMapper.monthlyTrend(staffId, 6));
        // 近8周趋势
        result.put("weeklyTrend", guideStaffOrderMapper.weeklyTrend(staffId, 8));
        // 商品销售排行TOP10
        result.put("productRank", guideStaffOrderMapper.productRank(staffId, 10));
        // 最近20条代客订单
        result.put("recentOrders", guideStaffOrderMapper.recentOrders(staffId, 20));
        return result;
    }

    @Override
    public List<Map<String, Object>> rankByStore(Long storeId) {
        return guideStaffOrderMapper.rankByStore(storeId);
    }

    @Override
    public Map<String, String> generateShareParams(Long staffId, Long productId) {
        GuideStaff staff = getById(staffId);
        if (staff == null) {
            throw new RuntimeException("导购员不存在");
        }
        if (staff.getStatus() != 1) {
            throw new RuntimeException("导购员账号已禁用");
        }
        String encodedName;
        try {
            encodedName = URLEncoder.encode(staff.getNickname() != null ? staff.getNickname() : staff.getName(),
                    StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            encodedName = staff.getName();
        }
        Map<String, String> params = new HashMap<>();
        params.put("path", "pages/order/proxy-checkout");
        params.put("query", "productId=" + productId + "&staffId=" + staffId + "&staffName=" + encodedName);
        // 完整小程序页面路径（用于后台展示）
        params.put("fullPath", "/pages/order/proxy-checkout?productId=" + productId
                + "&staffId=" + staffId + "&staffName=" + encodedName);
        params.put("staffName", staff.getNickname() != null ? staff.getNickname() : staff.getName());
        return params;
    }

    @Override
    public Map<String, Object> checkIdentityByOpenid(String openid) {
        if (openid == null || openid.isEmpty()) {
            return buildNotGuide();
        }
        GuideStaff staff = getOne(new LambdaQueryWrapper<GuideStaff>()
                .eq(GuideStaff::getOpenid, openid)
                .eq(GuideStaff::getStatus, 1));
        return buildIdentityResult(staff);
    }

    @Override
    public Map<String, Object> checkIdentityByPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return buildNotGuide();
        }
        GuideStaff staff = getOne(new LambdaQueryWrapper<GuideStaff>()
                .eq(GuideStaff::getPhone, phone)
                .eq(GuideStaff::getStatus, 1));
        return buildIdentityResult(staff);
    }

    private Map<String, Object> buildIdentityResult(GuideStaff staff) {
        Map<String, Object> result = new HashMap<>();
        if (staff == null) {
            result.put("isGuide", false);
            return result;
        }
        result.put("isGuide", true);
        result.put("staffId", staff.getId());
        result.put("staffName", staff.getNickname() != null ? staff.getNickname() : staff.getName());
        result.put("phone", staff.getPhone());
        result.put("storeId", staff.getStoreId());
        result.put("storeName", staff.getStoreName());
        return result;
    }

    private Map<String, Object> buildNotGuide() {
        Map<String, Object> result = new HashMap<>();
        result.put("isGuide", false);
        return result;
    }
}
