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
 * 美团/美团优选订单拉取服务
 *
 * API文档：https://developer.meituan.com/
 * 支持：美团外卖、美团优选、美团买菜等渠道订单
 *
 * @author platform
 * @since 2026-01-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MeituanPullServiceImpl implements IPlatformPullService {

    private final IOmsOrderService omsOrderService;
    private final OmsPlatformConfigMapper platformConfigMapper;

    @Override
    public List<OmsOrder> pullOrders(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("Start pulling Meituan orders, startTime: {}, endTime: {}", startTime, endTime);

        List<OmsOrder> orders = new ArrayList<>();

        try {
            OmsPlatformConfig config = getPlatformConfig();
            if (config == null) {
                log.warn("Meituan platform config not found, using default settings");
            } else if (!Boolean.TRUE.equals(config.getPullEnabled())) {
                log.info("Meituan platform pull is disabled");
                return orders;
            }

            // TODO: 集成美团开放平台SDK
            // MeituanClient client = new MeituanClient(config.getAppKey(), config.getAppSecret());
            // OrderQueryRequest req = new OrderQueryRequest();
            // req.setStartTime(startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            // req.setEndTime(endTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            // OrderQueryResponse resp = client.queryOrders(req);

            List<OmsOrder> mockOrders = generateMockMeituanOrders();

            int savedCount = 0, duplicateCount = 0;
            for (OmsOrder order : mockOrders) {
                if (omsOrderService.existsByPlatformOrderNo(order.getPlatformOrderNo())) {
                    duplicateCount++;
                    continue;
                }
                omsOrderService.createOrder(order);
                savedCount++;
                orders.add(order);
            }

            log.info("Meituan orders pulled: total={}, saved={}, duplicate={}", mockOrders.size(), savedCount, duplicateCount);

        } catch (Exception e) {
            log.error("Failed to pull Meituan orders", e);
        }

        return orders;
    }

    @Override
    public String getPlatformType() {
        return "MEITUAN";
    }

    private OmsPlatformConfig getPlatformConfig() {
        LambdaQueryWrapper<OmsPlatformConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsPlatformConfig::getPlatformType, "MEITUAN");
        wrapper.eq(OmsPlatformConfig::getStatus, 1);
        return platformConfigMapper.selectOne(wrapper);
    }

    /**
     * 生成Mock美团订单（用于测试）
     */
    private List<OmsOrder> generateMockMeituanOrders() {
        List<OmsOrder> orders = new ArrayList<>();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        String[] names = {"赵六", "孙七", "周八"};
        String[] provinces = {"北京市", "上海市", "重庆市"};
        String[] cities = {"北京市", "上海市", "重庆市"};
        String[] districts = {"海淀区", "徐汇区", "渝中区"};
        String[] channels = {"美团外卖", "美团优选", "美团买菜"};
        String[] remarks = {"配送上门", "放门口", "联系电话再配送"};

        for (int i = 1; i <= 3; i++) {
            OmsOrder order = new OmsOrder();
            order.setPlatformType("MEITUAN");
            order.setPlatformOrderNo("MT" + timestamp + String.format("%03d", i));
            order.setBuyerNick("美团用户" + i);
            order.setPlatformCreateTime(LocalDateTime.now().minusMinutes(i * 20L));

            order.setReceiverName(names[(i - 1) % 3]);
            order.setReceiverPhone("1380000" + String.format("%04d", i));
            order.setReceiverProvince(provinces[(i - 1) % 3]);
            order.setReceiverCity(cities[(i - 1) % 3]);
            order.setReceiverDistrict(districts[(i - 1) % 3]);
            order.setReceiverAddress(channels[(i - 1) % 3] + "配送地址" + i + "号");

            BigDecimal price = new BigDecimal("88.00").multiply(new BigDecimal(i));
            order.setTotalAmount(price);
            order.setFreightAmount(new BigDecimal("5.00"));
            order.setDiscountAmount(new BigDecimal("8.00"));
            order.setPayAmount(price.add(new BigDecimal("5.00")).subtract(new BigDecimal("8.00")));

            order.setOrderStatus(1);
            order.setPayStatus(2);
            order.setPushedToPlatform(false);
            order.setRemark(remarks[(i - 1) % 3]);

            List<OmsOrderItem> items = new ArrayList<>();
            OmsOrderItem item = new OmsOrderItem();
            item.setPlatformProductId("MT_PROD_" + (i * 100 + 1));
            item.setPlatformSkuId("MT_SKU_" + (i * 100 + 1));
            item.setProductCode("TEST00" + i);
            item.setProductName("美团精选商品00" + i);
            item.setSkuName("规格：大份");
            item.setQuantity(i);
            item.setPrice(new BigDecimal("88.00"));
            item.setTotalAmount(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
            items.add(item);
            order.setItems(items);

            orders.add(order);
        }

        log.info("Generated {} mock Meituan orders", orders.size());
        return orders;
    }
}
