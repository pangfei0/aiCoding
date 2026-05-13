package com.cloudmonitor.common.base;

import lombok.Data;

@Data
public abstract class BaseQuery {
    private String keyword;
    private String orderBy;
    private Boolean asc = true;
}
