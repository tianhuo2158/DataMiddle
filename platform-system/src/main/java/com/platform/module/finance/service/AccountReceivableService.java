package com.platform.module.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.finance.dto.AccountReceivableQueryDTO;
import com.platform.module.finance.dto.CollectionRecordDTO;
import com.platform.module.finance.entity.AccountReceivable;
import com.platform.module.finance.vo.AccountReceivableDetailVO;
import com.platform.module.finance.vo.ReceivableAgingVO;

import java.util.List;

/**
 * 应收账款服务接口
 *
 * @author platform
 * @since 2026-03-27
 */
public interface AccountReceivableService extends IService<AccountReceivable> {

    /**
     * 分页查询应收账款
     */
    IPage<AccountReceivable> pageList(Page<AccountReceivable> page, AccountReceivableQueryDTO query);

    /**
     * 获取应收账款详情（含收款记录）
     */
    AccountReceivableDetailVO getDetail(Long id);

    /**
     * 登记收款
     */
    void recordCollection(CollectionRecordDTO dto);

    /**
     * 刷新逾期状态
     */
    int refreshOverdueStatus();

    /**
     * 账龄分析
     */
    ReceivableAgingVO agingAnalysis(Long legalEntityId);

    /**
     * 客户对账单（查未结清账款）
     */
    List<AccountReceivable> customerReconcile(Long customerId, Long legalEntityId);

    /**
     * 核销应收账款
     */
    void writeOff(Long id, String remark);

    /**
     * 取消应收账款
     */
    void cancel(Long id, String reason);
}
