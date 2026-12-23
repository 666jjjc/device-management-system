package com.dms.device.controller;

import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.dto.LoginDTO;
import com.dms.device.dto.LoginVO;
import com.dms.device.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @OperLog("用户登录")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok("登录成功", authService.login(dto));
    }

    @GetMapping("/info")
    public Result<LoginVO> info() {
        return Result.ok(authService.currentUser());
    }

    @PostMapping("/logout")
    @OperLog("退出登录")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }
}
