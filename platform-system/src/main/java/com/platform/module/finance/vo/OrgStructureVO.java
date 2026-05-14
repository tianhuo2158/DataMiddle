package com.platform.module.finance.vo;

import lombok.Data;
import java.util.List;

/**
 * 组织架构 - 前端所需树形结构
 */
@Data
public class OrgStructureVO {

    @Data
    public static class MemberVO {
        private String id;
        private String name;
        private String ratio;
        private String remark;
    }

    @Data
    public static class CompanyVO {
        private String id;
        private String code;
        private String name;
        private String type;
        private String business;
        private List<MemberVO> legalPersons;
        private List<MemberVO> shareholders;
    }

    @Data
    public static class PlatformVO {
        private String id;
        private String code;
        private String name;
        private List<CompanyVO> companies;
    }
}
