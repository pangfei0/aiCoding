package com.cloudmonitor.module.operation.storage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ops_storage_allocation")
public class OpsStorageAllocation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long poolId;
    private String storageType;
    private Double totalGb;
    private Double usedGb;
    private Double allocatedGb;
    private LocalDateTime snapshotTime;
    private LocalDateTime createTime;
}
