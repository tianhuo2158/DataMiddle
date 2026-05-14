package com.platform.module.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.system.dto.EntityDTO;
import com.platform.module.system.vo.EntityVO;

import java.util.List;

/**
 * 法人主体服务接口
 *
 * @author platform
 * @since 2026-01-02
 */
public interface EntityService extends IService<com.platform.module.system.entity.Entity> {

    /**
     * 分页查询法人主体列表
     */
    IPage<EntityVO> pageList(Page<com.platform.module.system.entity.Entity> page, String entityName, Integer entityType, Integer status);

    /**
     * 查询所有启用的法人主体
     */
    List<EntityVO> listEnabled();

    /**
     * 根据ID查询法人主体详情
     */
    EntityVO getDetailById(Long id);

    /**
     * 创建法人主体
     */
    Long createEntity(EntityDTO dto);

    /**
     * 更新法人主体
     */
    boolean updateEntity(EntityDTO dto);

    /**
     * 删除法人主体
     */
    boolean deleteEntity(Long id);

    /**
     * 根据法人主体编码查询
     */
    EntityVO getByEntityCode(String entityCode);
}
