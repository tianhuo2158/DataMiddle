package com.platform.module.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.purchase.dto.ApproveRequestDTO;
import com.platform.module.purchase.dto.PurchaseRequestDTO;
import com.platform.module.purchase.dto.PurchaseRequestItemDTO;
import com.platform.module.purchase.entity.PurchaseRequest;
import com.platform.module.purchase.entity.PurchaseRequestItem;
import com.platform.module.purchase.mapper.PurchaseRequestItemMapper;
import com.platform.module.purchase.mapper.PurchaseRequestMapper;
import com.platform.module.purchase.service.PurchaseRequestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购申请单Service实现类
 */
@Slf4j
@Service
public class PurchaseRequestServiceImpl implements PurchaseRequestService {
    
    @Resource
    private PurchaseRequestMapper purchaseRequestMapper;
    
    @Resource
    private PurchaseRequestItemMapper requestItemMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseRequest createRequest(PurchaseRequestDTO dto) {
        log.info("创建采购申请单: {}", dto);
        
        // 1. 生成申请单号
        String requestNo = generateRequestNo();
        
        // 2. 创建申请单主表
        PurchaseRequest request = new PurchaseRequest();
        BeanUtils.copyProperties(dto, request);
        request.setRequestNo(requestNo);
        request.setRequestDate(LocalDateTime.now());
        request.setRequestStatus(0); // 待审批
        
        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            totalAmount = dto.getItems().stream()
                    .map(item -> item.getEstimatedAmount() != null ? item.getEstimatedAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        request.setTotalAmount(totalAmount);
        
        purchaseRequestMapper.insert(request);
        
        // 3. 创建明细
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (PurchaseRequestItemDTO itemDTO : dto.getItems()) {
                PurchaseRequestItem item = new PurchaseRequestItem();
                BeanUtils.copyProperties(itemDTO, item);
                item.setRequestId(request.getId());
                
                // 计算预估金额
                if (itemDTO.getRequestQuantity() != null && itemDTO.getEstimatedPrice() != null) {
                    BigDecimal amount = itemDTO.getRequestQuantity().multiply(itemDTO.getEstimatedPrice());
                    item.setEstimatedAmount(amount);
                }
                
                requestItemMapper.insert(item);
            }
        }
        
        log.info("采购申请单创建成功，单号: {}", requestNo);
        return request;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseRequest updateRequest(PurchaseRequestDTO dto) {
        log.info("更新采购申请单: {}", dto.getId());
        
        // 1. 检查申请单是否存在
        PurchaseRequest request = purchaseRequestMapper.selectById(dto.getId());
        if (request == null) {
            throw new RuntimeException("采购申请单不存在");
        }
        
        // 2. 检查状态（只有待审批状态才能修改）
        if (!request.isPending()) {
            throw new RuntimeException("只有待审批状态的申请单才能修改");
        }
        
        // 3. 更新主表
        BeanUtils.copyProperties(dto, request, "id", "requestNo", "requestDate");
        
        // 重新计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            totalAmount = dto.getItems().stream()
                    .map(item -> item.getEstimatedAmount() != null ? item.getEstimatedAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        request.setTotalAmount(totalAmount);
        
        purchaseRequestMapper.updateById(request);
        
        // 4. 删除旧明细
        LambdaQueryWrapper<PurchaseRequestItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseRequestItem::getRequestId, request.getId());
        requestItemMapper.delete(wrapper);
        
        // 5. 插入新明细
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (PurchaseRequestItemDTO itemDTO : dto.getItems()) {
                PurchaseRequestItem item = new PurchaseRequestItem();
                BeanUtils.copyProperties(itemDTO, item);
                item.setRequestId(request.getId());
                
                if (itemDTO.getRequestQuantity() != null && itemDTO.getEstimatedPrice() != null) {
                    BigDecimal amount = itemDTO.getRequestQuantity().multiply(itemDTO.getEstimatedPrice());
                    item.setEstimatedAmount(amount);
                }
                
                requestItemMapper.insert(item);
            }
        }
        
        log.info("采购申请单更新成功");
        return request;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRequest(Long requestId) {
        log.info("删除采购申请单: {}", requestId);
        
        PurchaseRequest request = purchaseRequestMapper.selectById(requestId);
        if (request == null) {
            throw new RuntimeException("采购申请单不存在");
        }
        
        if (!request.isPending()) {
            throw new RuntimeException("只有待审批状态的申请单才能删除");
        }
        
        // 逻辑删除
        purchaseRequestMapper.deleteById(requestId);
        
        log.info("采购申请单删除成功");
    }
    
    @Override
    public PurchaseRequestDTO getRequestDetail(Long requestId) {
        log.info("查询采购申请单详情: {}", requestId);
        
        PurchaseRequest request = purchaseRequestMapper.selectById(requestId);
        if (request == null) {
            throw new RuntimeException("采购申请单不存在");
        }
        
        PurchaseRequestDTO dto = new PurchaseRequestDTO();
        BeanUtils.copyProperties(request, dto);
        
        // 查询明细
        LambdaQueryWrapper<PurchaseRequestItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseRequestItem::getRequestId, requestId);
        List<PurchaseRequestItem> items = requestItemMapper.selectList(wrapper);
        
        if (items != null && !items.isEmpty()) {
            List<PurchaseRequestItemDTO> itemDTOs = items.stream().map(item -> {
                PurchaseRequestItemDTO itemDTO = new PurchaseRequestItemDTO();
                BeanUtils.copyProperties(item, itemDTO);
                return itemDTO;
            }).collect(Collectors.toList());
            dto.setItems(itemDTOs);
        }
        
        return dto;
    }
    
