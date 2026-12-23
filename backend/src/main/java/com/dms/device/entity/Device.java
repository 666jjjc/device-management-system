package com.dms.device.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 设备台账
 */
@Data
@TableName("device")
public class Device implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设备编号，唯一 */
    private String deviceCode;

    /** 设备名称 */
    private String deviceName;

    /** 设备分类 */
    private Long categoryId;

    /** 归属班级部门（sys_dept 中 dept_type=3 的班级） */
    private Long deptId;

    /** 使用场所类型：1-机房 2-教室 3-宿舍 */
    private Integer locationType;

    /** 具体场所名称，如 实训楼A305机房 / 6号宿舍楼412 */
    private String roomName;

    private String brand;

    private String model;

    /** IP 地址（机房设备） */
    private String ip;

    /** MAC 地址 */
    private String mac;

    private LocalDate purchaseDate;

    private BigDecimal price;

    /** 状态：1-在用 2-闲置 3-维修中 4-已报废 */
    private Integer status;

    /** 设备图片（MinIO 访问地址） */
    private String imageUrl;

    /** 设备详情（富文本 HTML） */
    private String detailHtml;

    private String remark;

    /** 创建人ID（数据权限“仅本人”使用） */
    private Long createBy;

    @TableLogic
    private Integer delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // ================= 非数据库字段 =================

    @TableField(exist = false)
    private String categoryName;

    @TableField(exist = false)
    private String deptName;

    @TableField(exist = false)
    private String collegeName;
}
