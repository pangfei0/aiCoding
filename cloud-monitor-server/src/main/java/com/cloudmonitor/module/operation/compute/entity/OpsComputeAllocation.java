package com.cloudmonitor.module.operation.compute.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ops_compute_allocation")
public class OpsComputeAllocation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long poolId;
    private Integer cpuTotalCores;
    private Integer cpuAllocatedCores;
    private Double memoryTotalGb;
    private Double memoryAllocatedGb;
    private LocalDateTime snapshotTime;
    private LocalDateTime createTime;
}
