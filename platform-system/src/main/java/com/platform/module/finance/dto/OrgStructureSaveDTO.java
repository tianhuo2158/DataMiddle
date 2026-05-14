package com.platform.module.finance.dto;

import lombok.Data;
import java.util.List;

/**
 * 保存整个组织架构的 DTO（前端整体提交）
 */
@Data
public class OrgStructureSaveDTO {

    @Data
    public static class MemberDTO {
        private String id;       // 数字字符串或"m_xxx"（新建时前端生成的临时ID）
        private String name;
        private String ratio;
        private String remark;
        private String role;     // legal / shareholder
    }

    @Data
    public static class CompanyDTO {
        private String id;
        private String code;
        private String name;
        private String type;
        private String business;
        private List<MemberDTO> legalPersons;
        private List<MemberDTO> shareholders;
    }

    @Data
    public static class PlatformDTO {
        private String id;
        private String code;
        private String name;
        private List<CompanyDTO> companies;
    }

    private List<PlatformDTO> platforms;
}
