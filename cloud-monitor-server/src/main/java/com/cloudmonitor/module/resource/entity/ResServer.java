package com.cloudmonitor.module.resource.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudmonitor.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("res_server")
public class ResServer extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long poolId;
    private String name;
    private String hostname;
    private String ip;
    private Integer cpuCores;
    private Double memoryGb;
    private Double storageGb;
    private String os;
    private String serverType;
    private String status;
    private String tags;
    private String remark;
}
