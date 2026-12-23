package com.dms.device.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 前端路由菜单
 */
@Data
public class RouteVO {

    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String icon;
    /** 1-模块 2-目录 */
    private Integer type;
    private List<RouteVO> children = new ArrayList<>();
}
