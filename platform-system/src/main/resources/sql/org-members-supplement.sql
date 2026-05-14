-- =====================================================
-- 组织架构成员数据补充（根据组织架构.xlsx完整版）
-- 补充原来标注为"待确认"的法人和股东信息
-- 使用数据库：hy_dt
-- =====================================================
SET sql_mode = '';
USE hy_dt;

-- 清空成员表，重新全量写入（保证数据一致性）
DELETE FROM `tb_org_member`;

-- =====================================================
-- p01 原料基地平台
-- =====================================================

-- c0101 新疆嘎巴畜牧养殖有限责任公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0101','p01','梁生新','legal',NULL,1),
('c0101','p01','梁生新','shareholder','90%',1),
('c0101','p01','祝兵兵','shareholder','10%',2);

-- c0102 新疆旭禾牧云农牧科技农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0102','p01','齐蓓蓓','legal',NULL,1),
('c0102','p01','杨彦军','shareholder','40%',1),
('c0102','p01','赵志云','shareholder','20%',2),
('c0102','p01','张险峰','shareholder','20%',3),
('c0102','p01','赵静','shareholder','10%',4),
('c0102','p01','齐蓓蓓','shareholder','10%',5);

-- c0103 乌鲁木齐顺天农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0103','p01','赵志辉','legal',NULL,1),
('c0103','p01','赵志云','shareholder','50%',1),
('c0103','p01','齐蓓蓓','shareholder','49.92%',2),
('c0103','p01','赵桂花','shareholder','0.02%',3),
('c0103','p01','赵静','shareholder','0.02%',4),
('c0103','p01','赵志辉','shareholder','0.02%',5),
('c0103','p01','齐加发','shareholder','0.02%',6);

-- c0104 乌鲁木齐县金牧畜牧养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0104','p01','斯连拜克·赛力克汉','legal',NULL,1),
('c0104','p01','杨彦军','shareholder','84%',1),
('c0104','p01','赛里克汉','shareholder','4%',2),
('c0104','p01','叶尔肯','shareholder','4%',3),
('c0104','p01','叶尔包力','shareholder','4%',4),
('c0104','p01','斯连拜克','shareholder','4%',5);

-- c0105 新疆蓝银草肉食品农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0105','p01','阿里木·托克','legal',NULL,1),
('c0105','p01','阿里木·托克','shareholder','51%',1),
('c0105','p01','玉苏甫·艾买提','shareholder','13%',2),
('c0105','p01','马依拉·努尔屯','shareholder','12%',3),
('c0105','p01','阿提坎木·尼亚孜','shareholder','12%',4),
('c0105','p01','阿娜古丽·苏来曼','shareholder','12%',5);

-- c0106 巴里坤青牧养殖专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0106','p01','杰恩斯·苏力坦夏力普','legal',NULL,1),
('c0106','p01','田新宽','shareholder','80%',1),
('c0106','p01','杰恩斯·苏力坦夏力普','shareholder','5%',2),
('c0106','p01','铁开·普特拜','shareholder','5%',3),
('c0106','p01','阿依孜·哈斯木汉','shareholder','5%',4),
('c0106','p01','扎买尔·苏勒覃恰热甫','shareholder','5%',5);

-- c0107 阿勒泰地区富蕴县红宝石畜牧养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0107','p01','努尔哈耶甫·吾木提拜','legal',NULL,1),
('c0107','p01','杨彦军','shareholder','84%',1),
('c0107','p01','努尔哈耶甫·吾木提拜','shareholder','4%',2),
('c0107','p01','叶尔哈耶夫·吾木提拜','shareholder','4%',3),
('c0107','p01','许海·吾木提拜','shareholder','4%',4),
('c0107','p01','加木沙甫·吾木提拜','shareholder','4%',5);

-- c0108 布尔津县津裕养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0108','p01','阿黑哈提','legal',NULL,1),
('c0108','p01','杨彦军','shareholder','60%',1),
('c0108','p01','阿曼别克','shareholder','10%',2),
('c0108','p01','阿黑哈提','shareholder','10%',3),
('c0108','p01','艾尼亚','shareholder','10%',4),
('c0108','p01','米特哈特','shareholder','10%',5);

