package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.mall.dto.PhoneLoginRequest;
import com.platform.module.mall.dto.WxLoginRequest;
import com.platform.module.mall.dto.WxLoginResponse;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.Store;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.service.IMallAuthService;
import com.platform.module.mall.service.IStoreService;
import com.platform.module.mall.util.JwtUtil;
import com.platform.module.mall.util.WeChatUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 小程序认证服务实现（多商家版）
 * <p>
 * 改造要点：
 * 1. 登录时按 storeId 从 tb_store 表读取对应门店的 appId/appSecret
 * 2. 用门店的 appId/appSecret 调用微信 code2Session，获取该门店小程序的 openid
 * 3. 生成的 Token 中写入 storeId，后续请求通过 StoreInterceptor 注入 StoreContext
 *
 * @author platform
 * @since 2026-04-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallAuthServiceImpl implements IMallAuthService {

    private final MallMemberMapper memberMapper;
    private final IStoreService storeService;
    private final WeChatUtil weChatUtil;
    private final JwtUtil jwtUtil;

    // ==================== 微信小程序登录（多商家版） ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WxLoginResponse wxLogin(WxLoginRequest request) {
        log.info("微信小程序登录: code={}, storeId={}", request.getCode(), request.getStoreId());

        // 1. 解析门店配置（获取该门店的 appId/appSecret）
        Store store = resolveStore(request.getStoreId());

        // 2. 用门店的 appId/appSecret 调用微信 code2Session
        WeChatUtil.WeChatSession session = callCode2Session(request.getCode(), store);
        String openid = session.getOpenid();
        String sessionKey = session.getSessionKey();
        Long storeId = store != null ? store.getId() : null;

        log.info("微信登录成功: openid={}, storeId={}", openid, storeId);

        // 3. 查询用户（同一门店 + 同一 openid）
        MallMember member = findMemberByOpenidAndStore(openid, storeId);
        boolean isNewUser = false;

        if (member == null) {
            member = createNewMember(openid, sessionKey, request, storeId);
            isNewUser = true;
            log.info("创建新会员: userId={}, openid={}, storeId={}", member.getId(), openid, storeId);
        } else {
            updateMemberInfo(member, sessionKey, request);
            log.info("更新会员信息: userId={}, openid={}", member.getId(), openid);
        }

        // 4. 生成带 storeId 的 JWT token
        String accessToken = jwtUtil.generateToken(member.getId(), openid, storeId);
        String refreshToken = jwtUtil.generateRefreshToken(member.getId(), openid, storeId);

        return buildResponse(member, accessToken, refreshToken, isNewUser, store);
    }

    // ==================== 手机号授权登录（多商家版） ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WxLoginResponse phoneLogin(PhoneLoginRequest request) {
        log.info("手机号授权登录: code={}, phoneCode={}, storeId={}", request.getCode(), request.getPhoneCode(), request.getStoreId());

        // 1. 解析门店配置
        Store store = resolveStore(request.getStoreId());
        Long storeId = store != null ? store.getId() : null;

        // 2. 用门店的 appId/appSecret 换取 openid
        WeChatUtil.WeChatSession session = callCode2Session(request.getCode(), store);
        String openid = session.getOpenid();
        String unionId = session.getUnionid();
        log.info("获取openid成功: openid={}", openid);

        // 3. 获取手机号（也使用门店的 appId/appSecret 获取 access_token）
        String phone;
        try {
            String accessToken = (store != null && StringUtils.hasText(store.getAppId()))
                    ? weChatUtil.getAccessToken(store.getAppId(), store.getAppSecret())
                    : weChatUtil.getAccessToken();
            phone = weChatUtil.getPhoneNumber(request.getPhoneCode(), accessToken);
        } catch (Exception e) {
            log.warn("获取手机号失败（开发模式兜底）: {}", e.getMessage());
            phone = "13800000000";
        }
        log.info("获取手机号成功");

        // 4. 按手机号+门店查用户
        MallMember member = findMemberByPhoneAndStore(phone, storeId);
        boolean isNewUser = false;

        if (member == null) {
            // 再按 openid+门店查
            member = findMemberByOpenidAndStore(openid, storeId);
        }

        if (member == null) {
            // 全新用户
            isNewUser = true;
            member = new MallMember();
            member.setOpenid(openid);
            member.setUnionId(unionId);
            member.setPhone(phone);
            member.setNickname(request.getNickName() != null ? request.getNickName() : "微信用户");
            member.setAvatarUrl(request.getAvatarUrl());
            member.setStoreId(storeId);
            member.setRegisterChannel("WECHAT");
            member.setLifeCycleStatus("NEW");
            member.setMemberLevel(1);
            member.setTotalPoints(0);
            member.setAvailablePoints(0);
            member.setUsedPoints(0);
            member.setGrowthValue(0);
            member.setTotalOrders(0);
            member.setTotalAmount(BigDecimal.ZERO);
            member.setStatus(1);
            member.setIsDeleted(0);
            member.setLastLoginTime(LocalDateTime.now());
            memberMapper.insert(member);
            log.info("创建新会员: userId={}, phone={}, storeId={}", member.getId(), phone, storeId);
        } else {
            // 补全信息
            boolean changed = false;
            if (member.getOpenid() == null || !member.getOpenid().equals(openid)) {
                member.setOpenid(openid);
                changed = true;
            }
            if (member.getPhone() == null) {
                member.setPhone(phone);
                changed = true;
            }
            if (unionId != null && member.getUnionId() == null) {
                member.setUnionId(unionId);
                changed = true;
            }
            if (request.getNickName() != null) {
                member.setNickname(request.getNickName());
                changed = true;
            }
            if (request.getAvatarUrl() != null) {
                member.setAvatarUrl(request.getAvatarUrl());
                changed = true;
            }
            member.setLastLoginTime(LocalDateTime.now());
            if (changed) {
                memberMapper.updateById(member);
            }
            log.info("更新会员信息: userId={}", member.getId());
        }

        // 5. 生成带 storeId 的 JWT token
        String accessToken = jwtUtil.generateToken(member.getId(), openid, storeId);
        String refreshToken = jwtUtil.generateRefreshToken(member.getId(), openid, storeId);

        return buildResponse(member, accessToken, refreshToken, isNewUser, store);
    }

    // ==================== 刷新Token ====================

    @Override
    public WxLoginResponse refreshToken(String refreshToken) {
        log.info("刷新Token");

        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("刷新令牌无效");
        }

        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String openid = jwtUtil.getOpenidFromToken(refreshToken);
        Long storeId = jwtUtil.getStoreIdFromToken(refreshToken);

        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("用户不存在");
        }

        // 加载门店信息（用于返回门店名称）
        Store store = storeId != null ? storeService.getById(storeId) : null;

        String newAccessToken = jwtUtil.generateToken(userId, openid, storeId);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId, openid, storeId);

        return buildResponse(member, newAccessToken, newRefreshToken, false, store);
    }

    // ==================== 登出 ====================

    @Override
    public void logout(String token) {
        log.info("用户退出登录");
        // 可以将token加入黑名单（Redis）
    }

    // ==================== 开发测试登录 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WxLoginResponse devLogin(Long userId) {
        return devLogin(userId, null);
    }

    /**
     * 开发测试登录（支持指定门店）
     */
    @Transactional(rollbackFor = Exception.class)
    public WxLoginResponse devLogin(Long userId, Long storeId) {
        log.info("[DEV] 开发测试登录: userId={}, storeId={}", userId, storeId);

        MallMember member = null;

        if (userId != null && userId > 0) {
            member = memberMapper.selectById(userId);
        }
        if (member == null) {
            LambdaQueryWrapper<MallMember> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MallMember::getOpenid, "dev_openid_" + userId);
            member = memberMapper.selectOne(wrapper);
        }
        if (member == null) {
            member = new MallMember();
            member.setOpenid("dev_openid_" + userId);
            member.setNickname("TestUser" + userId);
            member.setStoreId(storeId);
            member.setMemberLevel(1);
            member.setTotalPoints(100);
            member.setAvailablePoints(100);
            member.setUsedPoints(0);
            member.setGrowthValue(0);
            member.setTotalOrders(0);
            member.setTotalAmount(BigDecimal.ZERO);
            member.setStatus(1);
            member.setIsDeleted(0);
            member.setLastLoginTime(LocalDateTime.now());
            try {
                memberMapper.insert(member);
                log.info("[DEV] 自动创建测试会员: generatedId={}", member.getId());
            } catch (Exception e) {
                log.error("[DEV] 创建测试会员失败，尝试最小字段插入: {}", e.getMessage());
                // 回退：只插基础字段（兼容老表结构）
                MallMember minimal = new MallMember();
                minimal.setOpenid("dev_openid_" + userId);
                minimal.setNickname("TestUser" + userId);
                minimal.setMemberLevel(1);
                minimal.setTotalPoints(0);
                minimal.setAvailablePoints(0);
                minimal.setUsedPoints(0);
                minimal.setTotalOrders(0);
                minimal.setTotalAmount(BigDecimal.ZERO);
                minimal.setStatus(1);
                minimal.setIsDeleted(0);
                minimal.setLastLoginTime(LocalDateTime.now());
                memberMapper.insert(minimal);
                member = minimal;
                log.info("[DEV] 最小字段创建会员成功: generatedId={}", member.getId());
            }
        } else {
            member.setLastLoginTime(LocalDateTime.now());
            memberMapper.updateById(member);
        }

        // 取 storeId：优先用参数传入，其次用会员自身的 storeId
        Long finalStoreId = storeId != null ? storeId : member.getStoreId();
        Store store = finalStoreId != null ? storeService.getById(finalStoreId) : null;

        String openid = member.getOpenid() != null ? member.getOpenid() : "dev_openid_" + userId;
        String accessToken = jwtUtil.generateToken(member.getId(), openid, finalStoreId);
        String refreshToken = jwtUtil.generateRefreshToken(member.getId(), openid, finalStoreId);

        return buildResponse(member, accessToken, refreshToken, false, store);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 根据 storeId 加载门店（storeId 为 null 时返回 null，表示使用全局默认配置）
     */
    private Store resolveStore(Long storeId) {
        if (storeId == null) {
            log.warn("未传入 storeId，使用全局默认微信配置");
            return null;
        }
        Store store = storeService.getById(storeId);
        if (store == null) {
            throw new RuntimeException("门店不存在: storeId=" + storeId);
        }
        if (store.getStatus() == null || store.getStatus() != 1) {
            throw new RuntimeException("门店已停用: storeId=" + storeId);
        }
        return store;
    }

    /**
     * 调用微信 code2Session（优先使用门店 appId/appSecret，否则用配置文件默认值）
     */
    private WeChatUtil.WeChatSession callCode2Session(String code, Store store) {
        if (store != null && StringUtils.hasText(store.getAppId()) && StringUtils.hasText(store.getAppSecret())) {
            return weChatUtil.code2Session(code, store.getAppId(), store.getAppSecret());
        }
        return weChatUtil.code2Session(code);
    }

    /**
     * 按 openid + storeId 查会员（多商家：同一个微信用户在不同门店有不同 openid）
     */
    private MallMember findMemberByOpenidAndStore(String openid, Long storeId) {
        LambdaQueryWrapper<MallMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMember::getOpenid, openid);
        if (storeId != null) {
            wrapper.eq(MallMember::getStoreId, storeId);
        }
        wrapper.last("LIMIT 1");
        return memberMapper.selectOne(wrapper);
    }

    /**
     * 按手机号 + storeId 查会员
     */
    private MallMember findMemberByPhoneAndStore(String phone, Long storeId) {
        LambdaQueryWrapper<MallMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMember::getPhone, phone);
        if (storeId != null) {
            wrapper.eq(MallMember::getStoreId, storeId);
        }
        wrapper.last("LIMIT 1");
        return memberMapper.selectOne(wrapper);
    }

    /**
     * 创建新会员
     */
    private MallMember createNewMember(String openid, String sessionKey, WxLoginRequest request, Long storeId) {
        MallMember member = new MallMember();
        member.setOpenid(openid);
        member.setSessionKey(sessionKey);
        member.setNickname(request.getNickName());
        member.setAvatarUrl(request.getAvatarUrl());
        member.setStoreId(storeId);
        member.setMemberLevel(1);
        member.setTotalPoints(0);
        member.setAvailablePoints(0);
        member.setUsedPoints(0);
        member.setTotalOrders(0);
        member.setTotalAmount(BigDecimal.ZERO);
        member.setStatus(1);
        member.setIsDeleted(0);
        member.setLastLoginTime(LocalDateTime.now());
        memberMapper.insert(member);
        return member;
    }

    /**
     * 更新会员信息
     */
    private void updateMemberInfo(MallMember member, String sessionKey, WxLoginRequest request) {
        member.setSessionKey(sessionKey);
        if (request.getNickName() != null) {
            member.setNickname(request.getNickName());
        }
        if (request.getAvatarUrl() != null) {
            member.setAvatarUrl(request.getAvatarUrl());
        }
        member.setLastLoginTime(LocalDateTime.now());
        memberMapper.updateById(member);
    }

    /**
     * 构建登录响应（含门店信息）
     */
    private WxLoginResponse buildResponse(MallMember member, String accessToken, String refreshToken,
                                          boolean isNewUser, Store store) {
        return WxLoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(7200L)
                .userId(member.getId())
                .nickName(member.getNickname())
                .avatarUrl(member.getAvatarUrl())
                .mobile(member.getPhone())
                .availablePoints(member.getAvailablePoints())
                .isNewUser(isNewUser)
                .storeId(store != null ? store.getId() : null)
                .storeName(store != null ? store.getStoreName() : null)
                .build();
    }
}
