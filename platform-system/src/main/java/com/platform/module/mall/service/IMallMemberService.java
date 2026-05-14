package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.dto.MemberInfoVO;
import com.platform.module.mall.dto.MemberUpdateRequest;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallMemberAddress;
import com.platform.module.mall.entity.MallMemberPoints;

import java.util.List;

/**
 * 会员服务接口
 */
public interface IMallMemberService extends IService<MallMember> {
    
    /**
     * 获取会员信息
     * 
     * @param userId 用户ID
     * @return 会员信息
     */
    MemberInfoVO getMemberInfo(Long userId);
    
    /**
     * 更新会员信息
     * 
     * @param request 更新请求
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean updateMemberInfo(MemberUpdateRequest request, Long userId);
    
    /**
     * 获取会员积分余额
     * 
     * @param userId 用户ID
     * @return 可用积分
     */
    Integer getAvailablePoints(Long userId);
    
    /**
     * 查询积分明细（分页）
     * 
     * @param page 分页对象
     * @param userId 用户ID
     * @return 积分明细列表
     */
    Page<MallMemberPoints> getPointsHistory(Page<MallMemberPoints> page, Long userId);
    
    /**
     * 增加积分
     * 
     * @param userId 用户ID
     * @param points 积分数
     * @param reason 原因
     * @param sourceType 来源类型
     * @param sourceId 来源ID
     * @return 是否成功
     */
    boolean addPoints(Long userId, Integer points, String reason, String sourceType, Long sourceId);
    
    /**
     * 扣减积分
     * 
     * @param userId 用户ID
     * @param points 积分数
     * @param reason 原因
     * @param sourceType 来源类型
     * @param sourceId 来源ID
     * @return 是否成功
     */
    boolean deductPoints(Long userId, Integer points, String reason, String sourceType, Long sourceId);
    
    // ==================== 收货地址管理 ====================
    
    /**
     * 获取收货地址列表
     * 
     * @param userId 用户ID
     * @return 地址列表
     */
    List<MallMemberAddress> getAddressList(Long userId);
    
    /**
     * 获取默认收货地址
     * 
     * @param userId 用户ID
     * @return 默认地址
     */
    MallMemberAddress getDefaultAddress(Long userId);
    
    /**
     * 添加收货地址
     * 
     * @param address 地址信息
     * @param userId 用户ID
     * @return 地址ID
     */
    Long addAddress(MallMemberAddress address, Long userId);
    
    /**
     * 更新收货地址
     * 
     * @param address 地址信息
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean updateAddress(MallMemberAddress address, Long userId);
    
    /**
     * 删除收货地址
     * 
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteAddress(Long addressId, Long userId);
    
    /**
     * 设置默认地址
     * 
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean setDefaultAddress(Long addressId, Long userId);
}
