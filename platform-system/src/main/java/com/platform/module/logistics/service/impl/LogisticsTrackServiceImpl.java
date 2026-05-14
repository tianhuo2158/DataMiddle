package com.platform.module.logistics.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.logistics.dto.LogisticsTrackQueryDTO;
import com.platform.module.logistics.entity.LogisticsCompany;
import com.platform.module.logistics.entity.LogisticsTrack;
import com.platform.module.logistics.entity.LogisticsTraceDetail;
import com.platform.module.logistics.mapper.LogisticsTrackMapper;
import com.platform.module.logistics.service.IKdniaoApiService;
import com.platform.module.logistics.service.ILogisticsCompanyService;
import com.platform.module.logistics.service.ILogisticsTrackService;
import com.platform.module.logistics.vo.LogisticsTrackVO;
import com.platform.module.logistics.mapper.LogisticsTraceDetailMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 物流跟踪服务实现
 *
 * @author system
 * @since 2026-01-26
 */
@Slf4j
@Service
public class LogisticsTrackServiceImpl extends ServiceImpl<LogisticsTrackMapper, LogisticsTrack>
        implements ILogisticsTrackService {

    @Autowired
    private IKdniaoApiService kdniaoApiService;

    @Autowired
    private ILogisticsCompanyService logisticsCompanyService;

    @Autowired
    private LogisticsTraceDetailMapper traceDetailMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LogisticsTrackVO queryTrack(LogisticsTrackQueryDTO queryDTO) {
        String trackingNo = queryDTO.getTrackingNo();
        String companyCode = queryDTO.getCompanyCode();

        // 1. 查询物流公司信息
        LogisticsCompany company = logisticsCompanyService.getByCode(companyCode);
        if (company == null) {
            throw new BusinessException("物流公司不存在: " + companyCode);
        }

        // 2. 调用快递鸟API查询
        LogisticsTrackVO trackVO = kdniaoApiService.queryTrack(trackingNo, companyCode);
        if (trackVO == null) {
            throw new BusinessException("查询物流失败");
        }

        // 3. 设置物流公司名称
        trackVO.setCompanyName(company.getCompanyName());

        // 4. 保存/更新到数据库
        saveOrUpdateTrace(trackVO, null);

        return trackVO;
    }

    @Override
    public LogisticsTrackVO getByTrackingNo(String trackingNo) {
        // 1. 查询主表
        LambdaQueryWrapper<LogisticsTrack> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogisticsTrack::getTrackingNo, trackingNo);
        wrapper.orderByDesc(LogisticsTrack::getLastUpdateTime);
        wrapper.last("LIMIT 1");

        LogisticsTrack trace = this.getOne(wrapper);
        if (trace == null) {
            throw new BusinessException("物流信息不存在: " + trackingNo);
        }

        // 2. 查询明细表
        LambdaQueryWrapper<LogisticsTraceDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(LogisticsTraceDetail::getTrackingNo, trackingNo);
        detailWrapper.orderByDesc(LogisticsTraceDetail::getTraceTime);

        List<LogisticsTraceDetail> details = traceDetailMapper.selectList(detailWrapper);

        // 3. 组装VO
        return convertToVO(trace, details);
    }

    @Override
    public LogisticsTrackVO getByDeliveryId(Long deliveryId) {
        // 1. 查询主表
        LambdaQueryWrapper<LogisticsTrack> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogisticsTrack::getDeliveryId, deliveryId);
        wrapper.orderByDesc(LogisticsTrack::getLastUpdateTime);
        wrapper.last("LIMIT 1");

        LogisticsTrack trace = this.getOne(wrapper);
        if (trace == null) {
            throw new BusinessException("物流信息不存在: deliveryId=" + deliveryId);
        }

        // 2. 查询明细表
        LambdaQueryWrapper<LogisticsTraceDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(LogisticsTraceDetail::getTrackingNo, trace.getTrackingNo());
        detailWrapper.orderByDesc(LogisticsTraceDetail::getTraceTime);

        List<LogisticsTraceDetail> details = traceDetailMapper.selectList(detailWrapper);

        // 3. 组装VO
        return convertToVO(trace, details);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean refreshTrack(String trackingNo) {
        try {
            // 1. 查询现有记录
            LambdaQueryWrapper<LogisticsTrack> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LogisticsTrack::getTrackingNo, trackingNo);
            wrapper.last("LIMIT 1");

            LogisticsTrack trace = this.getOne(wrapper);
            if (trace == null) {
                log.warn("物流信息不存在，无法刷新: {}", trackingNo);
                return false;
            }

            // 2. 调用快递鸟API查询最新数据
            LogisticsTrackVO trackVO = kdniaoApiService.queryTrack(trackingNo, trace.getCompanyCode());
            if (trackVO == null) {
                log.warn("查询快递鸟API失败: {}", trackingNo);
                return false;
            }

            // 3. 更新数据库
            saveOrUpdateTrace(trackVO, trace.getDeliveryId());

            log.info("刷新物流成功: {}", trackingNo);
            return true;

        } catch (Exception e) {
            log.error("刷新物流失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchRefreshTracks() {
        // 1. 查询所有未签收的物流单（状态!=DELIVERED）
        LambdaQueryWrapper<LogisticsTrack> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(LogisticsTrack::getLogisticsState, "DELIVERED");
        wrapper.ne(LogisticsTrack::getLogisticsState, "PROBLEM");
        wrapper.orderByDesc(LogisticsTrack::getLastUpdateTime);

        List<LogisticsTrack> traces = this.list(wrapper);

        int successCount = 0;

        // 2. 遍历刷新
        for (LogisticsTrack trace : traces) {
            try {
                boolean success = refreshTrack(trace.getTrackingNo());
                if (success) {
                    successCount++;
                }

                // 避免频繁调用API
                Thread.sleep(1000);

            } catch (Exception e) {
                log.error("批量刷新物流失败: {}", trace.getTrackingNo(), e);
            }
        }

        log.info("批量刷新物流完成: 总数={}, 成功={}", traces.size(), successCount);

        return successCount;
    }

    @Override
    public boolean subscribeTrack(String trackingNo, String companyCode) {
        try {
            // 调用快递鸟订阅接口
            boolean success = kdniaoApiService.subscribe(trackingNo, companyCode);

            if (success) {
                log.info("订阅物流推送成功: {}", trackingNo);
            } else {
                log.warn("订阅物流推送失败: {}", trackingNo);
            }

            return success;

        } catch (Exception e) {
            log.error("订阅物流推送异常: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 保存或更新物流轨迹
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateTrace(LogisticsTrackVO trackVO, Long deliveryId) {
        String trackingNo = trackVO.getTrackingNo();

        // 1. 查询是否存在
        LambdaQueryWrapper<LogisticsTrack> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogisticsTrack::getTrackingNo, trackingNo);
        wrapper.last("LIMIT 1");

        LogisticsTrack trace = this.getOne(wrapper);

        if (trace == null) {
            // 新增
            trace = new LogisticsTrack();
            trace.setDeliveryId(deliveryId);
            trace.setTrackingNo(trackingNo);
            trace.setCompanyCode(trackVO.getCompanyCode());
            trace.setCompanyName(trackVO.getCompanyName());
            trace.setCreatedTime(LocalDateTime.now());
        }

        // 2. 更新主表
        trace.setLogisticsState(trackVO.getLogisticsState());
        trace.setLogisticsStateDesc(trackVO.getLogisticsStateDesc());
        trace.setTraceContent(JSON.toJSONString(trackVO.getTraceList()));
        trace.setLastUpdateTime(LocalDateTime.now());

        if (trackVO.getTraceList() != null && !trackVO.getTraceList().isEmpty()) {
            LogisticsTrackVO.TraceItem latestTrace = trackVO.getTraceList().get(0);
            trace.setLastTraceTime(latestTrace.getTraceTime());
            trace.setLastTraceDesc(latestTrace.getTraceDesc());
        }

        this.saveOrUpdate(trace);

        // 3. 更新明细表（先删除旧数据）
        LambdaQueryWrapper<LogisticsTraceDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(LogisticsTraceDetail::getTrackingNo, trackingNo);
        traceDetailMapper.delete(detailWrapper);

        // 4. 插入新的明细数据
        if (trackVO.getTraceList() != null && !trackVO.getTraceList().isEmpty()) {
            for (LogisticsTrackVO.TraceItem item : trackVO.getTraceList()) {
                LogisticsTraceDetail detail = new LogisticsTraceDetail();
                detail.setTraceId(trace.getId());
                detail.setTrackingNo(trackingNo);
                detail.setTraceTime(item.getTraceTime());
                detail.setTraceStatus(trackVO.getLogisticsState());
                detail.setTraceDesc(item.getTraceDesc());
                detail.setTraceLocation(item.getTraceLocation());
                detail.setOperator(item.getOperator());
                detail.setCreatedTime(LocalDateTime.now());

                traceDetailMapper.insert(detail);
            }
        }
    }

    /**
     * 转换为VO
     */
    private LogisticsTrackVO convertToVO(LogisticsTrack trace, List<LogisticsTraceDetail> details) {
        LogisticsTrackVO vo = new LogisticsTrackVO();
        vo.setTrackingNo(trace.getTrackingNo());
        vo.setCompanyCode(trace.getCompanyCode());
        vo.setCompanyName(trace.getCompanyName());
        vo.setLogisticsState(trace.getLogisticsState());
        vo.setLogisticsStateDesc(trace.getLogisticsStateDesc());
        vo.setLastUpdateTime(trace.getLastUpdateTime());

        if (details != null && !details.isEmpty()) {
            List<LogisticsTrackVO.TraceItem> traceList = details.stream().map(detail -> {
                LogisticsTrackVO.TraceItem item = new LogisticsTrackVO.TraceItem();
                item.setTraceTime(detail.getTraceTime());
                item.setTraceDesc(detail.getTraceDesc());
                item.setTraceLocation(detail.getTraceLocation());
                item.setOperator(detail.getOperator());
                return item;
            }).collect(Collectors.toList());

            vo.setTraceList(traceList);
        } else {
            vo.setTraceList(new ArrayList<>());
        }

        return vo;
    }
}
