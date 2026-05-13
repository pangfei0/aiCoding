package com.cloudmonitor.common.base;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PageQuery extends BaseQuery {
    private Integer page = 1;
    private Integer size = 10;
}
