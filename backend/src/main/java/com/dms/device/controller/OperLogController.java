package com.dms.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dms.device.common.Result;
import com.dms.device.entity.SysOperLog;
import com.dms.device.mapper.SysOperLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/monitor/log")
@RequiredArgsConstructor
public class OperLogController {

    private final SysOperLogMapper operLogMapper;

    @GetMapping("/page")
    public Result<IPage<SysOperLog>> page(@RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "10") int pageSize,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Integer status) {
        Page<SysOperLog> page = new Page<>(pageNum, pageSize);
        return Result.ok(operLogMapper.selectPage(page, Wrappers.<SysOperLog>lambdaQuery()
                .like(keyword != null && !keyword.isBlank(), SysOperLog::getOperName, keyword)
                .or(keyword != null && !keyword.isBlank())
                .like(keyword != null && !keyword.isBlank(), SysOperLog::getTitle, keyword)
                .eq(status != null, SysOperLog::getStatus, status)
                .orderByDesc(SysOperLog::getOperTime)));
    }
}
