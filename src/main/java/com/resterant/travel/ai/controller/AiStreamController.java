package com.resterant.travel.ai.controller;

import com.resterant.travel.ai.Dto.AgentRequest;
import com.resterant.travel.ai.Dto.AgentResponse;
import com.resterant.travel.ai.service.AiService;
import com.resterant.travel.utils.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * AI 对话「流式」接口（SSE）
 *
 * 事件协议：
 *   event: progress  data: {"status":"thinking","elapsed":3}   心跳，告诉前端后端还活着
 *   event: delta     data: {"t":"这段文字"}                     增量文本
 *   event: done      data: {chatId, threadId, userSite, userMoney, interrupt, answer}
 *   event: error     data: {"message":"..."}
 *
 * 说明：上游 Python agent 是阻塞式返回（/agent 一次性给完整答案），
 * 所以这里的流是「Java 拿到完整答案后按片段推送 + 等待期心跳」。
 * 若后续把 Python 侧改成 /agent/stream，只需要把 work() 里的取答案部分换成转发即可。
 */
@RestController
@RequestMapping("/ai")
public class AiStreamController {

    private static final Logger log = LoggerFactory.getLogger(AiStreamController.class);

    /** SSE 超时时间：AI 规划行程可能比较慢，给 3 分钟 */
    private static final long TIMEOUT_MS = 180_000L;

    /** 每次推送的字符数 */
    private static final int CHUNK_SIZE = 24;

    /** 分片之间的间隔（毫秒），形成打字机效果 */
    private static final long CHUNK_DELAY_MS = 18L;

    private final AiService aiService;
    private final org.redisson.api.RedissonClient redissonClient;

    private static final ExecutorService WORKER = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "ai-stream-worker");
        t.setDaemon(true);
        return t;
    });

    private static final ScheduledExecutorService TICKER = Executors.newScheduledThreadPool(2, r -> {
        Thread t = new Thread(r, "ai-stream-ticker");
        t.setDaemon(true);
        return t;
    });

    public AiStreamController(AiService aiService,
                              org.redisson.api.RedissonClient redissonClient) {
        this.aiService = aiService;
        this.redissonClient = redissonClient;
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestBody AgentRequest request) {
        Long userId = UserContext.getCurrentUserId();
        SseEmitter emitter = new SseEmitter(TIMEOUT_MS);

        if (userId == null) {
            // 正常情况会被 TokenInterceptor 拦住，这里兜底
            emitter.completeWithError(new IllegalStateException("未登录"));
            return emitter;
        }

        // 分布式限流：每个用户每分钟最多 5 次流式对话（Redisson RRateLimiter，多实例共享同一份计数）
        org.redisson.api.RRateLimiter limiter =
                redissonClient.getRateLimiter("rate:ai:stream:" + userId);
        limiter.trySetRate(org.redisson.api.RateType.OVERALL, 5, 1,
                org.redisson.api.RateIntervalUnit.MINUTES);
        if (!limiter.tryAcquire(1)) {
            try {
                Map<String, Object> err = new HashMap<>();
                err.put("message", "请求太频繁，请稍后再试（每分钟最多 5 次）");
                emitter.send(SseEmitter.event().name("error").data(err));
            } catch (Exception ignored) {
                // 连接已断
            }
            emitter.complete();
            return emitter;
        }

        final AtomicBoolean finished = new AtomicBoolean(false);
        final long startAt = System.currentTimeMillis();

        // 等待期间的心跳：每 3 秒告诉前端「还在思考」，避免用户以为卡死
        ScheduledFuture<?> ticker = TICKER.scheduleAtFixedRate(() -> {
            if (finished.get()) {
                return;
            }
            try {
                Map<String, Object> beat = new HashMap<>();
                beat.put("status", "thinking");
                beat.put("elapsed", (System.currentTimeMillis() - startAt) / 1000);
                emitter.send(SseEmitter.event().name("progress").data(beat));
            } catch (Exception ignored) {
                // 客户端已断开，忽略
            }
        }, 2, 3, TimeUnit.SECONDS);

        emitter.onCompletion(() -> {
            finished.set(true);
            ticker.cancel(false);
        });
        emitter.onTimeout(() -> {
            finished.set(true);
            ticker.cancel(false);
        });
        emitter.onError(e -> {
            finished.set(true);
            ticker.cancel(false);
        });

        WORKER.submit(() -> {
            try {
                emitter.send(SseEmitter.event().name("start").data(new HashMap<String, Object>()));

                AgentResponse response = aiService.agent(userId, request);

                finished.set(true);
                ticker.cancel(false);

                String answer = response.getAnswer() == null ? "" : response.getAnswer();

                // 按固定长度切分，逐片推送
                for (int i = 0; i < answer.length(); i += CHUNK_SIZE) {
                    int end = Math.min(answer.length(), i + CHUNK_SIZE);
                    Map<String, Object> delta = new HashMap<>();
                    delta.put("t", answer.substring(i, end));
                    emitter.send(SseEmitter.event().name("delta").data(delta));
                    sleepQuietly(CHUNK_DELAY_MS);
                }

                Map<String, Object> done = new HashMap<>();
                done.put("chatId", response.getChatId());
                done.put("threadId", response.getThreadId());
                done.put("userSite", response.getUserSite());
                done.put("userMoney", response.getUserMoney());
                done.put("interrupt", response.getInterrupt());
                done.put("answer", answer);
                done.put("elapsed", System.currentTimeMillis() - startAt);
                emitter.send(SseEmitter.event().name("done").data(done));
                emitter.complete();
            } catch (Exception ex) {
                finished.set(true);
                ticker.cancel(false);
                log.warn("AI 流式对话失败: {}", ex.getMessage());
                Map<String, Object> err = new HashMap<>();
                err.put("message", ex.getMessage() == null ? "AI 服务异常" : ex.getMessage());
                try {
                    emitter.send(SseEmitter.event().name("error").data(err));
                } catch (Exception ignored) {
                    // 连接已断
                }
                emitter.complete();
            }
        });

        return emitter;
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
