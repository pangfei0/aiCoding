package com.cloudmonitor.module.monitor.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("mon_metric_snapshot")
public class MonMetricSnapshot {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long poolId;
    private Long serverId;
    private Long instanceId;
    private String metricType;
    private String metricKey;
    private Double metricValue;
    private String unit;
    private LocalDateTime snapshotTime;
    private LocalDateTime createTime;
}
