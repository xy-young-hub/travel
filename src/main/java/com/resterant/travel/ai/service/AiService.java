package com.resterant.travel.ai.service;

import com.resterant.travel.ai.Dto.AgentRequest;
import com.resterant.travel.ai.Dto.AgentResponse;
import com.resterant.travel.ai.Dto.ChatHistoryDto;
import com.resterant.travel.ai.Dto.ThreadSummaryDto;
import com.resterant.travel.ai.entity.Chat;
import com.resterant.travel.ai.entity.ThreadId;
import com.resterant.travel.ai.mapper.ChatMapper;
import com.resterant.travel.ai.mapper.ThreadMapper;
import com.resterant.travel.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/**
 * 调用 Python agent 的服务。
 *
 * 做的事情很简单：
 * 1. 校验会话归属（thread_id 是不是当前用户的）
 * 2. 第一次对话时生成 thread_id 并入库
 * 3. 请求 agent 的 /agent 接口，拿到回答
 * 4. 把这一轮对话存进 chat 表
 */
@Service
public class AiService {

    @Autowired
    private RestTemplate restTemplate;

    /** Python Agent 服务地址，可用环境变量 AGENT_BASE_URL 覆盖 */
    @Value("${agent.base-url:http://127.0.0.1:8000}")
    private String agentBaseUrl;

    private final ChatMapper aiMapper;
    private final ThreadMapper threadMapper;

    public AiService(ChatMapper aiMapper, ThreadMapper threadMapper) {
        this.aiMapper = aiMapper;
        this.threadMapper = threadMapper;
    }

    /** Controller 里调用：用户信息从 ThreadLocal 里取 */
    public AgentResponse agent(AgentRequest agentRequest) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new IllegalStateException("未登录");
        }
        return agent(userId, agentRequest);
    }

    /**
     * 指定用户执行一轮对话。
     * SSE 流式接口跑在异步线程里，ThreadLocal 拿不到用户，所以要显式传 userId。
     */
    public AgentResponse agent(Long userId, AgentRequest agentRequest) {
        String threadId = agentRequest.getThreadId();

        // 1. 校验 thread_id 是否属于当前用户
        if (threadId != null && !threadId.isBlank()) {
            Long ownerId = threadMapper.selectByThreadId(threadId);
            if (ownerId == null || !ownerId.equals(userId)) {
                throw new IllegalStateException("会话不存在或无权限访问");
            }
        }

        // 2. 第一次对话：生成 thread_id 并保存
        if (threadId == null || threadId.isBlank()) {
            threadId = "chat-" + UUID.randomUUID();
            ThreadId threadIdObj = new ThreadId();
            threadIdObj.setThreadId(threadId);
            threadIdObj.setUserId(userId);
            threadMapper.insert(threadIdObj);
        }

        // 3. 拼 URL 请求 agent（用 builder 是为了中文自动编码）
        URI uri = UriComponentsBuilder.fromHttpUrl(agentBaseUrl + "/agent")
                .queryParam("thread_id", threadId)
                .queryParam("user_plan", agentRequest.getUserPlan())
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUri();

        AgentResponse agentResponse;
        try {
            agentResponse = restTemplate.postForEntity(uri, null, AgentResponse.class).getBody();
        } catch (ResourceAccessException e) {
            throw new IllegalStateException("agent 服务不可用（超时或未启动）: " + e.getMessage(), e);
        }

        if (agentResponse == null) {
            throw new IllegalStateException("agent 返回空响应");
        }

        // 4. 这一轮对话存库
        Chat chat = new Chat();
        chat.setUserId(userId);
        chat.setThreadId(threadId);
        chat.setTravelDestination(agentResponse.getUserSite());
        chat.setUserMoney(agentResponse.getUserMoney());
        chat.setInterrupt(agentResponse.getInterrupt() != null && agentResponse.getInterrupt());
        chat.setAnswer(agentResponse.getAnswer());
        aiMapper.insert(chat);

        agentResponse.setChatId(chat.getChatId());
        agentResponse.setThreadId(threadId);
        return agentResponse;
    }

    /** 我的历史会话列表 */
    public List<ThreadSummaryDto> listMyThreads() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new IllegalStateException("未登录");
        }
        return threadMapper.selectMyThreads(userId);
    }

    /** 某个会话的历史对话（先校验归属，再请求 agent 的 /agent/history） */
    public ChatHistoryDto getHistory(String threadId) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new IllegalStateException("未登录");
        }

        Long ownerId = threadMapper.selectByThreadId(threadId);
        if (ownerId == null || !ownerId.equals(userId)) {
            throw new IllegalStateException("会话不存在或无权限访问");
        }

        URI uri = UriComponentsBuilder.fromHttpUrl(agentBaseUrl + "/agent/history")
                .queryParam("thread_id", threadId)
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUri();

        try {
            ChatHistoryDto history = restTemplate.getForObject(uri, ChatHistoryDto.class);
            if (history == null) {
                throw new IllegalStateException("agent 返回空响应");
            }
            history.setThreadId(threadId);
            return history;
        } catch (ResourceAccessException e) {
            throw new IllegalStateException("agent 服务不可用（超时或未启动）: " + e.getMessage(), e);
        }
    }
}
