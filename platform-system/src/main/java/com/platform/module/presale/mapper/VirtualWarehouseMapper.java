package com.platform.module.presale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.presale.entity.VirtualWarehouse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface VirtualWarehouseMapper extends BaseMapper<VirtualWarehouse> {

    /**
     * 查询有活跃配额的虚拟仓列表（带配额统计）
     */
    @Select("SELECT vw.*, " +
            "  COUNT(DISTINCT q.activity_id) AS active_quota_count, " +
            "  SUM(q.total_quota) AS total_quota_sum, " +
            "  SUM(q.reserved_qty + IFNULL(q.confirmed_qty,0)) AS used_quota_sum " +
            "FROM virtual_warehouse vw " +
            "LEFT JOIN virtual_warehouse_quota q ON q.warehouse_id = vw.id AND q.is_deleted = 0 " +
            "WHERE vw.is_deleted = 0 AND vw.status = 'ACTIVE' " +
            "GROUP BY vw.id " +
            "ORDER BY vw.id")
    List<java.util.Map<String, Object>> selectWithQuotaStats();
}
