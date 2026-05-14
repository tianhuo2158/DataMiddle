package com.platform.module.quality.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.quality.entity.UnqualifiedProduct;

/**
 * 不合格品处理Service接口
 */
public interface IUnqualifiedProductService extends IService<UnqualifiedProduct> {

    /**
     * 创建不合格品记录
     * @param unqualifiedProduct 不合格品信息
     * @return 不合格品记录
     */
    UnqualifiedProduct createUnqualifiedProduct(UnqualifiedProduct unqualifiedProduct);

    /**
     * 处理不合格品
     * @param unqualifiedId 不合格品ID
     * @param handlingMethod 处理方式:1返工,2报废,3让步接收,4退货
     * @param handlerId 处理人ID
     * @param handlerName 处理人姓名
     * @param handlingResult 处理结果
     */
    void handleUnqualifiedProduct(Long unqualifiedId, Integer handlingMethod, 
                                   Long handlerId, String handlerName, String handlingResult);
}
