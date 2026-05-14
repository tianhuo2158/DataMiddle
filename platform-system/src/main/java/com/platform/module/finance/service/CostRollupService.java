package com.platform.module.finance.service;

import com.platform.module.finance.entity.CostRollupResult;
import com.platform.module.finance.vo.CostRollupDetailVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 成本卷积服务接口
 *
 * @author platform
 * @since 2026-01-15
 */
public interface CostRollupService {

    /**
     * 计算商品成本卷积
     *
     * @param productId       商品ID
     * @param legalEntityId   法人主体ID
     * @param calculationDate 计算日期
     * @return 成本卷积结果
     */
    CostRollupResult calculateProductCost(Long productId, Long legalEntityId, LocalDate calculationDate);

    /**
     * 查询成本卷积详情
     *
     * @param productId      商品ID
     * @param legalEntityId  法人主体ID
     * @return 成本卷积详情
     */
    CostRollupDetailVO getCostRollupDetail(Long productId, Long legalEntityId);

    /**
     * 批量计算成本卷积
     *
     * @param legalEntityId   法人主体ID
     * @param productIdList   商品ID列表(为空则计算全部)
     * @return 批量计算结果
     */
    BatchCalculationResult batchCalculate(Long legalEntityId, List<Long> productIdList);

    /**
     * 批量计算结果
     */
    class BatchCalculationResult {
        private Integer totalCount;
        private Integer successCount;
        private Integer failCount;
        private List<String> errorMessages;

        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public Integer getSuccessCount() {
            return successCount;
        }

        public void setSuccessCount(Integer successCount) {
            this.successCount = successCount;
        }

        public Integer getFailCount() {
            return failCount;
        }

        public void setFailCount(Integer failCount) {
            this.failCount = failCount;
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }

        public void setErrorMessages(List<String> errorMessages) {
            this.errorMessages = errorMessages;
        }
    }
}