-- c0109 托里县塔牧畜牧农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0109','p01','叶斯波力·木合亚提','legal',NULL,1),
('c0109','p01','付锐','shareholder','60%',1),
('c0109','p01','努尔兰别克·马拿提','shareholder','8%',2),
('c0109','p01','叶斯波力·木合亚提','shareholder','8%',3),
('c0109','p01','木拉提·阿斯哈尔别克','shareholder','8%',4),
('c0109','p01','叶尔哈纳提·吐尔森','shareholder','8%',5),
('c0109','p01','木合亚提·阿斯哈尔别克','shareholder','8%',6);

-- c0110 伊宁县伊牧源畜牧农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0110','p01','得利木拉提·合萨别克','legal',NULL,1),
('c0110','p01','付锐','shareholder','60%',1),
('c0110','p01','散德古丽·别热克拜','shareholder','10%',2),
('c0110','p01','阿依等·阿合米提别克','shareholder','10%',3),
('c0110','p01','阿娜尔·开沙别克','shareholder','10%',4),
('c0110','p01','哈力木拉提·加库林','shareholder','10%',5);

-- c0111 巴里坤哈萨克自治县天野牧养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0111','p01','热哈提·铁开','legal',NULL,1),
('c0111','p01','田建军','shareholder','80%',1),
('c0111','p01','巴哈提拜克·赛铁尔汗','shareholder','5%',2),
('c0111','p01','热哈提·铁开','shareholder','5%',3),
('c0111','p01','阿以提呼尔满·毛台','shareholder','5%',4),
('c0111','p01','哈依拉提·铁开','shareholder','5%',5);

-- c0112 巴里坤哈萨克自治县桥帕养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0112','p01','胡马尔拜克·胡沙英','legal',NULL,1),
('c0112','p01','杨彦军','shareholder','60%',1),
('c0112','p01','胡马尔拜克·胡沙英','shareholder','10%',2),
('c0112','p01','阿力腾古力·胡马尔拜克','shareholder','10%',3),
('c0112','p01','哈提帕·吾斯满','shareholder','10%',4),
('c0112','p01','乔力帕·胡马尔拜克','shareholder','10%',5);

-- c0113 特克斯县伊泉畜牧养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0113','p01','叶尔森·阿布汗','legal',NULL,1),
('c0113','p01','杨彦军','shareholder','60%',1),
('c0113','p01','阿那尔别克·阿布汗','shareholder','10%',2),
('c0113','p01','加娜提·巴合提','shareholder','10%',3),
('c0113','p01','叶尔森·阿布汗','shareholder','10%',4),
('c0113','p01','玛斯铁尔汗·朱玛拜','shareholder','10%',5);

-- c0114 新源县那牧养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0114','p01','奴吾沙尔班','legal',NULL,1),
('c0114','p01','奴吾沙尔班','shareholder','',1),
('c0114','p01','杨彦军','shareholder','',2),
('c0114','p01','叶尔努尔','shareholder','',3),
('c0114','p01','叶尔肯波力','shareholder','',4),
('c0114','p01','吾尔先恩','shareholder','',5);

-- c0115 额敏县敏青合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0115','p01','叶尔肯','legal',NULL,1),
('c0115','p01','杨彦军','shareholder','60%',1),
('c0115','p01','阿塔别克','shareholder','10%',2),
('c0115','p01','吐尔森巴合','shareholder','10%',3),
('c0115','p01','叶尔扎提','shareholder','10%',4),
('c0115','p01','叶尔肯','shareholder','10%',5);

-- c0116 伊宁县伊羊畜牧养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0116','p01','叶尔辛·阿合米提别克','legal',NULL,1),
('c0116','p01','杨彦军','shareholder','84%',1),
('c0116','p01','都力肯','shareholder','4%',2),
('c0116','p01','阿别太','shareholder','4%',3),
('c0116','p01','吾热阿勒','shareholder','4%',4),
('c0116','p01','叶尔辛','shareholder','4%',5);

-- c0117 尼勒克县泥羊畜牧养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0117','p01','也尔哈孜','legal',NULL,1),
('c0117','p01','杨彦军','shareholder','84%',1),
('c0117','p01','赛吾拉','shareholder','4%',2),
('c0117','p01','也尔哈孜','shareholder','4%',3),
('c0117','p01','巴合波森','shareholder','4%',4),
('c0117','p01','努尔曼别','shareholder','4%',5);

