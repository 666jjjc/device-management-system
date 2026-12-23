package com.dms.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.dto.UserDTO;
import com.dms.device.entity.SysUser;
import com.dms.device.security.RequirePerm;
import com.dms.device.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final UserService userService;

    @GetMapping("/page")
    @RequirePerm("system:user:query")
    public Result<IPage<SysUser>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Long deptId,
                                       @RequestParam(required = false) Integer status) {
        return Result.ok(userService.page(pageNum, pageSize, keyword, deptId, status));
    }

    @GetMapping("/{id}")
    @RequirePerm("system:user:query")
    public Result<SysUser> detail(@PathVariable Long id) {
        return Result.ok(userService.detail(id));
    }

    @PostMapping
    @RequirePerm("system:user:add")
    @OperLog("用户管理")
    public Result<Void> save(@Valid @RequestBody UserDTO dto) {
        userService.save(dto);
        return Result.ok();
    }

    @PutMapping
    @RequirePerm("system:user:edit")
    @OperLog("用户管理")
    public Result<Void> update(@Valid @RequestBody UserDTO dto) {
        userService.update(dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("system:user:delete")
    @OperLog("用户管理")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }

    @PutMapping("/reset/{id}")
    @RequirePerm("system:user:reset")
    @OperLog("用户管理")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        userService.resetPassword(id, body == null ? null : body.get("password"));
        return Result.ok();
    }

    @PutMapping("/profile")
    @OperLog("个人中心")
    public Result<Void> profile(@RequestBody UserDTO dto) {
        userService.updateProfile(dto.getNickname(), dto.getPhone(), dto.getEmail(), dto.getAvatar());
        return Result.ok();
    }

    @PutMapping("/password")
    @OperLog("个人中心")
    public Result<Void> changePassword(@RequestBody Map<String, String> body) {
        userService.changePassword(body.get("oldPassword"), body.get("newPassword"));
        return Result.ok();
    }
}
