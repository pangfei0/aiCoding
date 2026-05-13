package com.cloudmonitor.module.resource.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudmonitor.common.exception.BusinessException;
import com.cloudmonitor.module.resource.entity.ResResourcePool;
import com.cloudmonitor.module.resource.entity.ResServer;
import com.cloudmonitor.module.resource.mapper.ResResourcePoolMapper;
import com.cloudmonitor.module.resource.mapper.ResServerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ResResourcePoolService extends ServiceImpl<ResResourcePoolMapper, ResResourcePool> {

    private final ResServerMapper serverMapper;

    public ResResourcePoolService(ResServerMapper serverMapper) {
        this.serverMapper = serverMapper;
    }

    public IPage<ResResourcePool> pagePools(Integer page, Integer size, String keyword) {
        LambdaQueryWrapper<ResResourcePool> q = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            q.like(ResResourcePool::getName, keyword).or().like(ResResourcePool::getCode, keyword);
        }
        q.orderByDesc(ResResourcePool::getCreateTime);
        return page(new Page<>(page, size), q);
    }

    @Transactional
    public void deletePool(Long id) {
        Long count = serverMapper.selectCount(
                new LambdaQueryWrapper<ResServer>().eq(ResServer::getPoolId, id));
        if (count > 0) {
            throw new BusinessException("资源池下存在服务器，无法删除");
        }
        removeById(id);
    }
}
