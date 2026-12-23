package com.dms.device.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备维修工单
 */
@Data
@TableName("device_repair")
public class DeviceRepair implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long deviceId;

    /** 报修班级/部门 */
    private Long deptId;

    /** 故障描述 */
    private String faultDesc;

    /** 处理状态：0-待处理 1-维修中 2-已完成 */
    private Integer repairStatus;

    /** 报修人 */
    private String reporter;

    /** 维修人 */
    private String repairer;

    private LocalDateTime repairTime;

    private BigDecimal cost;

    /** 维修结果 */
    private String result;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String deviceName;

    @TableField(exist = false)
    private String deviceCode;

    @TableField(exist = false)
    private String deptName;
}
