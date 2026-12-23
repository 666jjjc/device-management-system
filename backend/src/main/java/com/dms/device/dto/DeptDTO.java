package com.dms.device.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeptDTO {

    private Long id;
    private Long parentId;

    @NotBlank(message = "请输入部门名称")
    private String deptName;

    /** 1-学院 2-专业 3-班级 */
    private Integer deptType;

    private String leader;
    private String phone;
    private Integer orderNum;
    private Integer status;
}
