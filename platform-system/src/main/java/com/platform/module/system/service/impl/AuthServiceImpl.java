package com.platform.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.system.dto.LoginRequest;
import com.platform.module.system.entity.SysDept;
import com.platform.module.system.entity.SysRole;
import com.platform.module.system.entity.SysUser;
import com.platform.module.system.mapper.SysDeptMapper;
import com.platform.module.system.mapper.SysRoleMapper;
import com.platform.module.system.mapper.SysUserMapper;
import com.platform.module.system.service.AuthService;
import com.platform.module.system.util.SystemJwtUtil;
import com.platform.module.system.vo.LoginResponse;
import com.platform.module.system.vo.UserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证服务实现类
 *
 * @author platform
 * @since 2026-02-13
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysDeptMapper deptMapper;

    @Autowired
    private SystemJwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. 根据用户名查询用户
        SysUser user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 2. 验证密码
        if (!matchPassword(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }

        // 4. 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 5. 生成Token
        String accessToken = jwtUtil.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        log.info("用户登录成功: {}", user.getUsername());

        return new LoginResponse(
                accessToken,
                refreshToken,
                user.getId(),
                user.getUsername(),
                user.getRealName()
        );
    }

    @Override
    public void logout(Long userId) {
        log.info("用户登出: userId={}", userId);
        // 这里可以实现Token黑名单机制
        // 或者清除Redis中的用户缓存
    }

    @Override
    public String refreshToken(String refreshToken) {
        // 1. 验证refreshToken
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("刷新令牌无效或已过期");
        }

        // 2. 从refreshToken中提取用户信息
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String username = jwtUtil.getUsernameFromToken(refreshToken);

        // 3. 验证用户状态
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new RuntimeException("用户不存在或已被禁用");
        }

        // 4. 生成新的访问令牌
        String newAccessToken = jwtUtil.generateToken(userId, username);

        log.info("Token刷新成功: userId={}", userId);

        return newAccessToken;
    }

    @Override
    public UserInfoVO getCurrentUserInfo(Long userId) {
        // 1. 查询用户信息
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 查询用户角色
        List<SysRole> roles = roleMapper.selectRolesByUserId(userId);
        List<String> roleCodes = roles.stream()
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());

        // 3. 查询用户权限
        List<String> permissions = userMapper.selectPermissionCodesByUserId(userId);

        // 4. 查询部门信息
        String deptName = null;
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                deptName = dept.getDeptName();
            }
        }

        // 5. 组装VO
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setDeptId(user.getDeptId());
        vo.setDeptName(deptName);
        vo.setIsAdmin(user.getIsAdmin() == 1);
        vo.setRoles(roleCodes);
        vo.setPermissions(permissions);

        return vo;
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        // 1. 查询用户
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 验证旧密码
        if (!matchPassword(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        // 3. 更新密码
        String encryptedNewPassword = encryptPassword(newPassword);
        user.setPassword(encryptedNewPassword);
        userMapper.updateById(user);

        log.info("用户修改密码成功: userId={}", userId);
    }

    @Override
    public LoginResponse generateTokenForTest(String username) {
        log.warn("⚠️ 测试登录接口被调用，跳过密码验证！仅用于开发环境！");

        // 1. 根据用户名查询用户
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在: " + username);
        }

        // 2. 直接生成Token（跳过密码验证）
        String accessToken = jwtUtil.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        // 3. 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("测试登录成功: {}", user.getUsername());

        return new LoginResponse(
                accessToken,
                refreshToken,
                user.getId(),
                user.getUsername(),
                user.getRealName()
        );
    }

    /**
     * 加密密码（BCrypt）
     */
    private String encryptPassword(String password) {
        return new BCryptPasswordEncoder().encode(password);
    }

    /**
     * 验证密码（BCrypt）
     */
    private boolean matchPassword(String rawPassword, String encodedPassword) {
        // 兼容旧的BCrypt格式密码
        if (encodedPassword != null && encodedPassword.startsWith("$2a$")) {
            return new BCryptPasswordEncoder().matches(rawPassword, encodedPassword);
        }
        // 兼容MD5格式（迁移期间）
        String md5 = org.springframework.util.DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8));
        return md5.equals(encodedPassword);
    }
}
