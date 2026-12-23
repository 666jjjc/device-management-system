package com.dms.device.security;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 当前登录用户上下文对象
 */
@Data
@Builder
public class LoginUser {

    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Long deptId;
    private String deptName;
    @Builder.Default
    private List<String> roleKeys = new ArrayList<>();
    @Builder.Default
    private List<String> perms = new ArrayList<>();
    /** 数据范围：1-全部 2-本部门及以下 3-本部门 4-仅本人 */
    private Integer dataScope;
    private String token;

    /** 是否超级管理员 */
    public boolean isAdmin() {
        return roleKeys != null && roleKeys.contains("admin");
    }
}
