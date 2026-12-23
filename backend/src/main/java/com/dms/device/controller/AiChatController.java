package com.dms.device.controller;

import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.dto.AiChatDTO;
import com.dms.device.service.AiChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping("/chat")
    @OperLog("AI 设备助手")
    public Result<Map<String, String>> chat(@Valid @RequestBody AiChatDTO dto) {
        String answer = aiChatService.chat(dto.getSessionId(), dto.getQuestion());
        return Result.ok(Map.of("answer", answer, "question", dto.getQuestion()));
    }

    @GetMapping("/history")
    public Result<List<Map<String, String>>> history(@RequestParam(required = false) String sessionId) {
        return Result.ok(aiChatService.history(sessionId));
    }

    @DeleteMapping("/chat")
    public Result<Void> clear(@RequestParam(required = false) String sessionId) {
        aiChatService.clear(sessionId);
        return Result.ok();
    }

    @GetMapping("/suggestions")
    public Result<List<Map<String, String>>> suggestions() {
        return Result.ok(aiChatService.suggestions());
    }
}
