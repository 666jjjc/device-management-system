package com.dms.device.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 权限（三级：1-模块 2-目录 3-按钮）
 */
@Data
@TableName("sys_permission")
public class SysPermission implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId;

    /** 权限名称 */
    private String permName;

    /** 类型：1-模块 2-目录 3-按钮 */
    private Integer permType;

    /** 权限标识，如 device:list:add */
    private String perms;

    /** 路由地址 */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 菜单图标（Element Plus 图标名） */
    private String icon;

    private Integer orderNum;

    /** 是否显示：0-显示 1-隐藏 */
    private Integer visible;

    /** 状态：0-正常 1-停用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private List<SysPermission> children = new ArrayList<>();
}
