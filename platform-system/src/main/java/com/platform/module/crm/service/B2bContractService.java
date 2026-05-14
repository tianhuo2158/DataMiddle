package com.platform.module.crm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.crm.entity.B2bContract;

import java.util.List;

/**
 * B2B合同服务接口
 */
public interface B2bContractService extends IService<B2bContract> {

    /** 分页查询合同列表 */
    IPage<B2bContract> pageList(Page<B2bContract> page, Long customerId,
                                 Integer status, Integer contractType, String keyword);

    /** 创建合同 */
    Long createContract(B2bContract contract);

    /** 更新合同 */
    boolean updateContract(B2bContract contract);

    /** 终止合同 */
    boolean terminateContract(Long id, String reason);

    /** 续签合同（生成新合同关联原合同） */
    Long renewContract(Long id);

    /** 查询即将到期合同（指定天数内） */
    List<B2bContract> queryExpiringContracts(int days);

    /** 更新合同履约进度 */
    boolean updateFulfillment(Long id, java.math.BigDecimal amount);
}
