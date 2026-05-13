package com.cloudmonitor.module.monitor.metric.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudmonitor.module.monitor.metric.entity.MonMetricSnapshot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MonMetricSnapshotMapper extends BaseMapper<MonMetricSnapshot> {

    @Select("SELECT metric_key, AVG(metric_value) as avg_val, MAX(metric_value) as max_val, "
            + "snapshot_time FROM mon_metric_snapshot "
            + "WHERE metric_type = #{metricType} AND pool_id = #{poolId} "
            + "AND snapshot_time >= #{startTime} AND snapshot_time <= #{endTime} "
            + "GROUP BY metric_key, snapshot_time ORDER BY snapshot_time ASC LIMIT 500")
    List<Map<String, Object>> queryMetrics(String metricType, Long poolId,
                                           String startTime, String endTime);

    @Select("SELECT metric_key as name, AVG(metric_value) as value FROM mon_metric_snapshot "
            + "WHERE metric_type = 'compute' AND server_id = #{serverId} "
            + "AND snapshot_time >= #{startTime} "
            + "GROUP BY metric_key")
    List<Map<String, Object>> getServerLatest(Long serverId, String startTime);
}
