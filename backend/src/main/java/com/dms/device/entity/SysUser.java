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
import java.util.List;

/**
 * 系统用户
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属部门（班级/专业/学院） */
    private Long deptId;

    /** 登录账号 */
    private String username;

    /** BCrypt 密码 */
    private String password;

    /** 姓名 */
    private String nickname;

    /** 头像地址 */
    private String avatar;

    private String email;

    private String phone;

    /** 性别：0-未知 1-男 2-女 */
    private Integer gender;

    /** 状态：0-正常 1-停用 */
    private Integer status;

    private String remark;

    @TableLogic
    private Integer delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 部门名称（非数据库字段） */
    @TableField(exist = false)
    private String deptName;

    /** 角色ID集合（非数据库字段） */
    @TableField(exist = false)
    private List<Long> roleIds;

    /** 角色名称集合（非数据库字段） */
    @TableField(exist = false)
    private List<String> roleNames;
}
