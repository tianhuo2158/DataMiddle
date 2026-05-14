package com.platform.module.masterdata.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.masterdata.dto.BomDTO;
import com.platform.module.masterdata.dto.BomDetailDTO;
import com.platform.module.masterdata.entity.Bom;
import com.platform.module.masterdata.entity.BomDetail;
import com.platform.module.masterdata.mapper.BomDetailMapper;
import com.platform.module.masterdata.mapper.BomMapper;
import com.platform.module.masterdata.service.BomService;
import com.platform.module.masterdata.vo.BomDetailVO;
import com.platform.module.masterdata.vo.BomVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * BOM服务实现类
 *
 * @author platform
 * @since 2026-01-02
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BomServiceImpl extends ServiceImpl<BomMapper, Bom> implements BomService {

    private final BomDetailMapper bomDetailMapper;

    // 原料类型映射
    private static final Map<Integer, String> MATERIAL_TYPE_MAP = new HashMap<>();
    // 状态映射
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();

    static {
        MATERIAL_TYPE_MAP.put(1, "原料");
        MATERIAL_TYPE_MAP.put(2, "半成品");
        MATERIAL_TYPE_MAP.put(4, "耗材");

        STATUS_MAP.put(0, "停用");
        STATUS_MAP.put(1, "启用");
    }

    @Override
    public IPage<BomVO> pageList(Page<Bom> page, String productName, Integer status) {
        LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(productName), Bom::getProductName, productName)
                .eq(status != null, Bom::getStatus, status)
                .orderByDesc(Bom::getCreateTime);

        IPage<Bom> bomPage = this.page(page, wrapper);
        return bomPage.convert(this::convertToVO);
    }

    @Override
    public BomVO getDetailById(Long id) {
        Bom bom = this.getById(id);
        if (bom == null) {
            throw new BusinessException("BOM不存在");
        }

        BomVO vo = convertToVO(bom);
        // 查询明细
        vo.setDetails(getBomDetails(id));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBom(BomDTO dto) {
        // 校验BOM编码是否已存在
        LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bom::getBomCode, dto.getBomCode());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("BOM编码已存在");
        }

        // 保存主表
        Bom bom = BeanUtil.copyProperties(dto, Bom.class);
        bom.setStatus(1); // 默认启用

        boolean success = this.save(bom);
        if (!success) {
            throw new BusinessException("创建BOM失败");
        }

        // 保存明细
        if (CollUtil.isNotEmpty(dto.getDetails())) {
            saveBomDetails(bom.getId(), bom.getBomCode(), dto.getDetails());
        }

        log.info("创建BOM成功, BOM ID: {}, BOM编码: {}", bom.getId(), bom.getBomCode());
        return bom.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBom(BomDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("BOM ID不能为空");
        }

        // 校验BOM是否存在
        Bom existBom = this.getById(dto.getId());
        if (existBom == null) {
            throw new BusinessException("BOM不存在");
        }

        // 如果修改了BOM编码,校验新编码是否已存在
        if (!existBom.getBomCode().equals(dto.getBomCode())) {
            LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Bom::getBomCode, dto.getBomCode())
                    .ne(Bom::getId, dto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("BOM编码已存在");
            }
        }

        // 更新主表
        Bom bom = BeanUtil.copyProperties(dto, Bom.class);

        boolean success = this.updateById(bom);
        if (!success) {
            throw new BusinessException("更新BOM失败");
        }

        // 删除旧明细
        LambdaQueryWrapper<BomDetail> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(BomDetail::getBomId, dto.getId());
        bomDetailMapper.delete(deleteWrapper);

        // 保存新明细
        if (CollUtil.isNotEmpty(dto.getDetails())) {
            saveBomDetails(bom.getId(), bom.getBomCode(), dto.getDetails());
        }

        log.info("更新BOM成功, BOM ID: {}, BOM编码: {}", bom.getId(), bom.getBomCode());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBom(Long id) {
        Bom bom = this.getById(id);
        if (bom == null) {
            throw new BusinessException("BOM不存在");
        }

        // 删除主表
        boolean success = this.removeById(id);
        if (!success) {
            throw new BusinessException("删除BOM失败");
        }

        // 删除明细
        LambdaQueryWrapper<BomDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BomDetail::getBomId, id);
        bomDetailMapper.delete(wrapper);

        log.info("删除BOM成功, BOM ID: {}, BOM编码: {}", id, bom.getBomCode());
        return true;
    }

    @Override
    public BomVO getByBomCode(String bomCode) {
        LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bom::getBomCode, bomCode);
        Bom bom = this.getOne(wrapper);
        if (bom == null) {
            throw new BusinessException("BOM不存在");
        }

        BomVO vo = convertToVO(bom);
        // 查询明细
        vo.setDetails(getBomDetails(bom.getId()));
        return vo;
    }

    @Override
    public BomVO getByProductId(Long productId) {
        LambdaQueryWrapper<Bom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bom::getProductId, productId);
        Bom bom = this.getOne(wrapper);
        if (bom == null) {
            throw new BusinessException("该成品没有配置BOM");
        }

        BomVO vo = convertToVO(bom);
        // 查询明细
        vo.setDetails(getBomDetails(bom.getId()));
        return vo;
    }

    /**
     * 保存BOM明细
     */
    private void saveBomDetails(Long bomId, String bomCode, List<BomDetailDTO> detailDTOs) {
        List<BomDetail> details = detailDTOs.stream().map(dto -> {
            BomDetail detail = BeanUtil.copyProperties(dto, BomDetail.class);
            detail.setBomId(bomId);
            detail.setBomCode(bomCode);
            return detail;
        }).collect(Collectors.toList());

        details.forEach(bomDetailMapper::insert);
    }

    /**
     * 查询BOM明细
     */
    private List<BomDetailVO> getBomDetails(Long bomId) {
        LambdaQueryWrapper<BomDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BomDetail::getBomId, bomId)
                .orderByAsc(BomDetail::getId);

        List<BomDetail> details = bomDetailMapper.selectList(wrapper);
        return details.stream().map(this::convertDetailToVO).collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private BomVO convertToVO(Bom bom) {
        BomVO vo = BeanUtil.copyProperties(bom, BomVO.class);
        // 设置状态名称
        vo.setStatusName(STATUS_MAP.get(bom.getStatus()));
        return vo;
    }

    /**
     * 转换明细为VO
     */
    private BomDetailVO convertDetailToVO(BomDetail detail) {
        BomDetailVO vo = BeanUtil.copyProperties(detail, BomDetailVO.class);
        // 设置原料类型名称
        vo.setMaterialTypeName(MATERIAL_TYPE_MAP.get(detail.getMaterialType()));
        return vo;
    }

    /**
     * 从云牧联ERP生产库商品数据构建BOM物料清单
     * <p>
     * 构建规则：
     *   sCPSX = "01" → 成品/半成品（作为BOM的成品行）
     *   sCPSX = "02" → 原材料（作为BOM明细中的原料）
     *   sCPSX = "03" → 耗材（BOM明细中type=4）
     *   同一 sCPFL（二级分类）下的原材料 → 归属到该分类的成品BOM中
     * <p>
     * 若找不到对应成品，则以sCPFL为键创建"虚拟成品"BOM
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> importFromProduction(List<Map<String, Object>> rows,
                                                      Map<String, Long> productMap) {
        int newBom = 0;
        int skipBom = 0;

        if (rows == null || rows.isEmpty()) {
            return Map.of("new", 0, "skip", 0, "total", 0);
        }

        // ── 按 sCPFL 分组所有商品 ────────────────────────────────────
        // key = sCPFL, value = 该分类下所有商品行
        Map<String, List<Map<String, Object>>> byFl = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String fl = str(row.get("sCPFL"));
            if (!fl.isEmpty()) {
                byFl.computeIfAbsent(fl, k -> new ArrayList<>()).add(row);
            }
        }

        // ── 查询已存在的BOM编码（去重用）────────────────────────────
        List<Bom> existBoms = this.list(new LambdaQueryWrapper<Bom>()
                .select(Bom::getProductCode));
        Set<String> existProductCodes = existBoms.stream()
                .map(Bom::getProductCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // ── 按分类处理，每个分类生成一条BOM ─────────────────────────
        for (Map.Entry<String, List<Map<String, Object>>> entry : byFl.entrySet()) {
            String fl = entry.getKey();
            List<Map<String, Object>> flRows = entry.getValue();

            // 找出成品（sCPSX=01）和原料（sCPSX=02）
            List<Map<String, Object>> finishedGoods = flRows.stream()
                    .filter(r -> "01".equals(str(r.get("sCPSX"))))
                    .collect(Collectors.toList());
            List<Map<String, Object>> rawMaterials = flRows.stream()
                    .filter(r -> "02".equals(str(r.get("sCPSX"))))
                    .collect(Collectors.toList());
            List<Map<String, Object>> consumables = flRows.stream()
                    .filter(r -> "03".equals(str(r.get("sCPSX"))))
                    .collect(Collectors.toList());

            // 没有原料则跳过（BOM至少需要1个原料）
            if (rawMaterials.isEmpty() && consumables.isEmpty()) {
                continue;
            }

            // 确定成品：优先用找到的成品，没有则用分类第一条商品作为成品
            Map<String, Object> productRow = finishedGoods.isEmpty() ? flRows.get(0) : finishedGoods.get(0);
            String productCode = str(productRow.get("sCPBM"));
            String productName = str(productRow.get("sCPMC"));

            // 已存在则跳过
            if (existProductCodes.contains(productCode)) {
                skipBom++;
                continue;
            }

            // 获取本地商品ID
            Long productId = productMap.get(productCode);

            // 构建BOM主表
            String bomCode = "BOM-" + fl + "-" + productCode;
            Bom bom = new Bom();
            bom.setBomCode(bomCode);
            bom.setProductCode(productCode);
            bom.setProductName(productName);
            bom.setProductId(productId);
            bom.setVersion("V1.0");
            bom.setBomVersion(1);
            bom.setStatus(1);
            this.save(bom);
            existProductCodes.add(productCode);

            // 构建BOM明细
            int seq = 1;
            // 添加原料
            for (Map<String, Object> mat : rawMaterials) {
                String matCode = str(mat.get("sCPBM"));
                if (matCode.equals(productCode)) continue; // 跳过自身
                BomDetail detail = new BomDetail();
                detail.setBomId(bom.getId());
                detail.setBomCode(bomCode);
                detail.setMaterialCode(matCode);
                detail.setMaterialName(str(mat.get("sCPMC")));
                detail.setMaterialId(productMap.get(matCode));
                detail.setMaterialType(1); // 原料
                detail.setQuantity(BigDecimal.ONE);
                detail.setUnit(str(mat.get("sJLDW")));
                detail.setLossRate(BigDecimal.ZERO);
                detail.setSequence(seq++);
                detail.setStatus(1);
                bomDetailMapper.insert(detail);
            }
            // 添加耗材
            for (Map<String, Object> con : consumables) {
                String conCode = str(con.get("sCPBM"));
                if (conCode.equals(productCode)) continue;
                BomDetail detail = new BomDetail();
                detail.setBomId(bom.getId());
                detail.setBomCode(bomCode);
                detail.setMaterialCode(conCode);
                detail.setMaterialName(str(con.get("sCPMC")));
                detail.setMaterialId(productMap.get(conCode));
                detail.setMaterialType(4); // 耗材
                detail.setQuantity(BigDecimal.ONE);
                detail.setUnit(str(con.get("sJLDW")));
                detail.setLossRate(BigDecimal.ZERO);
                detail.setSequence(seq++);
                detail.setStatus(1);
                bomDetailMapper.insert(detail);
            }

            newBom++;
            log.info("导入BOM: bomCode={}, product={}, 原料{}条, 耗材{}条",
                    bomCode, productCode, rawMaterials.size(), consumables.size());
        }

        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("new", newBom);
        result.put("skip", skipBom);
        result.put("total", newBom + skipBom);
        log.info("BOM导入完成: 新增={}, 跳过={}", newBom, skipBom);
        return result;
    }

    /** 安全取字符串值 */
    private String str(Object val) {
        if (val == null) return "";
        return val.toString().trim();
    }
}
