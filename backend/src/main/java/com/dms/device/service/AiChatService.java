package com.dms.device.service;

import com.dms.device.ai.DeviceTools;
import com.dms.device.security.LoginUser;
import com.dms.device.security.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI 设备助手服务（Spring AI 2.0 + DeepSeek + 工具调用）
 */
@Slf4j
@Service
public class AiChatService {

    private static final String HISTORY_KEY = "dms:ai:chat:";
    private static final String USER_TAG = "USER::";
    private static final String AI_TAG = "AI::";

    private static final String SYSTEM_PROMPT = """
            你是「设备管理系统」的 AI 设备管理助手，服务对象是学校的设备管理员、老师和学生。
            你的职责：
            1. 回答设备相关问题：设备数量、分布、状态、归属班级、机房/教室/宿舍设备、维修工单等；
            2. 必须优先调用工具查询系统中的真实数据，严禁编造设备编号、数量或维修记录；
            3. 回答使用简体中文，条理清晰，必要时用短列表，不要输出 Markdown 表格以外的复杂格式；
            4. 如果工具没有查到数据，如实说明“系统中暂无相关记录”，并给出可执行的建议；
            5. 不回答与设备管理无关的闲聊、政治、违法等话题，遇到时礼貌拒绝并引导回设备管理。
            """;

    private final ChatClient chatClient;
    private final DeviceTools deviceTools;
    private final StringRedisTemplate redisTemplate;
    private final Map<String, List<String>> localHistory = new ConcurrentHashMap<>();

    @Value("${dms.ai-memory-turns:10}")
    private int memoryTurns;

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    private static final String KEY_TIP = "AI 助手尚未配置 DeepSeek Key。请打开 backend/src/main/resources/application.yml，"
            + "把 spring.ai.openai.api-key 改为你的 DeepSeek Key（形如 sk-xxxxxxxx），或设置环境变量 DEEPSEEK_API_KEY 后重启后端。"
            + "配置完成后我就能帮你查询设备数量、分布、状态和维修工单。";

    /** 判断 Key 是否仍为占位值 */
    private boolean keyNotConfigured() {
        return apiKey == null || apiKey.isBlank() || apiKey.contains("your-deepseek")
                || apiKey.contains("替换") || apiKey.length() < 20;
    }

    public AiChatService(ChatClient.Builder builder, DeviceTools deviceTools, StringRedisTemplate redisTemplate) {
        this.chatClient = builder.build();
        this.deviceTools = deviceTools;
        this.redisTemplate = redisTemplate;
    }

    /** 发起一次对话 */
    public String chat(String sessionId, String question) {
        if (keyNotConfigured()) {
            log.warn("DeepSeek Key 未配置，返回配置指引");
            return KEY_TIP;
        }
        String sid = (sessionId == null || sessionId.isBlank()) ? "default" : sessionId;
        String history = buildHistoryText(sid);
        LoginUser user = UserContext.get();
        String userContext = user == null ? "" :
                "\n当前登录用户：" + user.getNickname() + "，部门：" + user.getDeptName() + "。";

        String prompt = (history.isEmpty() ? "" : "以下是最近的历史对话，供你理解上下文：\n" + history + "\n")
                + userContext
                + "\n用户本次问题：" + question;

        try {
            String answer = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(prompt)
                    .tools(deviceTools)
                    .call()
                    .content();

            if (answer == null || answer.isBlank()) {
                answer = "抱歉，我暂时没有获取到有效回答，请换个问法再试一次。";
            }
            saveHistory(sid, question, answer);
            return answer;
        } catch (Exception e) {
            log.error("AI 对话失败", e);
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.contains("401") || msg.contains("Unauthorized") || msg.contains("api key")) {
                return "AI 助手调用失败：DeepSeek API Key 无效。请在 backend/src/main/resources/application.yml "
                        + "中配置 spring.ai.openai.api-key（或设置环境变量 DEEPSEEK_API_KEY）后重启后端。";
            }
            return "AI 助手暂时不可用：" + msg + "。请检查网络、DeepSeek 账户余额以及后端控制台日志。";
        }
    }

    /** 会话历史 */
    public List<Map<String, String>> history(String sessionId) {
        String sid = (sessionId == null || sessionId.isBlank()) ? "default" : sessionId;
        List<String> raw = readRaw(sid);
        List<Map<String, String>> result = new ArrayList<>();
        for (String item : raw) {
            if (item.startsWith(USER_TAG)) {
                result.add(Map.of("role", "user", "content", item.substring(USER_TAG.length())));
            } else if (item.startsWith(AI_TAG)) {
                result.add(Map.of("role", "ai", "content", item.substring(AI_TAG.length())));
            }
        }
        return result;
    }

    public void clear(String sessionId) {
        String sid = (sessionId == null || sessionId.isBlank()) ? "default" : sessionId;
        try {
            redisTemplate.delete(HISTORY_KEY + sid);
        } catch (Exception e) {
            log.warn("清空 Redis 会话失败: {}", e.getMessage());
        }
        localHistory.remove(sid);
    }

    private String buildHistoryText(String sid) {
        List<String> raw = readRaw(sid);
        if (raw.isEmpty()) {
            return "";
        }
        List<String> recent = raw.subList(Math.max(0, raw.size() - memoryTurns * 2), raw.size());
        StringBuilder sb = new StringBuilder();
        for (String item : recent) {
            if (item.startsWith(USER_TAG)) {
                sb.append("用户：").append(item.substring(USER_TAG.length())).append('\n');
            } else if (item.startsWith(AI_TAG)) {
                sb.append("助手：").append(item.substring(AI_TAG.length())).append('\n');
            }
        }
        return sb.toString().trim();
    }

    private void saveHistory(String sid, String question, String answer) {
        List<String> items = List.of(USER_TAG + question, AI_TAG + answer);
        try {
            for (String item : items) {
                redisTemplate.opsForList().rightPush(HISTORY_KEY + sid, item);
            }
            redisTemplate.opsForList().trim(HISTORY_KEY + sid, -memoryTurns * 2L, -1);
        } catch (Exception e) {
            log.warn("Redis 不可用，AI 会话暂存本机内存: {}", e.getMessage());
            List<String> local = localHistory.computeIfAbsent(sid, k -> new ArrayList<>());
            local.addAll(items);
            while (local.size() > memoryTurns * 2) {
                local.removeFirst();
            }
            if (localHistory.size() > 200) {
                localHistory.clear();
            }
        }
    }

    private List<String> readRaw(String sid) {
        try {
            List<String> list = redisTemplate.opsForList().range(HISTORY_KEY + sid, 0, -1);
            if (list != null && !list.isEmpty()) {
                return list;
            }
        } catch (Exception e) {
            log.warn("Redis 读取会话失败: {}", e.getMessage());
        }
        return new ArrayList<>(localHistory.getOrDefault(sid, List.of()));
    }

    /** 推荐问题 */
    public List<Map<String, String>> suggestions() {
        List<Map<String, String>> list = new ArrayList<>();
        list.add(Map.of("title", "设备总览", "question", "现在全校设备总体情况怎么样？在用和维修中各有多少台？"));
        list.add(Map.of("title", "班级设备", "question", "24级计算机科学与技术1班目前有多少台设备？使用情况如何？"));
        list.add(Map.of("title", "机房设备", "question", "计算机学院的机房设备都分布在哪些教室？状态正常吗？"));
        list.add(Map.of("title", "维修情况", "question", "最近有哪些设备在维修？处理进度怎么样？"));
        list.add(Map.of("title", "宿舍设备", "question", "学生宿舍的设备主要是哪些类型？有多少台？"));
        return list;
    }
}
