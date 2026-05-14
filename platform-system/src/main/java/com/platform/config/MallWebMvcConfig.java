package com.platform.config;

import com.platform.module.mall.interceptor.MallAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 小程序商城 - Web MVC 配置
 * 
 * @author platform
 * @since 2026-01-18
 */
@Configuration
@RequiredArgsConstructor
public class MallWebMvcConfig implements WebMvcConfigurer {
    
    private final MallAuthInterceptor mallAuthInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(mallAuthInterceptor)
                // 需要认证的接口路径
                .addPathPatterns(
                        "/mall/member/info",            // 我的信息
                        "/mall/member/info/update",     // 更新信息
                        "/mall/member/points/**",       // 积分相关
                        "/mall/member/address/**",      // 收货地址
                        "/mall/member/coupon/**",       // 我的优惠券
                        "/mall/member/orders/**",       // 我的订单
                        "/mall/cart/**",                // 购物车
                        "/mall/order/**",               // 订单相关
                        "/mall/sign/**",                // 签到
                        "/mall/points-log/**",          // 积分流水（需登录）
                        "/mall/my-coupon/**",           // 我的优惠券
                        "/mall/after-sale/**",          // 售后
                        "/mall/refund/**",              // 退款
                        "/mall/payment/**",             // 支付
                        "/mall/review/submit",          // 提交评价
                        "/mall/review/like/**",         // 点赞评价
                        "/mall/review/check",           // 检查是否已评价
                        "/mall/group/open",             // 开团
                        "/mall/group/join",             // 参团
                        "/mall/group/my-groups",        // 我的拼团
                        "/mall/identity/bind",          // 身份绑定
                        "/mall/identity/unbind",        // 身份解绑
                        "/mall/store/favorite",         // 门店收藏（需登录）
                        "/mall/store/follow"            // 门店关注（需登录）
                )
                // 排除不需要认证的接口
                .excludePathPatterns(
                        "/mall/auth/**",               // 登录注册
                        "/mall/product/**",            // 商品列表(公开)
                        "/mall/store/**",              // 门店管理（管理后台使用，无需小程序Token）
                        "/mall/member-level/**",       // 会员等级(公开)
                        "/mall/member/admin/**",       // CRM管理端接口（不需要小程序Token）
                        "/mall/member-segment/**",     // 分群(公开)
                        "/mall/member-tag/**",         // 标签(公开)
                        "/mall/identity/admin/**",     // 身份管理端
                        "/mall/identity/stats/**",     // 身份统计
                        "/mall/identity/merge-log",    // 合并日志
                        "/mall/points-management/**",  // 积分管理端
                        "/mall/points/exchange/list",  // 积分兑换列表(公开)
                        "/mall/seckill/**",            // 秒杀活动管理（管理后台）
                        "/mall/review/list",           // 评价列表（公开）
                        "/mall/member/import/**",      // 会员导入
                        "/mall/memberimport/**",       // 会员档案导入（管理后台）
                        "/mall/behavior/report",        // 行为上报（支持未登录匿名上报）
                        "/mall/behavior/batch-report",  // 批量行为上报（支持未登录）
                        "/mall/behavior/hot-products",  // 热门商品（公开）
                        "/mall-test/**",               // Mall测试接口
                        "/test/**",                    // 全局测试接口
                        "/mall/guide-staff/**",        // 导购员管理（管理后台，无需小程序Token）
                        "/doc.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**"
                );
    }
}