    @Override
    public Page<PurchaseRequest> listRequests(Integer requestStatus, Integer pageNum, Integer pageSize) {
        log.info("分页查询采购申请单列表，状态: {}, 页码: {}, 页大小: {}", requestStatus, pageNum, pageSize);
        
        Page<PurchaseRequest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PurchaseRequest> wrapper = new LambdaQueryWrapper<>();
        
        if (requestStatus != null) {
            wrapper.eq(PurchaseRequest::getRequestStatus, requestStatus);
        }
        
        wrapper.orderByDesc(PurchaseRequest::getCreatedTime);
        
        return purchaseRequestMapper.selectPage(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRequest(ApproveRequestDTO dto) {
        log.info("审批采购申请单: {}", dto);
        
        PurchaseRequest request = purchaseRequestMapper.selectById(dto.getRequestId());
        if (request == null) {
            throw new RuntimeException("采购申请单不存在");
        }
        
        if (!request.isPending()) {
            throw new RuntimeException("只有待审批状态的申请单才能审批");
        }
        
        // 更新审批信息
        request.setApprover(dto.getApprover());
        request.setApproveTime(LocalDateTime.now());
        request.setApproveRemark(dto.getApproveRemark());
        
        if (dto.getApproveResult() == 1) {
            // 审批通过
            request.setRequestStatus(1);
            log.info("采购申请单审批通过");
        } else if (dto.getApproveResult() == 2) {
            // 审批拒绝
            request.setRequestStatus(2);
            log.info("采购申请单审批拒绝");
        } else {
            throw new RuntimeException("无效的审批结果");
        }
        
        purchaseRequestMapper.updateById(request);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRequest(Long requestId) {
        log.info("取消采购申请单: {}", requestId);
        
        PurchaseRequest request = purchaseRequestMapper.selectById(requestId);
        if (request == null) {
            throw new RuntimeException("采购申请单不存在");
        }
        
        if (!request.isPending() && !request.isApproved()) {
            throw new RuntimeException("只有待审批或已审批状态的申请单才能取消");
        }
        
        request.setRequestStatus(3);
        purchaseRequestMapper.updateById(request);
        
        log.info("采购申请单取消成功");
    }
    
    @Override
    public String generateRequestNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询当天最大的序号
        LambdaQueryWrapper<PurchaseRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PurchaseRequest::getRequestNo, "PR" + date)
                .orderByDesc(PurchaseRequest::getRequestNo)
                .last("LIMIT 1");
        
        PurchaseRequest lastRequest = purchaseRequestMapper.selectOne(wrapper);
        
        int sequence = 1;
        if (lastRequest != null && lastRequest.getRequestNo() != null) {
            String lastNo = lastRequest.getRequestNo();
            String lastSeq = lastNo.substring(lastNo.length() - 3);
            sequence = Integer.parseInt(lastSeq) + 1;
        }
        
        return String.format("PR%s%03d", date, sequence);
    }
}
