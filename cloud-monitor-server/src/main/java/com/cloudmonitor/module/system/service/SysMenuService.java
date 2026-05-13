package com.cloudmonitor.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudmonitor.module.system.entity.SysMenu;
import com.cloudmonitor.module.system.mapper.SysMenuMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysMenuService extends ServiceImpl<SysMenuMapper, SysMenu> {

    public List<SysMenu> getMenuTree() {
        List<SysMenu> all = list(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, 1)
                .orderByAsc(SysMenu::getSort));
        List<SysMenu> roots = all.stream()
                .filter(m -> m.getParentId() == 0)
                .sorted(Comparator.comparing(SysMenu::getSort))
                .collect(Collectors.toList());
        roots.forEach(r -> buildChildren(r, all));
        return roots;
    }

    private void buildChildren(SysMenu parent, List<SysMenu> all) {
        List<SysMenu> children = all.stream()
                .filter(m -> m.getParentId().equals(parent.getId()))
                .sorted(Comparator.comparing(SysMenu::getSort))
                .collect(Collectors.toList());
        parent.setChildren(children);
        children.forEach(c -> buildChildren(c, all));
    }
}
