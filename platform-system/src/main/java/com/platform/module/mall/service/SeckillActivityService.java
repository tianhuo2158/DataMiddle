package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.SeckillActivity;

import java.util.List;

public interface SeckillActivityService extends IService<SeckillActivity> {

    /** 查询正在进行中的秒杀场次 */
    List<SeckillActivity> getActiveSeckills();

    /** 查询即将开始的秒杀场次 */
    List<SeckillActivity> getUpcomingSeckills();

    /** 查询全部秒杀（管理端分页） */
    com.baomidou.mybatisplus.core.metadata.IPage<SeckillActivity> pageSeckills(int pageNum, int pageSize);

    /** 创建秒杀场次 */
    SeckillActivity createSeckill(SeckillActivity seckill);

    /** 激活秒杀（UPCOMING -> ACTIVE，同步初始化Redis库存） */
    void activateSeckill(Long id);

    /** 结束秒杀（ACTIVE -> ENDED，清理Redis库存Key） */
    void endSeckill(Long id);
}
