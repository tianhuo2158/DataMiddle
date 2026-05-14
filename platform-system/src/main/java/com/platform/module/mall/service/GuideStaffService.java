package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.GuideStaff;

import java.util.List;
import java.util.Map;

/**
 * 导购员Service接口
 */
public interface GuideStaffService extends IService<GuideStaff> {

    /** 分页查询（含业绩统计） */
    IPage<Map<String, Object>> pageWithStats(Long pageNum, Long pageSize, Long storeId, String name, Integer status);

    /** 新增导购员 */
    GuideStaff addStaff(GuideStaff staff);

    /** 修改导购员信息 */
    boolean updateStaff(GuideStaff staff);

    /** 启用/禁用 */
    boolean toggleStatus(Long id);

    /** 删除导购员 */
    boolean removeStaff(Long id);

    /** 业绩汇总（按人） */
    Map<String, Object> getStaffStats(Long staffId);

    /** 门店业绩排行 */
    List<Map<String, Object>> rankByStore(Long storeId);

    /** 生成分享链接参数（staffId + staffName编码） */
    Map<String, String> generateShareParams(Long staffId, Long productId);

    /** 根据openid识别是否为导购员，并返回身份信息 */
    Map<String, Object> checkIdentityByOpenid(String openid);

    /** 根据phone识别是否为导购员，并返回身份信息 */
    Map<String, Object> checkIdentityByPhone(String phone);

    /** 获取导购员详细业绩（趋势+商品排行+近期订单） */
    Map<String, Object> getStaffPerformance(Long staffId);
}
