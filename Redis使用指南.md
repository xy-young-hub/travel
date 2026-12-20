# Redis 使用指南

## ✅ 问题已修复

之前 Redis 无法使用的原因：
1. ❌ **Redis 配置被注释** - application.yml 中 redis 配置未启用
2. ❌ **CacheClient 引用错误** - 引用了其他项目 (`com.hmdp`) 的类
3. ❌ **缺少配置类** - 没有 Redis 序列化配置

---

## 📦 已完成的修复

### 1. 启用 Redis 配置
**文件**: `application.yml`
```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password:  # 如果有密码填写这里
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
        max-wait: 100ms
```

### 2. 修复 CacheClient
**文件**: `utils/CacheClient.java`
- ✅ 移除了错误的 `com.hmdp` 包引用
- ✅ 添加了本地常量定义
- ✅ 修复了线程池配置

### 3. 新增 Redis 配置类
**文件**: `config/RedisConfig.java`
- ✅ 配置 JSON 序列化
- ✅ 支持复杂对象存储

### 4. 新增示例代码
- ✅ `RedisExampleService.java` - 使用示例
- ✅ `RedisTestController.java` - 测试接口

---

## 🚀 快速开始

### 前置条件
确保 Redis 已启动：
```bash
# Windows
redis-server.exe

# Linux
sudo systemctl start redis
```

### 测试 Redis 功能

启动项目后，可以使用以下接口测试：

#### 1. 设置值
```bash
curl -X POST "http://localhost:8080/redis/set?key=test&value=hello"
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

#### 2. 获取值
```bash
curl http://localhost:8080/redis/get?key=test
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": "hello"
}
```

#### 3. 设置带过期时间的值（60秒）
```bash
curl -X POST "http://localhost:8080/redis/setWithExpire?key=temp&value=data&timeout=60"
```

#### 4. 删除值
```bash
curl -X DELETE "http://localhost:8080/redis/delete?key=test"
```

#### 5. 计数器
```bash
# 增加计数
curl -X POST "http://localhost:8080/redis/increment?key=views"

# 获取计数
curl http://localhost:8080/redis/counter?key=views
```

---

## 💡 代码中使用 Redis

### 方式 1：直接使用 StringRedisTemplate（推荐用于简单字符串）

```java
@Service
public class YourService {
    
    private final StringRedisTemplate stringRedisTemplate;
    
    public YourService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }
    
    // 设置值
    public void setValue(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }
    
    // 设置值（带过期时间）
    public void setValueWithExpire(String key, String value, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, value, timeout, unit);
    }
    
    // 获取值
    public String getValue(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }
    
    // 删除值
    public void deleteValue(String key) {
        stringRedisTemplate.delete(key);
    }
}
```

### 方式 2：使用 CacheClient 工具类（推荐用于复杂对象）

```java
@Service
public class YourService {
    
    private final CacheClient cacheClient;
    
    public YourService(CacheClient cacheClient) {
        this.cacheClient = cacheClient;
    }
    
    // 缓存对象（自动序列化为 JSON）
    public void cacheUser(Long userId, User user) {
        String key = "user:" + userId;
        cacheClient.set(key, user, 30, TimeUnit.MINUTES);
    }
    
