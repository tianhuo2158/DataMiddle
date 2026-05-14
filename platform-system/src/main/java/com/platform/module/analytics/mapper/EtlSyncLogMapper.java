package com.platform.module.analytics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.analytics.entity.EtlSyncLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface EtlSyncLogMapper extends BaseMapper<EtlSyncLog> {

    /** 获取某表上次成功同步时间（用于增量游标） */
    @Select("SELECT last_sync_time FROM tb_etl_sync_log WHERE table_name = #{tableName} ORDER BY id DESC LIMIT 1")
    LocalDateTime getLastSyncTime(@Param("tableName") String tableName);

    /** 更新为RUNNING状态 */
    @Update("UPDATE tb_etl_sync_log SET status='RUNNING', source_rows=0, synced_rows=0, " +
            "failed_rows=0, error_msg=NULL, trigger_type=#{triggerType}, triggered_by=#{triggeredBy}, " +
            "update_time=NOW() WHERE table_name=#{tableName}")
    int markRunning(@Param("tableName") String tableName,
                    @Param("triggerType") String triggerType,
                    @Param("triggeredBy") String triggeredBy);

    /** 更新为SUCCESS */
    @Update("UPDATE tb_etl_sync_log SET status='SUCCESS', source_rows=#{sourceRows}, " +
            "synced_rows=#{syncedRows}, failed_rows=#{failedRows}, " +
            "last_sync_time=#{syncTime}, duration_ms=#{durationMs}, " +
            "error_msg=NULL, update_time=NOW() WHERE table_name=#{tableName}")
    int markSuccess(@Param("tableName") String tableName,
                    @Param("sourceRows") int sourceRows,
                    @Param("syncedRows") int syncedRows,
                    @Param("failedRows") int failedRows,
                    @Param("syncTime") LocalDateTime syncTime,
                    @Param("durationMs") int durationMs);

    /** 更新为FAILED */
    @Update("UPDATE tb_etl_sync_log SET status='FAILED', error_msg=#{errorMsg}, " +
            "duration_ms=#{durationMs}, update_time=NOW() WHERE table_name=#{tableName}")
    int markFailed(@Param("tableName") String tableName,
                   @Param("errorMsg") String errorMsg,
                   @Param("durationMs") int durationMs);

    /** 更新为SKIPPED（无新数据） */
    @Update("UPDATE tb_etl_sync_log SET status='SKIPPED', update_time=NOW() WHERE table_name=#{tableName}")
    int markSkipped(@Param("tableName") String tableName);
}
