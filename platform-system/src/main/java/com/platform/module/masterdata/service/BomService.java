package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.dto.BomDTO;
import com.platform.module.masterdata.entity.Bom;
import com.platform.module.masterdata.vo.BomVO;

import java.util.List;
import java.util.Map;

/**
 * BOM服务接口
 *
 * @author platform
 * @since 2026-01-02
 */
public interface BomService extends IService<Bom> {

    /**
     * 分页查询BOM列表
     */
    IPage<BomVO> pageList(Page<Bom> page, String productName, Integer status);

    /**
     * 根据ID查询BOM详情(包含明细)
     */
    BomVO getDetailById(Long id);

    /**
     * 创建BOM(包含明细)
     */
    Long createBom(BomDTO dto);

    /**
     * 更新BOM(包含明细)
     */
    boolean updateBom(BomDTO dto);

    /**
     * 删除BOM(包含明细)
     */
    boolean deleteBom(Long id);

    /**
     * 根据BOM编码查询
     */
    BomVO getByBomCode(String bomCode);

    /**
     * 根据成品ID查询BOM
     */
    BomVO getByProductId(Long productId);

    /**
     * 从云牧联ERP生产库商品数据构建BOM物料清单
     * <p>
     * 构建逻辑：
     *   - 以 sCPSX=01（成品/半成品）的商品作为BOM主表（成品）
     *   - 以 sCPSX=02（原材料）的商品作为BOM明细（原料）
     *   - 同一 sCPFL 分类下的成品与原料建立关联
     *   - 已存在的BOM（按productCode去重）跳过
     *
     * @param rows      从生产库读取的tb_SPJCB数据行
     * @param productMap 本地商品编码→ID映射（productCode→Product.id）
     * @return 导入结果统计
     */
    Map<String, Integer> importFromProduction(List<Map<String, Object>> rows, Map<String, Long> productMap);
}
