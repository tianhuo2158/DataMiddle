-- =====================================================
-- 组织架构管理 - 数据库初始化 SQL
-- 将数据从前端 localStorage 迁移到数据库持久化
-- 使用数据库：hy_dt
-- =====================================================
USE hy_dt;

-- 1. 平台表
CREATE TABLE IF NOT EXISTS `tb_org_platform` (
  `id`          VARCHAR(32)  NOT NULL COMMENT '平台ID（如 p01）',
  `code`        VARCHAR(10)  NOT NULL COMMENT '平台编码（如 01）',
  `name`        VARCHAR(100) NOT NULL COMMENT '平台名称',
  `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织架构-平台';

-- 2. 公司表
CREATE TABLE IF NOT EXISTS `tb_org_company` (
  `id`          VARCHAR(32)  NOT NULL COMMENT '公司ID（如 c0101）',
  `platform_id` VARCHAR(32)  NOT NULL COMMENT '所属平台ID',
  `code`        VARCHAR(10)  NOT NULL COMMENT '公司编码（如 0101）',
  `name`        VARCHAR(200) NOT NULL COMMENT '公司名称',
  `type`        VARCHAR(50)  NOT NULL DEFAULT '有限责任公司' COMMENT '公司性质',
  `business`    VARCHAR(500)          COMMENT '主营业务',
  `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_platform_id` (`platform_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织架构-公司';

-- 3. 成员表
CREATE TABLE IF NOT EXISTS `tb_org_member` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `company_id`  VARCHAR(32)  NOT NULL COMMENT '所属公司ID',
  `platform_id` VARCHAR(32)  NOT NULL COMMENT '所属平台ID',
  `name`        VARCHAR(100) NOT NULL COMMENT '成员姓名',
  `role`        VARCHAR(20)  NOT NULL COMMENT '角色：legal=法人, shareholder=股东',
  `ratio`       VARCHAR(20)           COMMENT '持股比例（仅股东）',
  `remark`      VARCHAR(500)          COMMENT '备注',
  `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_company_id` (`company_id`),
  KEY `idx_platform_id` (`platform_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织架构-成员（法人/股东）';

-- =====================================================
-- 初始数据导入（来自前端 initData）
-- =====================================================

-- 清理旧数据（幂等）
DELETE FROM `tb_org_member`;
DELETE FROM `tb_org_company`;
DELETE FROM `tb_org_platform`;

-- 平台数据
INSERT INTO `tb_org_platform` (`id`,`code`,`name`,`sort_order`) VALUES
('p01','01','原料基地平台',1),
('p02','02','生产制造平台',2),
('p03','03','国内贸易平台',3),
('p04','04','国际贸易平台',4),
('p05','05','科技/品牌/研发/资产持有平台',5);

-- =====================================================
-- 原料基地平台（p01）公司
-- =====================================================
INSERT INTO `tb_org_company` (`id`,`platform_id`,`code`,`name`,`type`,`business`,`sort_order`) VALUES
('c0101','p01','0101','新疆嘎巴畜牧养殖有限责任公司','有限责任公司','牲畜饲养、初级农产品收购、牲畜销售、鲜肉批发',1),
('c0102','p01','0102','新疆旭禾牧云农牧科技农民专业合作社','合作社','牲畜饲养',2),
('c0103','p01','0103','乌鲁木齐顺天农民专业合作社','合作社','牛羊、毛驴、骆驼的养殖及销售',3),
('c0104','p01','0104','乌鲁木齐县金牧畜牧养殖农民专业合作社','合作社','',4),
('c0105','p01','0105','新疆蓝银草肉食品农民专业合作社','合作社','畜牧养殖',5),
('c0106','p01','0106','巴里坤青牧养殖专业合作社','合作社','',6),
('c0107','p01','0107','阿勒泰地区富蕴县红宝石畜牧养殖农民专业合作社','合作社','',7),
('c0108','p01','0108','布尔津县津裕养殖农民专业合作社','合作社','',8),
('c0109','p01','0109','托里县塔牧畜牧农民专业合作社','合作社','',9),
('c0110','p01','0110','伊宁县伊牧源畜牧农民专业合作社','合作社','',10),
('c0111','p01','0111','巴里坤哈萨克自治县天野牧养殖农民专业合作社','合作社','',11),
('c0112','p01','0112','巴里坤哈萨克自治县桥帕养殖农民专业合作社','合作社','',12),
('c0113','p01','0113','特克斯县伊泉畜牧养殖农民专业合作社','合作社','',13),
('c0114','p01','0114','新源县那牧养殖农民专业合作社','合作社','',14),
('c0115','p01','0115','额敏县敏青合作社','合作社','',15),
('c0116','p01','0116','伊宁县伊羊畜牧养殖农民专业合作社','合作社','',16),
('c0117','p01','0117','尼勒克县泥羊畜牧养殖农民专业合作社','合作社','',17),
('c0118','p01','0118','新源县提牧养殖农民专业合作社','合作社','',18),
('c0119','p01','0119','蔬菜公司','有限责任公司','',19),
('c0120','p01','0120','彦巴公司','有限责任公司','',20);

-- =====================================================
-- 生产制造平台（p02）公司
-- =====================================================
INSERT INTO `tb_org_company` (`id`,`platform_id`,`code`,`name`,`type`,`business`,`sort_order`) VALUES
('c0201','p02','0201','新疆牧西食品有限公司','有限责任公司','',1),
('c0202','p02','0202','新疆巴唯食品有限公司','有限责任公司','',2),
('c0203','p02','0203','乌鲁木齐经济开发区（头屯河区）阿衣布里斯食品坊','个体工商户','',3),
('c0204','p02','0204','沙依巴克区克拉玛依西街嘉盛农产品经营部','个体工商户','',4),
('c0205','p02','0205','新疆小巴依牧业有限公司乌鲁木齐分公司','分公司','',5),
('c0206','p02','0206','新疆畅北肉制品加工有限公司','有限责任公司','',6),
('c0207','p02','0207','新疆立到达多式联运有限公司','有限责任公司','',7),
('c0208','p02','0208','乌鲁木齐经济开发区（头屯河区）合盛餐厅','个体工商户','',8);

-- =====================================================
-- 国内贸易平台（p03）公司
-- =====================================================
INSERT INTO `tb_org_company` (`id`,`platform_id`,`code`,`name`,`type`,`business`,`sort_order`) VALUES
('c0301','p03','0301','上海爱旗企业管理咨询有限公司','有限责任公司','',1),
('c0302','p03','0302','小巴依（上海）供应链管理有限公司','有限责任公司','',2),
('c0303','p03','0303','新疆小巴依供应链管理有限公司','有限责任公司','',3),
('c0304','p03','0304','新疆玛挪亚畜牧发展有限公司','有限责任公司','',4),
('c0305','p03','0305','新疆亚伯畜牧发展有限公司','有限责任公司','',5),
('c0306','p03','0306','新疆牧至城畜牧科技有限公司','有限责任公司','',6),
('c0307','p03','0307','沙依巴克区克拉玛依西街牧之羊牛羊肉销售部（克西路店）','个体工商户','',7),
('c0308','p03','0308','天山区青年路小巴依牛羊肉销售部（青年路店）','个体工商户','',8),
('c0309','p03','0309','高新区（新市区）北京中路佳佳牛羊肉销售部（北京路店）','个体工商户','',9),
('c0310','p03','0310','新市区河北东路盛旺牛羊肉销售部（河北路店）','个体工商户','',10),
('c0311','p03','0311','天山区青年路多多多小吃铺','个体工商户','',11),
('c0312','p03','0312','乌鲁木齐市水磨沟区南湖北路东五巷牧原真牛羊肉销售部（南湖店）','个体工商户','',12),
('c0313','p03','0313','吾悦广场店','个体工商户','',13),
('c0314','p03','0314','吾悦广场公司','有限责任公司','',14),
('c0315','p03','0315','乌鲁木齐经济开发区（头屯河区）哪哒尔烤美食坊','个体工商户','',15),
('c0316','p03','0316','乌鲁木齐经济开发区（头屯河区）哪哒尔抓美食坊','个体工商户','',16),
('c0317','p03','0317','乌鲁木齐经济开发区（头屯河区）哪哒包美食坊','个体工商户','',17),
('c0318','p03','0318','小巴依（上海）餐饮管理有限公司','有限责任公司','',18),
('c0319','p03','0319','沙依巴克区克拉玛依西街万嘉乐食品销售经营商行','个体工商户','',19),
('c0320','p03','0320','沙依巴克区过境公路丹洋经营部（外仓抖音小时达店铺）','个体工商户','',20),
('c0321','p03','0321','沙依巴克区克拉玛依西街千益食品销售经营商行','个体工商户','',21),
('c0322','p03','0322','乌鲁木齐市沙依巴克区克拉玛依西街恒祥蔬菜经营商行','个体工商户','',22),
('c0323','p03','0323','沙依巴克区克西街佳辉一禾营销策划工作室','个体工商户','',23),
('c0324','p03','0324','沙依巴克区奇台路以琳百货食品商行（玛园李老师直播）','个体工商户','',24),
('c0325','p03','0325','新疆哪哒尔牧业有限公司','有限责任公司','',25);

-- =====================================================
-- 国际贸易平台（p04）公司
-- =====================================================
INSERT INTO `tb_org_company` (`id`,`platform_id`,`code`,`name`,`type`,`business`,`sort_order`) VALUES
('c0401','p04','0401','英特莱有限公司','有限责任公司','',1);

-- =====================================================
-- 科技/品牌/研发/资产持有平台（p05）公司
-- =====================================================
INSERT INTO `tb_org_company` (`id`,`platform_id`,`code`,`name`,`type`,`business`,`sort_order`) VALUES
('c0501','p05','0501','新疆小巴依牧业有限公司','有限责任公司','',1),
('c0502','p05','0502','上海启界源科技有限公司','有限责任公司','',2),
('c0503','p05','0503','新疆金险峰农牧科技创新有限公司','有限责任公司','',3),
('c0504','p05','0504','英特莱有限公司（IP成果的所有方）','有限责任公司','',4),
('c0505','p05','0505','新疆全味爱家食品有限公司','有限责任公司','',5);

-- =====================================================
-- 成员数据（法人 + 股东）
-- =====================================================

-- p01 c0101
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0101','p01','梁生新','legal',NULL,1),
('c0101','p01','梁生新','shareholder','90%',1),
('c0101','p01','祝兵兵','shareholder','10%',2);

-- p01 c0102
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0102','p01','齐蓓蓓','legal',NULL,1),
('c0102','p01','杨彦军','shareholder','40%',1),
('c0102','p01','赵志云','shareholder','20%',2),
('c0102','p01','张险峰','shareholder','20%',3),
('c0102','p01','赵静','shareholder','10%',4),
('c0102','p01','齐蓓蓓','shareholder','10%',5);

-- p01 c0103
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0103','p01','赵志辉','legal',NULL,1),
('c0103','p01','赵志云','shareholder','50%',1),
('c0103','p01','齐蓓蓓','shareholder','49.92%',2),
('c0103','p01','赵桂花','shareholder','0.02%',3),
('c0103','p01','赵静','shareholder','0.02%',4),
('c0103','p01','赵志辉','shareholder','0.02%',5),
('c0103','p01','齐加发','shareholder','0.02%',6);

-- p01 c0104
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0104','p01','斯连拜克·赛力克汉','legal',NULL,1),
('c0104','p01','杨彦军','shareholder','84%',1),
('c0104','p01','赛里克汉','shareholder','4%',2),
('c0104','p01','叶尔肯','shareholder','4%',3),
('c0104','p01','叶尔包力','shareholder','4%',4),
('c0104','p01','斯连拜克','shareholder','4%',5);

-- p01 c0105
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0105','p01','阿里木·托克','legal',NULL,1),
('c0105','p01','阿里木·托克','shareholder','51%',1),
('c0105','p01','玉苏甫·艾买提','shareholder','13%',2),
('c0105','p01','马依拉·努尔屯','shareholder','12%',3),
('c0105','p01','阿提坎木·尼亚孜','shareholder','12%',4),
('c0105','p01','阿娜古丽·苏来曼','shareholder','12%',5);

-- p01 c0106
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0106','p01','田新宽','legal',NULL,1),
('c0106','p01','杰恩斯·苏力坦夏力普','shareholder','5%',1),
('c0106','p01','田新宽','shareholder','80%',2),
('c0106','p01','铁开·普特拜','shareholder','5%',3),
('c0106','p01','阿依孜·哈斯木汉','shareholder','5%',4),
('c0106','p01','扎买尔·苏勒覃恰热','shareholder','5%',5);

-- p01 c0107
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0107','p01','李建东','legal',NULL,1),
('c0107','p01','李建东','shareholder','100%',1);

-- p01 c0108~c0118 待确认法人
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`sort_order`) VALUES
('c0108','p01','待确认','legal',1),
('c0109','p01','待确认','legal',1),
('c0110','p01','待确认','legal',1),
('c0111','p01','待确认','legal',1),
('c0112','p01','待确认','legal',1),
('c0113','p01','待确认','legal',1),
('c0114','p01','待确认','legal',1),
('c0115','p01','待确认','legal',1),
('c0116','p01','待确认','legal',1),
('c0117','p01','待确认','legal',1),
('c0118','p01','待确认','legal',1);

-- p01 c0119 c0120 待注册股东
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0119','p01','待注册','shareholder','',1),
('c0120','p01','待注册','shareholder','',1);

-- p02
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0201','p02','任艳萍','legal',NULL,1),
('c0201','p02','旭禾牧云','shareholder','60%',1),
('c0201','p02','伊牧','shareholder','40%',2),
('c0202','p02','吴丽梅','legal',NULL,1),
('c0202','p02','彭军辉','shareholder','51%',1),
('c0202','p02','祝兵兵','shareholder','49%',2),
('c0203','p02','阿里木江·阿卜力孜','legal',NULL,1),
('c0203','p02','阿里木江','shareholder','51%',1),
('c0203','p02','古其热','shareholder','49%',2),
('c0204','p02','任艳萍','legal',NULL,1),
('c0204','p02','任艳萍','shareholder','100%',1),
('c0206','p02','闫如新','legal',NULL,1),
('c0206','p02','哪哒尔牧业','shareholder','70%',1),
('c0206','p02','塔牧','shareholder','30%',2),
('c0207','p02','王昌吉','legal',NULL,1),
('c0207','p02','全味爱家','shareholder','80%',1),
('c0207','p02','塔牧','shareholder','20%',2);

INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`sort_order`) VALUES
('c0205','p02','待确认','legal',1),
('c0208','p02','待确认','legal',1);

-- p03
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0301','p03','顾红霞','legal',NULL,1),
('c0301','p03','田建军','shareholder','90%',1),
('c0301','p03','顾红霞','shareholder','10%',2),
('c0302','p03','金辉','legal',NULL,1),
('c0302','p03','小巴依牧业','shareholder','52%',1),
('c0302','p03','上海爱旗','shareholder','48%',2),
('c0304','p03','李多多','legal',NULL,1),
('c0304','p03','李多多','shareholder','80%',1),
('c0304','p03','史雅菲','shareholder','20%',2),
('c0305','p03','韩书荣','legal',NULL,1),
('c0305','p03','王丹丹','shareholder','80%',1),
('c0305','p03','韩书荣','shareholder','20%',2),
('c0325','p03','热合曼·沙吾提','legal',NULL,1),
('c0325','p03','热合曼·沙吾提','shareholder','36%',1),
('c0325','p03','姚本会','shareholder','35%',2),
('c0325','p03','斯地克·阿吾提','shareholder','29%',3);

INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`sort_order`) VALUES
('c0303','p03','待确认','legal',1),
('c0306','p03','待确认','legal',1),
('c0307','p03','待确认','legal',1),
('c0308','p03','待确认','legal',1),
('c0309','p03','待确认','legal',1),
('c0310','p03','待确认','legal',1),
('c0311','p03','待确认','legal',1),
('c0312','p03','待确认','legal',1),
('c0313','p03','待确认','legal',1),
('c0314','p03','待确认','legal',1),
('c0315','p03','待确认','legal',1),
('c0316','p03','待确认','legal',1),
('c0317','p03','待确认','legal',1),
('c0318','p03','待确认','legal',1),
('c0319','p03','待确认','legal',1),
('c0320','p03','待确认','legal',1),
('c0321','p03','待确认','legal',1),
('c0322','p03','待确认','legal',1),
('c0323','p03','待确认','legal',1),
('c0324','p03','待确认','legal',1);

-- p04
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0401','p04','田方舟','legal',NULL,1),
('c0401','p04','田方舟','shareholder','100%',1);

-- p05
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0501','p05','热合曼·沙吾提','legal',NULL,1),
('c0501','p05','热合曼·沙吾提','shareholder','20%',1),
('c0501','p05','上海爱旗','shareholder','80%',2),
('c0502','p05','黄影','legal',NULL,1),
('c0502','p05','黄影','shareholder','51%',1),
('c0502','p05','金险峰','shareholder','49%',2),
('c0503','p05','黄影','legal',NULL,1),
('c0503','p05','黄影','shareholder','91%',1),
('c0503','p05','李晓刚','shareholder','9%',2),
('c0505','p05','田新宽','legal',NULL,1),
('c0505','p05','田新宽','shareholder','70%',1),
('c0505','p05','唐丽','shareholder','30%',2);

SELECT '组织架构初始化完成！' AS result;
SELECT COUNT(*) AS platform_count FROM tb_org_platform;
SELECT COUNT(*) AS company_count FROM tb_org_company;
SELECT COUNT(*) AS member_count FROM tb_org_member;
