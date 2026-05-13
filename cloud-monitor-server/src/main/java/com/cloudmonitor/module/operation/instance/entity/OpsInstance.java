package com.cloudmonitor.module.operation.instance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudmonitor.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_instance")
public class OpsInstance extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long poolId;
    private Long serverId;
    private String instanceId;
    private String instanceName;
    private Integer cpuCores;
    private Double memoryGb;
    private Double systemDiskGb;
    private Double dataDiskGb;
    private String osType;
    private String status;
    private String ip;
    private String userName;
}
