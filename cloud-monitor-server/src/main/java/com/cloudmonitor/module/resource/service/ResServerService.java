package com.cloudmonitor.module.resource.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudmonitor.module.resource.entity.ResServer;
import com.cloudmonitor.module.resource.mapper.ResServerMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ResServerService extends ServiceImpl<ResServerMapper, ResServer> {

    public IPage<ResServer> pageServers(Integer page, Integer size, Long poolId, String keyword) {
        LambdaQueryWrapper<ResServer> q = new LambdaQueryWrapper<>();
        if (poolId != null) {
            q.eq(ResServer::getPoolId, poolId);
        }
        if (StringUtils.hasText(keyword)) {
            q.and(w -> w.like(ResServer::getName, keyword)
                    .or().like(ResServer::getIp, keyword)
                    .or().like(ResServer::getHostname, keyword));
        }
        q.orderByDesc(ResServer::getCreateTime);
        return page(new Page<>(page, size), q);
    }
}
