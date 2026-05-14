package com.platform.module.mall.service;

import com.platform.module.mall.entity.MallMemberSign;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Member Sign Service
 */
public interface IMallMemberSignService {
    
    /**
     * Sign in today
     */
    Map<String, Object> signIn(Long memberId);
    
    /**
     * Check if signed today
     */
    boolean hasSignedToday(Long memberId);
    
    /**
     * Get continuous sign days
     */
    int getContinuousDays(Long memberId);
    
    /**
     * Get member sign records (for calendar display)
     */
    List<MallMemberSign> getSignRecords(Long memberId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get total sign days this month
     */
    int getMonthSignDays(Long memberId, int year, int month);
}
