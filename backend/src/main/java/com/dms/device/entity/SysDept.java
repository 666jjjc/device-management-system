package com.dms.device.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 部门（学院 / 专业 / 班级 三级树）
 */
@Data
@TableName("sys_dept")
public class SysDept implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 上级部门ID，顶级为0 */
    private Long parentId;

    /** 祖级列表，如 0,1,5 */
    private String ancestors;

    /** 部门名称 */
    private String deptName;

    /** 部门类型：1-学院 2-专业 3-班级 */
    private Integer deptType;

    /** 负责人 */
    private String leader;

    /** 联系电话 */
    private String phone;

    /** 排序 */
    private Integer orderNum;

    /** 状态：0-正常 1-停用 */
    private Integer status;

    @TableLogic
    private Integer delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 子部门（非数据库字段） */
    @TableField(exist = false)
    private List<SysDept> children = new ArrayList<>();
}
