package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MemberIdentity;
import com.platform.module.mall.entity.MemberIdentityMergeLog;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.mapper.MemberIdentityMapper;
import com.platform.module.mall.mapper.MemberIdentityMergeLogMapper;
import com.platform.module.mall.service.IMemberIdentityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberIdentityServiceImpl implements IMemberIdentityService {

    private final MemberIdentityMapper identityMapper;
    private final MemberIdentityMergeLogMapper mergeLogMapper;
    private final MallMemberMapper mallMemberMapper;

    @Override
    public Long identify(String phone, String openId, String unionId, String cardNo, String deviceId) {
        // Priority: phone > unionId > openId > cardNo > deviceId
        if (phone != null && !phone.isEmpty()) {
            Long id = findByPhone(phone);
            if (id != null) return id;
        }
        if (unionId != null && !unionId.isEmpty()) {
            Long id = findByUnionId(unionId);
            if (id != null) return id;
        }
        if (openId != null && !openId.isEmpty()) {
            Long id = findByOpenId(openId);
            if (id != null) return id;
        }
        if (cardNo != null && !cardNo.isEmpty()) {
            Long id = findByCardNo(cardNo);
            if (id != null) return id;
        }
        if (deviceId != null && !deviceId.isEmpty()) {
            MemberIdentity mi = identityMapper.selectByTypeAndValue("DEVICE", deviceId);
            if (mi != null) return mi.getMemberId();
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(Long memberId, String identityType, String identityValue, String channel) {
        // Check if already bound to another member
        MemberIdentity existing = identityMapper.selectByTypeAndValue(identityType, identityValue);
        if (existing != null) {
            if (!existing.getMemberId().equals(memberId)) {
                throw new RuntimeException("This identifier is already bound to another member (memberId=" + existing.getMemberId() + ")");
            }
            return;
        }

        // Check if member already has same type identity
        MemberIdentity sameType = identityMapper.selectByMemberAndType(memberId, identityType);

        MemberIdentity identity = new MemberIdentity();
        identity.setMemberId(memberId);
        identity.setIdentityType(identityType);
        identity.setIdentityValue(identityValue);
        identity.setSourceChannel(channel != null ? channel : "WEB");
        identity.setIsVerified(1);
        identity.setBindTime(LocalDateTime.now());
        identity.setIsPrimary(sameType == null ? 1 : 0);

        identityMapper.insert(identity);
        log.info("Bound identity: memberId={}, type={}, value={}, channel={}", memberId, identityType, identityValue, channel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbind(Long memberId, String identityType) {
        MemberIdentity identity = identityMapper.selectByMemberAndType(memberId, identityType);
        if (identity == null) {
            throw new RuntimeException("No identity binding found for memberId=" + memberId + ", type=" + identityType);
        }
        identityMapper.deleteById(identity.getId());
        log.info("Unbound identity: memberId={}, type={}", memberId, identityType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merge(Long sourceMemberId, Long targetMemberId, String reason, String operator) {
        if (sourceMemberId.equals(targetMemberId)) {
            throw new RuntimeException("Cannot merge member with itself");
        }

        List<MemberIdentity> sourceIdentities = identityMapper.selectByMemberId(sourceMemberId);
        int mergedCount = 0;

        for (MemberIdentity src : sourceIdentities) {
            MemberIdentity existInTarget = identityMapper.selectByTypeAndValue(
                    src.getIdentityType(), src.getIdentityValue());
            if (existInTarget == null) {
                src.setMemberId(targetMemberId);
                src.setIsPrimary(0);
                identityMapper.updateById(src);
                mergedCount++;
            } else {
                identityMapper.deleteById(src.getId());
            }
        }

        // Record merge log
        MemberIdentityMergeLog mergeLog = new MemberIdentityMergeLog();
        mergeLog.setSourceMemberId(sourceMemberId);
        mergeLog.setTargetMemberId(targetMemberId);
        mergeLog.setMergeReason(reason);
        mergeLog.setOperator(operator != null ? operator : "SYSTEM");
        mergeLog.setMergedIdentityCount(mergedCount);
        mergeLog.setRemark("Merged " + mergedCount + " identities, removed " + (sourceIdentities.size() - mergedCount) + " duplicates");
        mergeLogMapper.insert(mergeLog);

        log.info("Merged member identity: source={}, target={}, transferred={}, removed={}",
                sourceMemberId, targetMemberId, mergedCount, sourceIdentities.size() - mergedCount);
    }

    @Override
    public List<MemberIdentity> getIdentities(Long memberId) {
        return identityMapper.selectByMemberId(memberId);
    }

    @Override
    public Long findByPhone(String phone) {
        MemberIdentity mi = identityMapper.selectByTypeAndValue("PHONE", phone);
        return mi != null ? mi.getMemberId() : null;
    }

    @Override
    public Long findByOpenId(String openId) {
        MemberIdentity mi = identityMapper.selectByTypeAndValue("WECHAT_OPENID", openId);
        return mi != null ? mi.getMemberId() : null;
    }

    @Override
    public Long findByUnionId(String unionId) {
        MemberIdentity mi = identityMapper.selectByTypeAndValue("WECHAT_UNIONID", unionId);
        return mi != null ? mi.getMemberId() : null;
    }

    @Override
    public Long findByCardNo(String cardNo) {
        MemberIdentity mi = identityMapper.selectByTypeAndValue("MEMBER_CARD", cardNo);
        return mi != null ? mi.getMemberId() : null;
    }

    @Override
    public List<MemberIdentity> adminQuery(Long memberId, String identityValue, int page, int size) {
        LambdaQueryWrapper<MemberIdentity> wrapper = new LambdaQueryWrapper<>();
        if (memberId != null) {
            wrapper.eq(MemberIdentity::getMemberId, memberId);
        }
        if (identityValue != null && !identityValue.isEmpty()) {
            wrapper.like(MemberIdentity::getIdentityValue, identityValue);
        }
        wrapper.orderByDesc(MemberIdentity::getCreateTime);
        wrapper.last("LIMIT " + ((page - 1) * size) + ", " + size);
        return identityMapper.selectList(wrapper);
    }

    @Override
    public List<MemberIdentityMergeLog> getMergeLogs(Long memberId, int page, int size) {
        LambdaQueryWrapper<MemberIdentityMergeLog> wrapper = new LambdaQueryWrapper<>();
        if (memberId != null) {
            wrapper.eq(MemberIdentityMergeLog::getSourceMemberId, memberId)
                   .or()
                   .eq(MemberIdentityMergeLog::getTargetMemberId, memberId);
        }
        wrapper.orderByDesc(MemberIdentityMergeLog::getCreateTime);
        wrapper.last("LIMIT " + ((page - 1) * size) + ", " + size);
        return mergeLogMapper.selectList(wrapper);
    }

    @Override
    public List<Map<String, Object>> getChannelStats() {
        return identityMapper.channelStats();
    }

    @Override
    public List<Map<String, Object>> getTypeStats() {
        return identityMapper.typeStats();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> batchImportFromMallUser() {
        int phoneCount = 0, openIdCount = 0, unionIdCount = 0, alipayCount = 0, skipCount = 0;

        // Fetch all active members
        LambdaQueryWrapper<MallMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(MallMember::getIsDeleted, 0);
        List<MallMember> members = mallMemberMapper.selectList(memberWrapper);

        for (MallMember m : members) {
            // Phone
            if (m.getPhone() != null && !m.getPhone().isEmpty()) {
                try {
                    bindIfNotExists(m.getId(), "PHONE", m.getPhone(),
                            m.getRegisterChannel() != null ? m.getRegisterChannel() : "WECHAT_MP");
                    phoneCount++;
                } catch (Exception e) {
                    skipCount++;
                }
            }
            // OpenID
            if (m.getOpenid() != null && !m.getOpenid().isEmpty()) {
                try {
                    bindIfNotExists(m.getId(), "WECHAT_OPENID", m.getOpenid(), "WECHAT_MP");
                    openIdCount++;
                } catch (Exception e) {
                    skipCount++;
                }
            }
            // UnionID
            if (m.getUnionId() != null && !m.getUnionId().isEmpty()) {
                try {
                    bindIfNotExists(m.getId(), "WECHAT_UNIONID", m.getUnionId(), "WECHAT_MP");
                    unionIdCount++;
                } catch (Exception e) {
                    skipCount++;
                }
            }
            // Alipay
            if (m.getAlipayId() != null && !m.getAlipayId().isEmpty()) {
                try {
                    bindIfNotExists(m.getId(), "ALIPAY", m.getAlipayId(), "APP");
                    alipayCount++;
                } catch (Exception e) {
                    skipCount++;
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalMembers", members.size());
        result.put("phoneImported", phoneCount);
        result.put("openIdImported", openIdCount);
        result.put("unionIdImported", unionIdCount);
        result.put("alipayImported", alipayCount);
        result.put("skipped", skipCount);
        result.put("totalIdentities", phoneCount + openIdCount + unionIdCount + alipayCount);

        log.info("Batch import completed: {}", result);
        return result;
    }

    /**
     * Bind if not already exists (skip duplicates silently)
     */
    private void bindIfNotExists(Long memberId, String type, String value, String channel) {
        MemberIdentity existing = identityMapper.selectByTypeAndValue(type, value);
        if (existing != null) {
            return; // already exists
        }
        MemberIdentity identity = new MemberIdentity();
        identity.setMemberId(memberId);
        identity.setIdentityType(type);
        identity.setIdentityValue(value);
        identity.setSourceChannel(channel);
        identity.setIsPrimary(1);
        identity.setIsVerified(1);
        identity.setBindTime(LocalDateTime.now());
        identity.setRemark("Batch imported from mall_user");
        identityMapper.insert(identity);
    }
}
