package com.platform.module.oms.service.pull.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.entity.OmsOrderItem;
import com.platform.module.oms.entity.OmsPlatformConfig;
import com.platform.module.oms.mapper.OmsPlatformConfigMapper;
import com.platform.module.oms.service.IOmsOrderService;
import com.platform.module.oms.service.pull.IPlatformPullService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 拼多多订单拉取服务实现
 * 
 * API文档：https://open.pinduoduo.com/application/document/browse?idStr=6CA7E2D8A3CBDF1E
 * 
 * @author platform
 * @since 2026-01-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PddPullServiceImpl implements IPlatformPullService {
    
    private final IOmsOrderService omsOrderService;
    private final OmsPlatformConfigMapper platformConfigMapper;
    
    @Override
    public List<OmsOrder> pullOrders(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("开始拉取拼多多订单, startTime: {}, endTime: {}", startTime, endTime);
        
        List<OmsOrder> orders = new ArrayList<>();
        
        try {
            // 1. 获取拼多多平台配置
            OmsPlatformConfig config = getPlatformConfig();
            if (config == null) {
                log.warn("拼多多平台配置不存在");
                return orders;
            }
            
            if (!config.getPullEnabled()) {
                log.info("拼多多平台未启用拉单");
                return orders;
            }
            
            // 2. 调用拼多多开放平台API
            // TODO: 集成拼多多SDK
            // PopClient client = new PopClient(config.getAppKey(), config.getAppSecret());
            // PopOrderIncrementGetRequest request = new PopOrderIncrementGetRequest();
            // request.setStartUpdatedAt(startTime.toEpochSecond(ZoneOffset.of("+8")));
            // request.setEndUpdatedAt(endTime.toEpochSecond(ZoneOffset.of("+8")));
            // PopOrderIncrementGetResponse response = client.syncInvoke(request);
            // List<PddOrder> pddOrders = response.getOrderList();
            
            // 3. 暂时使用Mock数据测试
            List<OmsOrder> mockOrders = generateMockPddOrders();
            
            // 4. 去重和保存订单
            int savedCount = 0;
            int duplicateCount = 0;
            
            for (OmsOrder order : mockOrders) {
                if (omsOrderService.existsByPlatformOrderNo(order.getPlatformOrderNo())) {
                    log.debug("拼多多订单已存在，跳过: {}", order.getPlatformOrderNo());
                    duplicateCount++;
                    continue;
                }
                
                omsOrderService.createOrder(order);
                savedCount++;
                orders.add(order);
            }
            
            log.info("拼多多订单拉取完成, 总数: {}, 新增: {}, 重复: {}", 
                    mockOrders.size(), savedCount, duplicateCount);
            
        } catch (Exception e) {
            log.error("拉取拼多多订单失败", e);
        }
        
        return orders;
    }
    
    @Override
    public String getPlatformType() {
        return "PDD";
    }
    
    /**
     * 获取拼多多平台配置
     */
    private OmsPlatformConfig getPlatformConfig() {
        LambdaQueryWrapper<OmsPlatformConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsPlatformConfig::getPlatformType, "PDD");
        wrapper.eq(OmsPlatformConfig::getStatus, 1);
        return platformConfigMapper.selectOne(wrapper);
    }
    
    /**
     * 生成Mock拼多多订单（用于测试）
     */
    private List<OmsOrder> generateMockPddOrders() {
        List<OmsOrder> orders = new ArrayList<>();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        
        // 生成3个测试订单
        for (int i = 1; i <= 3; i++) {
            OmsOrder order = new OmsOrder();
            
            // 基本信息
            order.setPlatformType("PDD");
            order.setPlatformOrderNo("PDD" + timestamp + String.format("%03d", i));
            order.setBuyerNick("拼多多用户" + i);
            order.setPlatformCreateTime(LocalDateTime.now().minusHours(i));
            
            // 收货人信息
            String[] names = {"赵六", "孙七", "周八"};
            String[] provinces = {"浙江省", "江苏省", "山东省"};
            String[] cities = {"杭州市", "南京市", "济南市"};
            String[] districts = {"西湖区", "玄武区", "历下区"};
            
            order.setReceiverName(names[(i - 1) % 3]);
            order.setReceiverPhone("139000000" + (20 + i));
            order.setReceiverProvince(provinces[(i - 1) % 3]);
            order.setReceiverCity(cities[(i - 1) % 3]);
            order.setReceiverDistrict(districts[(i - 1) % 3]);
            order.setReceiverAddress("某某路" + i + "号某某大厦" + i + "层" + (200 + i) + "室");
            
            // 金额信息（拼多多通常价格较低）
            BigDecimal baseAmount = new BigDecimal("59.90");
            order.setTotalAmount(baseAmount.multiply(new BigDecimal(i)));
            order.setFreightAmount(new BigDecimal("5.00"));
            order.setDiscountAmount(new BigDecimal("5.00").multiply(new BigDecimal(i))); // 平台补贴
            order.setPayAmount(order.getTotalAmount().add(order.getFreightAmount()).subtract(order.getDiscountAmount()));
            
            // 状态信息
            order.setOrderStatus(1); // 待处理
            order.setPayStatus(2); // 已支付
            order.setPushedToPlatform(false);
            
            // 备注
            order.setRemark("拼多多拼单订单");
            order.setBuyerMessage(i % 2 == 0 ? "请尽快发货" : null);
            
            // 订单明细
            List<OmsOrderItem> items = new ArrayList<>();
            for (int j = 1; j <= 2; j++) {
                OmsOrderItem item = new OmsOrderItem();
                item.setPlatformProductId("PDD_GOODS_" + (i * 100 + j));
                item.setPlatformSkuId("PDD_SKU_" + (i * 100 + j));
                item.setProductCode("TEST00" + j);
                item.setProductName("拼多多测试商品00" + j);
                item.setSkuName("规格：" + (j == 1 ? "经济装" : "实惠装"));
                item.setQuantity(j * 3);
                item.setPrice(new BigDecimal("29.90"));
                item.setTotalAmount(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
                items.add(item);
            }
            order.setItems(items);
            
            orders.add(order);
        }
        
        log.info("生成{}个Mock拼多多订单", orders.size());
        return orders;
    }
}
