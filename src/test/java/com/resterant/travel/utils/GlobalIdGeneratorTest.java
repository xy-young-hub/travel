package com.resterant.travel.utils;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 全局 ID 工具自测：验证唯一性、递增趋势、UUID 格式。
 * 说明：这个类只验证工具本身，业务代码目前没有调用它。
 */
class GlobalIdGeneratorTest {

    @Test
    void snowflakeIdShouldBeUniqueAndPositive() {
        int count = 5_000;
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        for (int i = 0; i < count; i++) {
            ids.add(GlobalIdGenerator.nextId());
        }
        assertEquals(count, ids.size(), "同一线程生成的雪花 ID 必须唯一");
        ids.forEach(id -> assertTrue(id > 0, "雪花 ID 必须是正数"));
    }

    @Test
    void snowflakeIdShouldBeTrendIncreasing() {
        long previous = GlobalIdGenerator.nextId();
        for (int i = 0; i < 1_000; i++) {
            long current = GlobalIdGenerator.nextId();
            assertTrue(current > previous, "雪花 ID 应当趋势递增");
            previous = current;
        }
    }

    @Test
    void snowflakeIdShouldBeUniqueAcrossThreads() throws Exception {
        int threads = 8;
        int perThread = 2_000;
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                try {
                    start.await();
                    for (int i = 0; i < perThread; i++) {
                        ids.add(GlobalIdGenerator.nextId());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        assertTrue(done.await(30, TimeUnit.SECONDS), "并发生成超时");
        pool.shutdownNow();

        assertEquals(threads * perThread, ids.size(), "多线程下雪花 ID 也不能重复");
    }

    @Test
    void uuidShouldHaveExpectedFormat() {
        String uuid = GlobalIdGenerator.uuid();
        assertNotNull(uuid);
        assertEquals(36, uuid.length(), "标准 UUID 应为 36 位");
        assertEquals('4', uuid.charAt(14), "UUID 版本位应为 4");

        String noDash = GlobalIdGenerator.uuidNoDash();
        assertEquals(32, noDash.length(), "去横线 UUID 应为 32 位");

        String withPrefix = GlobalIdGenerator.uuidWithPrefix("order");
        assertTrue(withPrefix.startsWith("order_"), "应带业务前缀");
        assertEquals("order_".length() + 16, withPrefix.length(), "前缀 + 16 位短 ID");
    }

    @Test
    void uuidShouldBeUnique() {
        Set<String> set = ConcurrentHashMap.newKeySet();
        for (int i = 0; i < 10_000; i++) {
            set.add(GlobalIdGenerator.uuidNoDash());
        }
        assertEquals(10_000, set.size(), "UUID 不应重复");
    }

    @Test
    void blankPrefixShouldNotProduceUnderscore() {
        String id = GlobalIdGenerator.uuidWithPrefix("  ");
        assertTrue(!id.startsWith("_"), "空前缀不应以下划线开头");
    }
}
