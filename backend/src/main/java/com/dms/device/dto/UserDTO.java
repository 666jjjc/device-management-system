package com.dms.device.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class UserDTO {

    private Long id;

    /** 所属部门/班级 */
    private Long deptId;

    @NotBlank(message = "请输入登录账号")
    private String username;

    /** 新增时必填 */
    private String password;

    @NotBlank(message = "请输入姓名")
    private String nickname;

    private String avatar;
    private String email;
    private String phone;
    private Integer gender;
    private Integer status;
    private String remark;
    private List<Long> roleIds;
}
