package com.cloudmonitor.module.monitor.alert.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudmonitor.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mon_alert_rule")
public class MonAlertRule extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String metricType;
    private String metricKey;
    private String targetType;
    private Long targetId;
    private Double threshold;
    private String operator;
    private Integer durationSeconds;
    private String severity;
    private String notifyChannels;
    private Integer enabled;
}
