package com.cloudmonitor.module.monitor.alert.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("mon_alert_record")
public class MonAlertRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long ruleId;
    private String targetType;
    private Long targetId;
    private Double metricValue;
    private Double threshold;
    private String severity;
    private String status;
    private String message;
    private String acknowledgedBy;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime createTime;
}