    // 逻辑过期缓存（热点数据）
    public void cacheHotData(String key, Object data) {
        cacheClient.setWithLogicalExpire(key, data, 24, TimeUnit.HOURS);
    }
}
```

### 方式 3：使用 RedisTemplate（支持复杂数据结构）

```java
@Service
public class YourService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    public YourService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    
    // 存储对象
    public void saveObject(String key, Object obj) {
        redisTemplate.opsForValue().set(key, obj);
    }
    
    // 获取对象
    public Object getObject(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    // Hash 操作
    public void hashSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }
    
    // List 操作
    public void listPush(String key, Object value) {
        redisTemplate.opsForList().leftPush(key, value);
    }
}
```

---

## 📊 Redis 常用操作

| 操作 | 代码 | 说明 |
|------|------|------|
| 设置值 | `opsForValue().set(key, value)` | 存储字符串 |
| 获取值 | `opsForValue().get(key)` | 获取字符串 |
| 设置过期 | `opsForValue().set(key, value, time, unit)` | 带过期时间 |
| 删除 | `delete(key)` | 删除键 |
| 判断存在 | `hasKey(key)` | 返回 boolean |
| 自增 | `opsForValue().increment(key)` | 计数器 +1 |
| Hash 设置 | `opsForHash().put(key, field, value)` | 哈希表 |
| List 插入 | `opsForList().leftPush(key, value)` | 列表左插 |
| Set 添加 | `opsForSet().add(key, value)` | 集合添加 |

---

## 🎯 实际应用场景

### 1. 缓存用户信息
```java
public UserDto getUserById(Long userId) {
    String key = "user:info:" + userId;
    
    // 1. 先从 Redis 获取
    String json = stringRedisTemplate.opsForValue().get(key);
    if (json != null) {
        return JSONUtil.toBean(json, UserDto.class);
    }
    
    // 2. Redis 没有，查询数据库
    User user = userMapper.selectById(userId);
    if (user != null) {
        // 3. 写入 Redis（缓存 30 分钟）
        String userJson = JSONUtil.toJsonStr(user);
        stringRedisTemplate.opsForValue().set(key, userJson, 30, TimeUnit.MINUTES);
    }
    
    return convertToDto(user);
}
```

### 2. 缓存热门帖子
```java
public List<PostDto> getHotPosts() {
    String key = "post:hot:top10";
    
    // 尝试从缓存获取
    String json = stringRedisTemplate.opsForValue().get(key);
    if (json != null) {
        return JSONUtil.toList(json, PostDto.class);
    }
    
    // 查询数据库
    List<Post> posts = postMapper.selectHotPosts(10);
    List<PostDto> dtos = posts.stream().map(this::convertToDto).collect(Collectors.toList());
    
    // 缓存 10 分钟
    stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(dtos), 10, TimeUnit.MINUTES);
    
    return dtos;
}
```

### 3. 点赞计数
```java
public void likePost(Long postId, Long userId) {
    String likeKey = "post:like:" + postId;
    String userKey = "user:like:posts:" + userId;
    
    // Redis 记录点赞
    stringRedisTemplate.opsForSet().add(likeKey, userId.toString());
    stringRedisTemplate.opsForSet().add(userKey, postId.toString());
    
    // 异步更新数据库...
}

public Long getLikeCount(Long postId) {
    String key = "post:like:" + postId;
    return stringRedisTemplate.opsForSet().size(key);
}
```

---

## ⚠️ 注意事项

1. **Redis 必须启动** - 项目启动前确保 Redis 服务运行中
2. **密码配置** - 如果 Redis 有密码，在 `application.yml` 中配置
3. **序列化** - 复杂对象使用 `CacheClient` 或自定义 `RedisTemplate`
4. **缓存穿透** - 使用 `CacheClient.queryWithPassThrough()` 防止
5. **缓存雪崩** - 设置随机过期时间
6. **缓存击穿** - 使用分布式锁 `tryLock()`

---

## 🧪 验证 Redis 连接

启动项目后，查看日志是否有以下信息：
```
✅ 正常: Lettuce 连接到 Redis
❌ 错误: Connection refused (Redis 未启动)
❌ 错误: NOAUTH Authentication required (密码错误)
```

也可以使用 Redis 命令行验证：
```bash
redis-cli
127.0.0.1:6379> ping
PONG
127.0.0.1:6379> keys *
(empty list or set)
```

---

## 📝 总结

现在你的项目已经完整支持 Redis 的 set 和 get 功能：

- ✅ 配置已启用
- ✅ CacheClient 已修复
- ✅ 提供了测试接口
- ✅ 提供了使用示例

直接在代码中注入 `StringRedisTemplate` 或 `CacheClient` 即可使用！
