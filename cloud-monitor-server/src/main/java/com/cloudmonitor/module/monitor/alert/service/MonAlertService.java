package com.cloudmonitor.module.monitor.alert.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudmonitor.module.monitor.alert.entity.MonAlertRecord;
import com.cloudmonitor.module.monitor.alert.entity.MonAlertRule;
import com.cloudmonitor.module.monitor.alert.mapper.MonAlertRecordMapper;
import com.cloudmonitor.module.monitor.alert.mapper.MonAlertRuleMapper;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class MonAlertService extends ServiceImpl<MonAlertRuleMapper, MonAlertRule> {

    private final MonAlertRecordMapper recordMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public MonAlertService(MonAlertRecordMapper recordMapper,
                           SimpMessagingTemplate messagingTemplate) {
        this.recordMapper = recordMapper;
        this.messagingTemplate = messagingTemplate;
    }

    public IPage<MonAlertRule> pageRules(Integer page, Integer size, String keyword) {
        LambdaQueryWrapper<MonAlertRule> q = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            q.like(MonAlertRule::getName, keyword);
        }
        q.orderByDesc(MonAlertRule::getCreateTime);
        return page(new Page<>(page, size), q);
    }

    public IPage<MonAlertRecord> pageRecords(Integer page, Integer size, String status) {
        LambdaQueryWrapper<MonAlertRecord> q = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            q.eq(MonAlertRecord::getStatus, status);
        }
        q.orderByDesc(MonAlertRecord::getCreateTime);
        return recordMapper.selectPage(new Page<>(page, size), q);
    }

    public void acknowledgeRecord(Long id, String username) {
        MonAlertRecord record = recordMapper.selectById(id);
        if (record != null && "firing".equals(record.getStatus())) {
            record.setStatus("acknowledged");
            record.setAcknowledgedBy(username);
            record.setAcknowledgedAt(LocalDateTime.now());
            recordMapper.updateById(record);
        }
    }

    public void checkAndAlert(Long targetId, String targetType, String metricType,
                               String metricKey, Double value) {
        LambdaQueryWrapper<MonAlertRule> q = new LambdaQueryWrapper<>();
        q.eq(MonAlertRule::getMetricType, metricType)
         .eq(MonAlertRule::getMetricKey, metricKey)
         .eq(MonAlertRule::getEnabled, 1)
         .and(w -> w.eq(MonAlertRule::getTargetId, targetId).or().eq(MonAlertRule::getTargetId, 0));
        list(q).forEach(rule -> {
            boolean triggered = evaluateRule(rule, value);
            if (triggered) {
                MonAlertRecord record = new MonAlertRecord();
                record.setRuleId(rule.getId());
                record.setTargetType(targetType);
                record.setTargetId(targetId);
                record.setMetricValue(value);
                record.setThreshold(rule.getThreshold());
                record.setSeverity(rule.getSeverity());
                record.setStatus("firing");
                record.setMessage(String.format("[%s] %s=%s 触发阈值 %s %s",
                        rule.getName(), metricKey, value, rule.getOperator(), rule.getThreshold()));
                recordMapper.insert(record);
                messagingTemplate.convertAndSend("/topic/alert", record);
            }
        });
    }

    public void resolveRecord(Long id) {
        MonAlertRecord record = recordMapper.selectById(id);
        if (record != null && !"resolved".equals(record.getStatus())) {
            record.setStatus("resolved");
            record.setResolvedAt(LocalDateTime.now());
            recordMapper.updateById(record);
        }
    }

    private boolean evaluateRule(MonAlertRule rule, Double value) {
        return switch (rule.getOperator()) {
            case ">" -> value > rule.getThreshold();
            case ">=" -> value >= rule.getThreshold();
            case "<" -> value < rule.getThreshold();
            case "<=" -> value <= rule.getThreshold();
            case "==" -> Math.abs(value - rule.getThreshold()) < 0.001;
            default -> false;
        };
    }
}
