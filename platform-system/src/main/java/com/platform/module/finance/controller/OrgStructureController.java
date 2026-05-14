package com.platform.module.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.result.Result;
import com.platform.module.finance.dto.OrgStructureSaveDTO;
import com.platform.module.finance.entity.OrgCompany;
import com.platform.module.finance.entity.OrgMember;
import com.platform.module.finance.entity.OrgPlatform;
import com.platform.module.finance.mapper.OrgCompanyMapper;
import com.platform.module.finance.mapper.OrgMemberMapper;
import com.platform.module.finance.mapper.OrgPlatformMapper;
import com.platform.module.finance.vo.OrgStructureVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Tag(name = "组织架构管理")
@RestController
@RequestMapping("/finance/org-structure")
@RequiredArgsConstructor
public class OrgStructureController {

    private final OrgPlatformMapper platformMapper;
    private final OrgCompanyMapper companyMapper;
    private final OrgMemberMapper memberMapper;

    /**
     * 查询完整组织架构树
     */
    @Operation(summary = "查询完整组织架构")
    @GetMapping("/list")
    public Result<List<OrgStructureVO.PlatformVO>> list() {
        // 查所有平台
        List<OrgPlatform> platforms = platformMapper.selectList(
                new LambdaQueryWrapper<OrgPlatform>().orderByAsc(OrgPlatform::getSortOrder));

        // 查所有公司
        List<OrgCompany> companies = companyMapper.selectList(
                new LambdaQueryWrapper<OrgCompany>().orderByAsc(OrgCompany::getSortOrder));

        // 查所有成员
        List<OrgMember> members = memberMapper.selectList(
                new LambdaQueryWrapper<OrgMember>().orderByAsc(OrgMember::getSortOrder));

        // 按 companyId 分组
        Map<String, List<OrgMember>> membersByCompany = members.stream()
                .collect(Collectors.groupingBy(OrgMember::getCompanyId));

        // 按 platformId 分组
        Map<String, List<OrgCompany>> companiesByPlatform = companies.stream()
                .collect(Collectors.groupingBy(OrgCompany::getPlatformId));

        // 组装树
        List<OrgStructureVO.PlatformVO> result = platforms.stream().map(p -> {
            OrgStructureVO.PlatformVO pvo = new OrgStructureVO.PlatformVO();
            pvo.setId(p.getId());
            pvo.setCode(p.getCode());
            pvo.setName(p.getName());

            List<OrgCompany> pCompanies = companiesByPlatform.getOrDefault(p.getId(), Collections.emptyList());
            List<OrgStructureVO.CompanyVO> companyVOs = pCompanies.stream().map(c -> {
                OrgStructureVO.CompanyVO cvo = new OrgStructureVO.CompanyVO();
                cvo.setId(c.getId());
                cvo.setCode(c.getCode());
                cvo.setName(c.getName());
                cvo.setType(c.getType());
                cvo.setBusiness(c.getBusiness());

                List<OrgMember> cMembers = membersByCompany.getOrDefault(c.getId(), Collections.emptyList());

                cvo.setLegalPersons(cMembers.stream()
                        .filter(m -> "legal".equals(m.getRole()))
                        .map(OrgStructureController::toMemberVO)
                        .collect(Collectors.toList()));

                cvo.setShareholders(cMembers.stream()
                        .filter(m -> "shareholder".equals(m.getRole()))
                        .map(OrgStructureController::toMemberVO)
                        .collect(Collectors.toList()));

                return cvo;
            }).collect(Collectors.toList());

            pvo.setCompanies(companyVOs);
            return pvo;
        }).collect(Collectors.toList());

        return Result.success("查询成功", result);
    }

