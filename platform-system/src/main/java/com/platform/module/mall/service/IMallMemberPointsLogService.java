package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MallMemberPointsLog;

import java.util.List;

/**
 * Member Points Log Service
 */
public interface IMallMemberPointsLogService {
    
    /**
     * Add points (Order reward)
     */
    boolean addPoints(Long memberId, String orderNo, Integer points, String reason);
    
    /**
     * Deduct points (Exchange, Refund)
     */
    boolean deductPoints(Long memberId, String orderNo, Integer points, String changeType, String reason);
    
    /**
     * Manual adjustment (Admin operation)
     */
    boolean manualAdjust(Long memberId, Integer pointsChange, Long operatorId, String operatorName, String reason);
    
    /**
     * Query member points log
     */
    Page<MallMemberPointsLog> getByMemberId(Long memberId, Integer pageNum, Integer pageSize);
    
    /**
     * Query by order
     */
    List<MallMemberPointsLog> getByOrderNo(String orderNo);
    
    /**
     * Get total points (for statistics)
     */
    Integer getTotalPointsByMember(Long memberId);
}