-- c0118 新源县提牧养殖农民专业合作社
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0118','p01','叶尔木拉提','legal',NULL,1),
('c0118','p01','杨彦军','shareholder','60%',1),
('c0118','p01','叶尔波力','shareholder','10%',2),
('c0118','p01','奴尔波力','shareholder','10%',3),
('c0118','p01','叶尔木拉','shareholder','10%',4),
('c0118','p01','阿衣东','shareholder','10%',5);

-- c0119 蔬菜公司（待注册）
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0119','p01','待注册','shareholder','',1);

-- c0120 彦巴公司（待注册）
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0120','p01','待注册','shareholder','',1);

-- =====================================================
-- p02 生产制造平台
-- =====================================================

-- c0201 新疆牧西食品有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0201','p02','任艳萍','legal',NULL,1),
('c0201','p02','旭禾牧云','shareholder','60%',1),
('c0201','p02','伊牧','shareholder','40%',2);

-- c0202 新疆巴唯食品有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0202','p02','吴丽梅','legal',NULL,1),
('c0202','p02','彭军辉','shareholder','51%',1),
('c0202','p02','祝兵兵','shareholder','49%',2);

-- c0203 阿衣布里斯食品坊
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0203','p02','阿里木江·阿卜力孜','legal',NULL,1),
('c0203','p02','阿里木江','shareholder','51%',1),
('c0203','p02','古其热','shareholder','49%',2);

-- c0204 嘉盛农产品经营部
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0204','p02','任艳萍','legal',NULL,1),
('c0204','p02','任艳萍','shareholder','100%',1);

-- c0205 新疆小巴依牧业有限公司乌鲁木齐分公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`sort_order`) VALUES
('c0205','p02','杨浪','legal',1);

-- c0206 新疆畅北肉制品加工有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0206','p02','闫如新','legal',NULL,1),
('c0206','p02','哪哒尔牧业','shareholder','70%',1),
('c0206','p02','塔牧','shareholder','30%',2);

-- c0207 新疆立到达多式联运有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0207','p02','王昌吉','legal',NULL,1),
('c0207','p02','全味爱家','shareholder','80%',1),
('c0207','p02','塔牧','shareholder','20%',2);

-- c0208 合盛餐厅
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0208','p02','王金龙','legal',NULL,1),
('c0208','p02','王金龙','shareholder','100%',1);

-- =====================================================
-- p03 国内贸易平台
-- =====================================================

-- c0301 上海爱旗企业管理咨询有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0301','p03','顾红霞','legal',NULL,1),
('c0301','p03','田建军','shareholder','90%',1),
('c0301','p03','顾红霞','shareholder','10%',2);

-- c0302 小巴依（上海）供应链管理有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0302','p03','金辉','legal',NULL,1),
('c0302','p03','小巴依牧业','shareholder','52%',1),
('c0302','p03','上海爱旗','shareholder','48%',2);

-- c0303 新疆小巴依供应链管理有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0303','p03','杨书华','legal',NULL,1),
('c0303','p03','小巴依牧业','shareholder','70%',1),
('c0303','p03','伊泉合作社','shareholder','30%',2);

-- c0304 新疆玛挪亚畜牧发展有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0304','p03','李多多','legal',NULL,1),
('c0304','p03','李多多','shareholder','80%',1),
('c0304','p03','史雅菲','shareholder','20%',2);

-- c0305 新疆亚伯畜牧发展有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0305','p03','韩书荣','legal',NULL,1),
('c0305','p03','王丹丹','shareholder','80%',1),
('c0305','p03','韩书荣','shareholder','20%',2);

-- c0306 新疆牧至城畜牧科技有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0306','p03','王菲','legal',NULL,1),
('c0306','p03','王菲','shareholder','70%',1),
('c0306','p03','龙浩','shareholder','30%',2);

