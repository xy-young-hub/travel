package com.resterant.travel.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * RedisIdWorker 自测（用 Mockito 模拟 Redis，不依赖真实 Redis 服务）
 */
@ExtendWith(MockitoExtension.class)
class RedisIdWorkerTest {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private RedisIdWorker worker;

    @BeforeEach
    void setUp() {
        lenient().when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        worker = new RedisIdWorker(stringRedisTemplate);
    }

    @Test
    void idShouldBeMonotonicallyIncreasing() {
        when(valueOperations.increment(anyString())).thenReturn(1L, 2L, 3L);

        long a = worker.nextId("order");
        long b = worker.nextId("order");
        long c = worker.nextId("order");

        assertTrue(b > a, "后生成的 ID 必须更大");
        assertTrue(c > b, "后生成的 ID 必须更大");
    }

    @Test
    void lowBitsShouldBeSequenceAndHighBitsTimestamp() {
        when(valueOperations.increment(anyString())).thenReturn(1L, 2L);

        long id = worker.nextId("post");

        // 低 32 位 = 序列号
        assertEquals(1L, id & 0xFFFFFFFFL, "低 32 位应为序列号");
        // 高 32 位 = 距 2023-01-01 的秒数，应接近当前时间
        long timestamp = id >> 32;
        long expected = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC) - 1672531200L;
        assertTrue(Math.abs(timestamp - expected) <= 5, "高 32 位应为时间戳（秒）");
    }

    @Test
    void keyShouldContainPrefixAndDate() {
        when(valueOperations.increment(anyString())).thenReturn(1L);

        worker.nextId("order");

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(valueOperations).increment(captor.capture());
        String key = captor.getValue();

        assertTrue(key.startsWith("icr:order:"), "key 应包含业务前缀，实际=" + key);
        String datePart = key.substring("icr:order:".length());
        assertEquals(8, datePart.length(), "日期应为 yyyyMMdd 8 位");
    }

    @Test
    void differentPrefixShouldUseDifferentKey() {
        when(valueOperations.increment(anyString())).thenReturn(1L);

        worker.nextId("order");
        worker.nextId("post");

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(valueOperations, org.mockito.Mockito.times(2)).increment(captor.capture());
        assertEquals(2, captor.getAllValues().stream().distinct().count(), "不同业务前缀应使用不同 key");
    }

    @Test
    void defaultPrefixShouldWork() {
        when(valueOperations.increment(anyString())).thenReturn(9L);
        long id = worker.nextId();
        assertEquals(9L, id & 0xFFFFFFFFL);
    }

    @Test
    void blankPrefixShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> worker.nextId(" "));
        assertThrows(IllegalArgumentException.class, () -> worker.nextId(null));
    }
}
