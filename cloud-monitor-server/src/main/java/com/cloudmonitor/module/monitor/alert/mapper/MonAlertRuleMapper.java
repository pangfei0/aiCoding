package com.cloudmonitor.module.monitor.alert.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudmonitor.module.monitor.alert.entity.MonAlertRule;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MonAlertRuleMapper extends BaseMapper<MonAlertRule> {
}