-- c0307~c0317 个体工商户（法人即独资经营者）
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0307','p03','王丹丹','legal',NULL,1),
('c0307','p03','王丹丹','shareholder','100%',1),
('c0308','p03','于勇真','legal',NULL,1),
('c0308','p03','于勇真','shareholder','100%',1),
('c0309','p03','李佳','legal',NULL,1),
('c0309','p03','李佳','shareholder','100%',1),
('c0310','p03','阿仔古力·依明','legal',NULL,1),
('c0310','p03','阿仔古力·依明','shareholder','100%',1),
('c0311','p03','李多多','legal',NULL,1),
('c0311','p03','李多多','shareholder','100%',1),
('c0312','p03','于勇真','legal',NULL,1),
('c0312','p03','于勇真','shareholder','100%',1);

-- c0313 c0314 吾悦广场（待注册）
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`sort_order`) VALUES
('c0313','p03','待注册','legal',1),
('c0314','p03','待注册','legal',1);

-- c0315~c0317
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0315','p03','于勇真','legal',NULL,1),
('c0315','p03','于勇真','shareholder','100%',1),
('c0316','p03','于勇真','legal',NULL,1),
('c0316','p03','于勇真','shareholder','100%',1),
('c0317','p03','王菲','legal',NULL,1),
('c0317','p03','王菲','shareholder','100%',1);

-- c0318 小巴依（上海）餐饮管理有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0318','p03','金辉','legal',NULL,1),
('c0318','p03','小巴依牧业','shareholder','60%',1),
('c0318','p03','上海爱旗','shareholder','40%',2);

-- c0319~c0324
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0319','p03','田方舟','legal',NULL,1),
('c0319','p03','田方舟','shareholder','100%',1),
('c0320','p03','王丹丹','legal',NULL,1),
('c0320','p03','王丹丹','shareholder','100%',1),
('c0321','p03','黄影','legal',NULL,1),
('c0321','p03','黄影','shareholder','100%',1),
('c0322','p03','祝兵兵','legal',NULL,1),
('c0322','p03','祝兵兵','shareholder','100%',1),
('c0323','p03','彭军辉','legal',NULL,1),
('c0323','p03','彭军辉','shareholder','100%',1),
('c0324','p03','蔡永柱','legal',NULL,1),
('c0324','p03','蔡永柱','shareholder','100%',1);

-- c0325 新疆哪哒尔牧业有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0325','p03','热合曼·沙吾提','legal',NULL,1),
('c0325','p03','热合曼·沙吾提','shareholder','36%',1),
('c0325','p03','姚本会','shareholder','35%',2),
('c0325','p03','斯地克·阿吾提','shareholder','29%',3);

-- =====================================================
-- p04 国际贸易平台
-- =====================================================

INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0401','p04','田方舟','legal',NULL,1),
('c0401','p04','田方舟','shareholder','100%',1);

-- =====================================================
-- p05 科技/品牌/研发/资产持有平台
-- =====================================================

-- c0501 新疆小巴依牧业有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0501','p05','热合曼·沙吾提','legal',NULL,1),
('c0501','p05','热合曼·沙吾提','shareholder','20%',1),
('c0501','p05','上海爱旗','shareholder','80%',2);

-- c0502 上海启界源科技有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0502','p05','黄影','legal',NULL,1),
('c0502','p05','黄影','shareholder','51%',1),
('c0502','p05','金险峰','shareholder','49%',2);

-- c0503 新疆金险峰农牧科技创新有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0503','p05','黄影','legal',NULL,1),
('c0503','p05','黄影','shareholder','91%',1),
('c0503','p05','李晓刚','shareholder','9%',2);

-- c0504 英特莱有限公司（IP成果的所有方，暂无股东信息）
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`sort_order`) VALUES
('c0504','p05','待确认','legal',1);

-- c0505 新疆全味爱家食品有限公司
INSERT INTO `tb_org_member`(`company_id`,`platform_id`,`name`,`role`,`ratio`,`sort_order`) VALUES
('c0505','p05','田新宽','legal',NULL,1),
('c0505','p05','田新宽','shareholder','70%',1),
('c0505','p05','唐丽','shareholder','30%',2);

-- 验证
SELECT '成员数据补充完成！' AS result;
SELECT COUNT(*) AS member_count FROM tb_org_member;
SELECT COUNT(*) AS legal_count FROM tb_org_member WHERE role='legal';
SELECT COUNT(*) AS shareholder_count FROM tb_org_member WHERE role='shareholder';
