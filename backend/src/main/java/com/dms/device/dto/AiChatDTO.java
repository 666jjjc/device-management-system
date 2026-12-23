package com.dms.device.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiChatDTO {

    /** 会话ID，前端生成（如 UUID） */
    private String sessionId;

    @NotBlank(message = "请输入要咨询的问题")
    private String question;
}
