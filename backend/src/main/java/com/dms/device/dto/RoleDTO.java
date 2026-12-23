package com.dms.device.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class RoleDTO {

    private Long id;

    @NotBlank(message = "请输入角色名称")
    private String roleName;

    @NotBlank(message = "请输入角色标识")
    private String roleKey;

    /** 数据范围：1-全部 2-本部门及以下 3-本部门 4-仅本人 */
    private Integer dataScope;

    private Integer orderNum;
    private Integer status;
    private String remark;
    private List<Long> permissionIds;
}
