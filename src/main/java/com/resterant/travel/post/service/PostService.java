package com.resterant.travel.post.service;


import com.alibaba.fastjson2.JSON;
import com.resterant.travel.ai.entity.Chat;
import com.resterant.travel.ai.mapper.ChatMapper;
import com.resterant.travel.commen.response.PageResult;
import com.resterant.travel.comment.mapper.CommentMapper;
import com.resterant.travel.like.mapper.PostLikeMapper;
import com.resterant.travel.like.service.LikeService;
import com.resterant.travel.notification.mapper.NotificationMapper;
import com.resterant.travel.post.Dto.PostDto;
import com.resterant.travel.post.Dto.RequestPost;
import com.resterant.travel.post.entity.IsDeleted;
import com.resterant.travel.post.entity.Post;
import com.resterant.travel.post.mapper.DeleteMapper;
import com.resterant.travel.post.mapper.PostMapper;
import com.resterant.travel.user.entity.User;
import com.resterant.travel.user.mapper.UserMapper;
import com.resterant.travel.utils.RedisData;
import com.resterant.travel.utils.UserContext;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostMapper postMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ChatMapper chatMapper;
    private final PostLikeMapper postLikeMapper;
    private final CommentMapper commentMapper;
    private final LikeService likeService;
    private final DeleteMapper deleteMapper;
    private final UserMapper userMapper;
    private final RedissonClient redissonClient;

    public PostService(PostMapper postMapper, LikeService likeService, DeleteMapper deleteMapper,
                       StringRedisTemplate stringRedisTemplate, ChatMapper chatMapper, PostLikeMapper postLikeMapper,
                       CommentMapper commentMapper, NotificationMapper notificationMapper,
                       UserMapper userMapper, RedissonClient redissonClient)
    {
        this.postMapper = postMapper;
        this.chatMapper = chatMapper;
        this.postLikeMapper = postLikeMapper;
        this.commentMapper = commentMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.likeService = likeService;
        this.deleteMapper = deleteMapper;
        this.userMapper = userMapper;
        this.redissonClient = redissonClient;
    }

    public PostDto addPost(RequestPost requestPost)
    {
        //先校验看用户是否拥有该聊天记录的访问权限
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new IllegalStateException("请先登录");
        }

        Chat chat = chatMapper.selectById(requestPost.getChatId());
        if (chat == null) {
            throw new IllegalStateException("聊天记录不存在");
        }
        if (!Objects.equals(chat.getUserId(), userId)) {
            throw new IllegalStateException("无权限访问其他人的聊天记录");
        }

        if (Boolean.TRUE.equals(chat.getInterrupt())) {
            throw new IllegalStateException("聊天记录已中断，不是最终版本");
        }

        //通过聊天记录来获取帖子内容
        Post entity = new Post();
        entity.setChatId(requestPost.getChatId());
        entity.setPostContent(requestPost.getPostContent());
        entity.setAiContent(chat.getAnswer());
        entity.setPeopleMoney(chat.getUserMoney());
        entity.setUserId(userId);
        entity.setTravelDestination(chat.getTravelDestination());
        postMapper.insert(entity);

        // 构造返回对象
        PostDto postDto = new PostDto();
        postDto.setId(entity.getPostId());
        postDto.setChatId(entity.getChatId());
        postDto.setPostContent(entity.getPostContent());
        postDto.setAiContent(entity.getAiContent());
        postDto.setPeopleMoney(entity.getPeopleMoney());
        postDto.setUserId(entity.getUserId());
        postDto.setUserName(UserContext.getCurrentUsername());
        postDto.setTravelDestination(entity.getTravelDestination());
        postDto.setLikeCount(0L);
        postDto.setLiked(false);
        postDto.setCommentCount(0L);
        postDto.setComments(null);
        return postDto;
    }

    /** 帖子缓存的 key 前缀 */
    private static final String POST_CACHE = "cache:post:";

    /** 逻辑过期时间：10 分钟 */
    private static final long CACHE_MINUTES = 10;

    /** 空值缓存时间：2 分钟（防止缓存穿透） */
    private static final long NULL_MINUTES = 2;

    /** 空值标记：数据库里也查不到时，往 Redis 写这个字符串 */
    private static final String NULL_VALUE = "NULL";

    /**
     * 帖子详情（三个缓存问题一起解决，写法尽量直白）
     *
     * 1. 缓存穿透：查不到的 id 也缓存一个 "NULL"，2 分钟内不再打数据库
     * 2. 缓存雪崩：key 不设过期时间，过期时间放在 RedisData 里（逻辑过期），不会集体失效
     * 3. 缓存击穿：数据过期后，用 Redisson 锁保证只有一个线程去查库，其他线程先拿旧数据
     */
    public PostDto getPost(Long id)
    {
        String key = POST_CACHE + id;

        // 1. 先看 Redis 里有没有
        String json = stringRedisTemplate.opsForValue().get(key);

        // 2. 命中的是空值标记 → 说明这个 id 查过但没有数据，直接返回 null
        if (NULL_VALUE.equals(json)) {
            return null;
        }

        // 3. 命中真实数据 → 判断逻辑过期时间
        if (json != null) {
            RedisData redisData = JSON.parseObject(json, RedisData.class);
            PostDto dto = JSON.parseObject(String.valueOf(redisData.getData()), PostDto.class);

            // 还没过期，直接返回
            if (redisData.getExpireTime().isAfter(LocalDateTime.now())) {
                return dto;
            }
            // 已过期：重建缓存（这次先把旧数据返回给用户）
            rebuildCache(id, key);
            return dto;
        }

        // 4. 完全没有缓存 → 查库并写入缓存
        return rebuildCache(id, key);
    }

    /**
     * 重建缓存：加 Redisson 分布式锁，保证同一时间只有一个线程查库
     */
    private PostDto rebuildCache(Long id, String key)
    {
        RLock lock = redissonClient.getLock("lock:post:" + id);

        // 抢不到锁说明别人正在重建，直接返回 null，不傻等
        if (!lock.tryLock()) {
            return null;
        }

        try {
            // 双重检查：可能刚刚别的线程已经重建好了
            String json = stringRedisTemplate.opsForValue().get(key);
            if (json != null && !NULL_VALUE.equals(json)) {
                RedisData redisData = JSON.parseObject(json, RedisData.class);
                return JSON.parseObject(String.valueOf(redisData.getData()), PostDto.class);
            }

            // 查数据库
            PostDto dto = loadPostDetail(id);

            // 数据库也没有 → 缓存空值，2 分钟内的相同请求不会再来打库
            if (dto == null) {
                stringRedisTemplate.opsForValue().set(key, NULL_VALUE, NULL_MINUTES, TimeUnit.MINUTES);
                return null;
            }

            // 写入逻辑过期缓存：数据 + 过期时间一起存，key 本身不设过期
            RedisData redisData = new RedisData();
            redisData.setData(JSON.toJSONString(dto));
            redisData.setExpireTime(LocalDateTime.now().plusMinutes(CACHE_MINUTES));
            stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(redisData));

            return dto;
        } finally {
            // 一定要释放锁
            lock.unlock();
        }
    }

    /** 从数据库查帖子详情（缓存没命中时才会走到这里） */
    private PostDto loadPostDetail(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null || isDeleted(id)) {
            return null;
        }
        PostDto dto = toDto(post, loadUserNames(Collections.singletonList(post)), false);
        dto.setComments(commentMapper.selectContentsByPostId(id));
        return dto;
    }

    public List<PostDto> getPostsByAddress(String address)
    {
        List<Post> posts = postMapper.selectPostByAddress(address);
        if (posts == null || posts.isEmpty())
        {
            return new ArrayList<>();
        }
        Map<Long, String> names = loadUserNames(posts);
        List<PostDto> postDtos = new ArrayList<>();
        for (Post post : posts) {
            if (isDeleted(post.getPostId())) {
                continue;
            }
            postDtos.add(toDto(post, names, false));
        }
        return postDtos;
    }

    /**
     * 热门帖子列表（Top 10）
     * 直接按 post_like 表的真实点赞数排序，避免 Redis ZSet 与数据库不一致
     */
    public List<PostDto> getHotPosts() {
        return listFeed(1, 10, "hot", null).getList();
    }

    /**
     * 社区信息流分页
     *
     * @param page    页码，从 1 开始
     * @param size    每页条数（最大 50）
     * @param sort    latest=最新，hot=最热
     * @param address 目的地模糊搜索，可为空
     */
    public PageResult<PostDto> listFeed(int page, int size, String sort, String address) {
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 50);
        int offset = (p - 1) * s;

        long total;
        List<Post> posts;

        if (address != null && !address.isBlank()) {
            String keyword = address.trim();
            total = postMapper.countByAddress(keyword);
            posts = postMapper.selectPageByAddress(keyword, s, offset);
        } else if ("hot".equalsIgnoreCase(sort)) {
            total = postMapper.countVisible();
            posts = postMapper.selectPageHot(s, offset);
        } else {
            total = postMapper.countVisible();
            posts = postMapper.selectPageLatest(s, offset);
        }

        Map<Long, String> names = loadUserNames(posts);
        List<PostDto> list = new ArrayList<>();
        for (Post post : posts) {
            list.add(toDto(post, names, false));
        }
        boolean hasMore = (long) offset + list.size() < total;
        return new PageResult<>(list, total, p, s, hasMore);
    }

    /**
     * 我发布的帖子（分页）
     */
    public PageResult<PostDto> getMyPosts(int page, int size) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new IllegalStateException("请先登录");
        }
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 50);
        int offset = (p - 1) * s;

        long total = postMapper.countByUserId(userId);
        List<Post> posts = postMapper.selectPageByUserId(userId, s, offset);

        Map<Long, String> names = loadUserNames(posts);
        List<PostDto> list = new ArrayList<>();
        for (Post post : posts) {
            list.add(toDto(post, names, false));
        }
        boolean hasMore = (long) offset + list.size() < total;
        return new PageResult<>(list, total, p, s, hasMore);
    }

    public void deletePost(Long postId) {
        // 删除帖子时，把缓存也删掉
        stringRedisTemplate.delete(POST_CACHE + postId);
        IsDeleted isDeleted = new IsDeleted();
        isDeleted.setPostId(postId);
        isDeleted.setIsDeleted(true);
        deleteMapper.insert(isDeleted);
    }

    // ==================== 私有工具方法 ====================

    /** 帖子是否被软删除（原实现用 is_deleted 的自增主键当 post_id 查，永远查不到还会 NPE） */
    private boolean isDeleted(Long postId) {
        IsDeleted flag = deleteMapper.selectByPostId(postId);
        return flag != null && Boolean.TRUE.equals(flag.getIsDeleted());
    }

    /** 一次查出本页所有作者的用户名，避免逐条查询 */
    private Map<Long, String> loadUserNames(List<Post> posts) {
        Map<Long, String> map = new HashMap<>();
        if (posts == null || posts.isEmpty()) {
            return map;
        }
        List<Long> ids = posts.stream()
                .map(Post::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return map;
        }
        List<User> users = userMapper.selectBatchIds(ids);
        for (User user : users) {
            map.put(user.getUserId(), user.getUsername());
        }
        return map;
    }

    /** 补充点赞数 / 是否已点赞 / 评论数 / 作者名 */
    private void fillExtras(PostDto dto) {
        if (dto.getId() == null) {
            return;
        }
        dto.setLikeCount(likeService.getPostLikeCount(dto.getId()));
        dto.setLiked(likeService.isLiked(dto.getId()));
        dto.setCommentCount(commentMapper.countByPostId(dto.getId()));
        if (dto.getUserName() == null && dto.getUserId() != null) {
            User user = userMapper.selectById(dto.getUserId());
            dto.setUserName(user != null ? user.getUsername() : null);
        }
    }

    private PostDto toDto(Post post, Map<Long, String> names, boolean withComments) {        PostDto dto = new PostDto();
        dto.setId(post.getPostId());
        dto.setChatId(post.getChatId());
        dto.setUserId(post.getUserId());
        dto.setUserName(names.get(post.getUserId()));
        dto.setTravelDestination(post.getTravelDestination());
        dto.setPostContent(post.getPostContent());
        dto.setAiContent(post.getAiContent());
        dto.setPeopleMoney(post.getPeopleMoney());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setLikeCount(likeService.getPostLikeCount(post.getPostId()));
        dto.setLiked(likeService.isLiked(post.getPostId()));
        dto.setCommentCount(commentMapper.countByPostId(post.getPostId()));
        if (withComments) {
            dto.setComments(commentMapper.selectContentsByPostId(post.getPostId()));
        }
        return dto;
    }

    /** 从 Redis 缓存里取出来的数字类型不固定，统一安全转换 */
    private static Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static java.math.BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof java.math.BigDecimal) {
            return (java.math.BigDecimal) value;
        }
        try {
            return new java.math.BigDecimal(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
