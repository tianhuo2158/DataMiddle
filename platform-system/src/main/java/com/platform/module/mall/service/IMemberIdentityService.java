package com.platform.module.mall.service;

import com.platform.module.mall.entity.MemberIdentity;
import com.platform.module.mall.entity.MemberIdentityMergeLog;

import java.util.List;
import java.util.Map;

/**
 * 统一身份识别 Service
 * OneID: 跨渠道（手机/微信/支付宝/POS会员卡/设备指纹）识别同一会员
 */
public interface IMemberIdentityService {

    /**
     * 多标识查询/识别会员ID（优先级：phone > unionId > openId > cardNo > deviceId）
     */
    Long identify(String phone, String openId, String unionId, String cardNo, String deviceId);

    /**
     * 绑定新标识到会员
     */
    void bind(Long memberId, String identityType, String identityValue, String channel);

    /**
     * 解绑标识
     */
    void unbind(Long memberId, String identityType);

    /**
     * 合并两个会员（将sourceMemberId的标识合并到targetMemberId）
     */
    void merge(Long sourceMemberId, Long targetMemberId, String reason, String operator);

    /**
     * 查询会员的所有标识
     */
    List<MemberIdentity> getIdentities(Long memberId);

    /**
     * 按手机号查会员ID
     */
    Long findByPhone(String phone);

    /**
     * 按微信openId查会员ID
     */
    Long findByOpenId(String openId);

    /**
     * 按微信unionId查会员ID
     */
    Long findByUnionId(String unionId);

    /**
     * 按会员卡号查会员ID
     */
    Long findByCardNo(String cardNo);

    /**
     * 后台分页查询（按memberId或identityValue）
     */
    List<MemberIdentity> adminQuery(Long memberId, String identityValue, int page, int size);

    /**
     * 查询合并日志
     */
    List<MemberIdentityMergeLog> getMergeLogs(Long memberId, int page, int size);

    /**
     * 渠道分布统计（按source_channel分组）
     */
    List<Map<String, Object>> getChannelStats();

    /**
     * 标识类型分布统计（按identity_type分组）
     */
    List<Map<String, Object>> getTypeStats();

    /**
     * 从 mall_user 表批量导入身份标识
     */
    Map<String, Object> batchImportFromMallUser();
}
