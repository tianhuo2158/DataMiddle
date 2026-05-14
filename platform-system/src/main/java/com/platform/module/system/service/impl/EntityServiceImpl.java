package com.platform.module.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.system.dto.EntityDTO;
import com.platform.module.system.mapper.EntityMapper;
import com.platform.module.system.service.EntityService;
import com.platform.module.system.vo.EntityVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 法人主体服务实现类
 *
 * @author platform
 * @since 2026-01-02
 */
@Slf4j
@Service
public class EntityServiceImpl extends ServiceImpl<EntityMapper, com.platform.module.system.entity.Entity> implements EntityService {

    // 主体类型映射
    private static final Map<Integer, String> ENTITY_TYPE_MAP = new HashMap<>();
    // 状态映射
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();

    static {
        ENTITY_TYPE_MAP.put(1, "生产型");
        ENTITY_TYPE_MAP.put(2, "贸易型");

        STATUS_MAP.put(0, "停用");
        STATUS_MAP.put(1, "启用");
    }

    @Override
    public IPage<EntityVO> pageList(Page<com.platform.module.system.entity.Entity> page, String entityName, Integer entityType, Integer status) {
        LambdaQueryWrapper<com.platform.module.system.entity.Entity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(entityName), com.platform.module.system.entity.Entity::getEntityName, entityName)
                .eq(entityType != null, com.platform.module.system.entity.Entity::getEntityType, entityType)
                .eq(status != null, com.platform.module.system.entity.Entity::getStatus, status)
                .orderByDesc(com.platform.module.system.entity.Entity::getCreateTime);

        IPage<com.platform.module.system.entity.Entity> entityPage = this.page(page, wrapper);
        return entityPage.convert(this::convertToVO);
    }

    @Override
    public List<EntityVO> listEnabled() {
        LambdaQueryWrapper<com.platform.module.system.entity.Entity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(com.platform.module.system.entity.Entity::getStatus, 1)
                .orderByAsc(com.platform.module.system.entity.Entity::getEntityCode);

        List<com.platform.module.system.entity.Entity> entities = this.list(wrapper);
        return entities.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public EntityVO getDetailById(Long id) {
        com.platform.module.system.entity.Entity entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("法人主体不存在");
        }
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createEntity(EntityDTO dto) {
        // 校验法人主体编码是否已存在
        LambdaQueryWrapper<com.platform.module.system.entity.Entity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(com.platform.module.system.entity.Entity::getEntityCode, dto.getEntityCode());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("法人主体编码已存在");
        }

        // 转换并保存
        com.platform.module.system.entity.Entity entity = BeanUtil.copyProperties(dto, com.platform.module.system.entity.Entity.class);
        entity.setStatus(1); // 默认启用
        entity.setCreateBy("admin");

        boolean success = this.save(entity);
        if (!success) {
            throw new BusinessException("创建法人主体失败");
        }

        log.info("创建法人主体成功, 法人主体ID: {}, 法人主体编码: {}", entity.getId(), entity.getEntityCode());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateEntity(EntityDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("法人主体ID不能为空");
        }

        // 校验法人主体是否存在
        com.platform.module.system.entity.Entity existEntity = this.getById(dto.getId());
        if (existEntity == null) {
            throw new BusinessException("法人主体不存在");
        }

        // 如果修改了法人主体编码,校验新编码是否已存在
        if (!existEntity.getEntityCode().equals(dto.getEntityCode())) {
            LambdaQueryWrapper<com.platform.module.system.entity.Entity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(com.platform.module.system.entity.Entity::getEntityCode, dto.getEntityCode())
                    .ne(com.platform.module.system.entity.Entity::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("法人主体编码已存在");
            }
        }

        // 更新
        com.platform.module.system.entity.Entity entity = BeanUtil.copyProperties(dto, com.platform.module.system.entity.Entity.class);
        entity.setUpdateBy("admin");

        boolean success = this.updateById(entity);
        if (success) {
            log.info("更新法人主体成功, 法人主体ID: {}, 法人主体编码: {}", entity.getId(), entity.getEntityCode());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteEntity(Long id) {
        com.platform.module.system.entity.Entity entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("法人主体不存在");
        }

        // 这里可以添加业务校验,如:是否有关联的仓库、订单等

        boolean success = this.removeById(id);
        if (success) {
            log.info("删除法人主体成功, 法人主体ID: {}, 法人主体编码: {}", id, entity.getEntityCode());
        }
        return success;
    }

    @Override
    public EntityVO getByEntityCode(String entityCode) {
        LambdaQueryWrapper<com.platform.module.system.entity.Entity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(com.platform.module.system.entity.Entity::getEntityCode, entityCode);
        com.platform.module.system.entity.Entity entity = this.getOne(wrapper);
        if (entity == null) {
            throw new BusinessException("法人主体不存在");
        }
        return convertToVO(entity);
    }

    /**
     * 转换为VO
     */
    private EntityVO convertToVO(com.platform.module.system.entity.Entity entity) {
        EntityVO vo = BeanUtil.copyProperties(entity, EntityVO.class);
        // 设置类型名称
        vo.setEntityTypeName(ENTITY_TYPE_MAP.get(entity.getEntityType()));
        // 设置状态名称
        vo.setStatusName(STATUS_MAP.get(entity.getStatus()));
        return vo;
    }
}