    /**
     * 保存完整组织架构（全量替换）
     */
    @Operation(summary = "保存完整组织架构（整体提交）")
    @PostMapping("/save")
    @Transactional
    public Result<Void> save(@RequestBody OrgStructureSaveDTO dto) {
        if (dto.getPlatforms() == null || dto.getPlatforms().isEmpty()) {
            return Result.fail("数据不能为空");
        }

        // 收集本次提交的所有公司ID和平台ID
        Set<String> platformIds = new HashSet<>();
        Set<String> companyIds = new HashSet<>();

        for (OrgStructureSaveDTO.PlatformDTO p : dto.getPlatforms()) {
            platformIds.add(p.getId());
            if (p.getCompanies() != null) {
                for (OrgStructureSaveDTO.CompanyDTO c : p.getCompanies()) {
                    companyIds.add(c.getId());
                }
            }
        }

        // 清除所有成员，重新插入
        memberMapper.delete(new LambdaQueryWrapper<OrgMember>()
                .in(OrgMember::getCompanyId, companyIds));

        int memberOrder = 0;
        for (OrgStructureSaveDTO.PlatformDTO p : dto.getPlatforms()) {
            // 更新或插入平台
            OrgPlatform platform = platformMapper.selectById(p.getId());
            if (platform != null) {
                platform.setCode(p.getCode());
                platform.setName(p.getName());
                platformMapper.updateById(platform);
            } else {
                platform = new OrgPlatform();
                platform.setId(p.getId());
                platform.setCode(p.getCode());
                platform.setName(p.getName());
                platform.setSortOrder(memberOrder++);
                platformMapper.insert(platform);
            }

            if (p.getCompanies() == null) continue;

            int companyOrder = 0;
            for (OrgStructureSaveDTO.CompanyDTO c : p.getCompanies()) {
                // 更新或插入公司
                OrgCompany company = companyMapper.selectById(c.getId());
                if (company != null) {
                    company.setCode(c.getCode());
                    company.setName(c.getName());
                    company.setType(c.getType());
                    company.setBusiness(c.getBusiness());
                    company.setSortOrder(companyOrder++);
                    companyMapper.updateById(company);
                } else {
                    company = new OrgCompany();
                    company.setId(c.getId());
                    company.setPlatformId(p.getId());
                    company.setCode(c.getCode());
                    company.setName(c.getName());
                    company.setType(c.getType());
                    company.setBusiness(c.getBusiness());
                    company.setSortOrder(companyOrder++);
                    companyMapper.insert(company);
                }

                // 插入法人
                if (c.getLegalPersons() != null) {
                    int so = 0;
                    for (OrgStructureSaveDTO.MemberDTO m : c.getLegalPersons()) {
                        OrgMember member = new OrgMember();
                        member.setCompanyId(c.getId());
                        member.setPlatformId(p.getId());
                        member.setName(m.getName());
                        member.setRole("legal");
                        member.setRatio(m.getRatio());
                        member.setRemark(m.getRemark());
                        member.setSortOrder(so++);
                        memberMapper.insert(member);
                    }
                }

                // 插入股东
                if (c.getShareholders() != null) {
                    int so = 0;
                    for (OrgStructureSaveDTO.MemberDTO m : c.getShareholders()) {
                        OrgMember member = new OrgMember();
                        member.setCompanyId(c.getId());
                        member.setPlatformId(p.getId());
                        member.setName(m.getName());
                        member.setRole("shareholder");
                        member.setRatio(m.getRatio());
                        member.setRemark(m.getRemark());
                        member.setSortOrder(so++);
                        memberMapper.insert(member);
                    }
                }
            }
        }

        log.info("组织架构保存成功，平台数: {}, 公司数: {}", platformIds.size(), companyIds.size());
        return Result.success("保存成功", null);
    }

    /**
     * 删除公司（及其所有成员）
     */
    @Operation(summary = "删除公司")
    @DeleteMapping("/company/{companyId}")
    @Transactional
    public Result<Void> deleteCompany(@PathVariable String companyId) {
        memberMapper.delete(new LambdaQueryWrapper<OrgMember>()
                .eq(OrgMember::getCompanyId, companyId));
        companyMapper.deleteById(companyId);
        return Result.success("删除成功", null);
    }

    // ===== 私有辅助方法 =====

    private static OrgStructureVO.MemberVO toMemberVO(OrgMember m) {
        OrgStructureVO.MemberVO vo = new OrgStructureVO.MemberVO();
        vo.setId(String.valueOf(m.getId()));
        vo.setName(m.getName());
        vo.setRatio(m.getRatio());
        vo.setRemark(m.getRemark());
        return vo;
    }
}
