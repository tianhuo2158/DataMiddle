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
 * 抖音/抖店订单拉取服务
 *
 * API文档：https://op.jinritemai.com/docs/api-docs/15/572
 * 支持：抖音小店、抖音团购、巨量引擎等渠道订单
 *
 * @author platform
 * @since 2026-01-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DouyinPullServiceImpl implements IPlatformPullService {

    private final IOmsOrderService omsOrderService;
    private final OmsPlatformConfigMapper platformConfigMapper;

    @Override
    public List<OmsOrder> pullOrders(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("Start pulling Douyin orders, startTime: {}, endTime: {}", startTime, endTime);

        List<OmsOrder> orders = new ArrayList<>();

        try {
            OmsPlatformConfig config = getPlatformConfig();
            if (config == null) {
                log.warn("Douyin platform config not found, using default settings");
            } else if (!Boolean.TRUE.equals(config.getPullEnabled())) {
                log.info("Douyin platform pull is disabled");
                return orders;
            }

            // TODO: 集成抖店开放平台SDK
            // DouyinClient client = new DouyinClient(config.getAppKey(), config.getAppSecret());
            // OrderListRequest req = new OrderListRequest();
            // req.setStartTime(startTime.toEpochSecond(ZoneOffset.UTC));
            // req.setEndTime(endTime.toEpochSecond(ZoneOffset.UTC));
            // req.setOrderStatus(OrderStatus.ALL);
            // OrderListResponse resp = client.order().list(req);

            // Mock数据测试
            List<OmsOrder> mockOrders = generateMockDouyinOrders();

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

            log.info("Douyin orders pulled: total={}, saved={}, duplicate={}", mockOrders.size(), savedCount, duplicateCount);

        } catch (Exception e) {
            log.error("Failed to pull Douyin orders", e);
        }

        return orders;
    }

    @Override
    public String getPlatformType() {
        return "DOUYIN";
    }

    private OmsPlatformConfig getPlatformConfig() {
        LambdaQueryWrapper<OmsPlatformConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsPlatformConfig::getPlatformType, "DOUYIN");
        wrapper.eq(OmsPlatformConfig::getStatus, 1);
        return platformConfigMapper.selectOne(wrapper);
    }

    /**
     * 生成Mock抖音订单（用于测试）
     */
    private List<OmsOrder> generateMockDouyinOrders() {
        List<OmsOrder> orders = new ArrayList<>();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        String[] names = {"小红", "小明", "小花"};
        String[] provinces = {"广东省", "浙江省", "四川省"};
        String[] cities = {"广州市", "杭州市", "成都市"};
        String[] districts = {"天河区", "西湖区", "武侯区"};
        String[] channels = {"抖音小店", "直播间", "短视频橱窗"};
        String[] remarks = {"主播推荐", "限时特惠", "直播专属优惠"};

        for (int i = 1; i <= 3; i++) {
            OmsOrder order = new OmsOrder();
            order.setPlatformType("DOUYIN");
            order.setPlatformOrderNo("DY" + timestamp + String.format("%03d", i));
            order.setBuyerNick("抖音用户" + i);
            order.setPlatformCreateTime(LocalDateTime.now().minusMinutes(i * 30L));

            order.setReceiverName(names[(i - 1) % 3]);
            order.setReceiverPhone("1390000" + String.format("%04d", i));
            order.setReceiverProvince(provinces[(i - 1) % 3]);
            order.setReceiverCity(cities[(i - 1) % 3]);
            order.setReceiverDistrict(districts[(i - 1) % 3]);
            order.setReceiverAddress(channels[(i - 1) % 3] + "街道" + i + "号");

            BigDecimal price = new BigDecimal("199.00").multiply(new BigDecimal(i));
            order.setTotalAmount(price);
            order.setFreightAmount(BigDecimal.ZERO);
            order.setDiscountAmount(new BigDecimal("20.00"));
            order.setPayAmount(price.subtract(new BigDecimal("20.00")));

            order.setOrderStatus(1);
            order.setPayStatus(2);
            order.setPushedToPlatform(false);
            order.setRemark(remarks[(i - 1) % 3]);

            List<OmsOrderItem> items = new ArrayList<>();
            for (int j = 1; j <= 2; j++) {
                OmsOrderItem item = new OmsOrderItem();
                item.setPlatformProductId("DY_PROD_" + (i * 100 + j));
                item.setPlatformSkuId("DY_SKU_" + (i * 100 + j));
                item.setProductCode("TEST00" + j);
                item.setProductName("抖音爆款商品00" + j);
                item.setSkuName(j == 1 ? "颜色:星空蓝 尺寸:L" : "颜色:珊瑚红 尺寸:M");
                item.setQuantity(j * 2);
                item.setPrice(new BigDecimal("99.50"));
                item.setTotalAmount(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
                items.add(item);
            }
            order.setItems(items);
            orders.add(order);
        }

        log.info("Generated {} mock Douyin orders", orders.size());
        return orders;
    }
}
