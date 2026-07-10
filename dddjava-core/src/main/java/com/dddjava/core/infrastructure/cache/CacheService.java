package com.dddjava.core.infrastructure.cache;

import java.util.concurrent.TimeUnit;

/**
 * 缓存服务（CacheService）接口。
 *
 * <p>CacheService 是 DDDJava 框架中缓存抽象的顶层接口，为应用层提供统一的缓存操作 API。
 * 默认实现基于 Redis（通过 Spring Data Redis），同时支持本地缓存（如 Caffeine）
 * 的多级缓存架构。通过接口抽象，上层业务代码无需感知底层缓存实现。</p>
 *
 * <p><b>核心职责：</b></p>
 * <ul>
 *   <li><b>缓存存储：</b>将数据以键值对形式存储到缓存中，支持 TTL（过期时间）设置。</li>
 *   <li><b>缓存读取：</b>根据 Key 从缓存中读取数据，减少数据库查询压力。</li>
 *   <li><b>缓存删除：</b>删除指定 Key 的缓存数据，确保数据一致性。</li>
 *   <li><b>缓存检查：</b>检查指定 Key 是否存在于缓存中。</li>
 * </ul>
 *
 * <p><b>多级缓存架构：</b></p>
 * <p>推荐的实现采用 Caffeine（本地缓存）+ Redis（分布式缓存）两级缓存架构：</p>
 * <ul>
 *   <li><b>L1 缓存（Caffeine）：</b>进程内本地缓存，访问速度极快（纳秒级），但容量有限，
 *       且不同节点间的缓存数据不一致。适合热点数据、配置数据。</li>
 *   <li><b>L2 缓存（Redis）：</b>分布式缓存，访问速度较快（毫秒级），所有节点共享，
 *       数据一致性好。适合需要跨节点共享的数据。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Service
 * public class UserService {
 *
 *     private final CacheService cacheService;
 *     private final UserRepository userRepository;
 *
 *     public UserService(CacheService cacheService, UserRepository userRepository) {
 *         this.cacheService = cacheService;
 *         this.userRepository = userRepository;
 *     }
 *
 *     public UserDTO getUser(Long userId) {
 *         String cacheKey = "user:" + userId;
 *
 *         // 1. 先从缓存中获取
 *         UserDTO cached = (UserDTO) cacheService.get(cacheKey);
 *         if (cached != null) {
 *             return cached;
 *         }
 *
 *         // 2. 缓存未命中，查询数据库
 *         User user = userRepository.findById(userId)
 *                 .orElseThrow(() -> new NotFoundException("用户不存在"));
 *         UserDTO userDTO = UserDTO.from(user);
 *
 *         // 3. 写入缓存，设置 30 分钟过期
 *         cacheService.set(cacheKey, userDTO, 30, TimeUnit.MINUTES);
 *
 *         return userDTO;
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
public interface CacheService {

    /**
     * 从缓存中获取指定 Key 的值。
     *
     * <p>如果 Key 不存在或已过期，返回 {@code null}。调用方需自行处理缓存未命中的情况，
     * 通常需要回源数据库查询并重新写入缓存。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>返回值类型需要调用方自行转换，因为缓存存储的是 Object 类型。</li>
     *   <li>在多级缓存架构中，优先从 L1（本地缓存）获取，未命中时再查 L2（Redis）。</li>
     *   <li>缓存穿透保护：如果查询结果为空，可缓存空值（设置较短过期时间）防止缓存穿透。</li>
     * </ul>
     *
     * @param key 缓存键，不能为 {@code null} 或空字符串。建议使用命名空间格式，如 {@code "user:12345"}
     * @return 缓存的值，如果 Key 不存在或已过期则返回 {@code null}
     */
    Object get(String key);

    /**
     * 将数据写入缓存。
     *
     * <p>将指定的值以 Key-Value 形式存入缓存，并设置过期时间。过期时间到达后，
     * 缓存数据将自动删除，以释放内存空间。</p>
     *
     * <p><b>过期时间建议：</b></p>
     * <ul>
     *   <li><b>配置数据：</b>30 分钟 ~ 1 小时（如系统参数、字典数据）。</li>
     *   <li><b>用户会话：</b>30 分钟 ~ 2 小时（如登录 Token）。</li>
     *   <li><b>热点数据：</b>5 分钟 ~ 15 分钟（如首页推荐商品）。</li>
     *   <li><b>验证码：</b>5 分钟（如短信验证码、图形验证码）。</li>
     *   <li><b>临时数据：</b>1 分钟 ~ 5 分钟（如接口防重放 nonce）。</li>
     * </ul>
     *
     * @param key     缓存键，不能为 {@code null} 或空字符串
     * @param value   缓存值，不能为 {@code null}。通常应为可序列化的对象
     * @param timeout 过期时间数值
     * @param unit    过期时间单位
     */
    void set(String key, Object value, long timeout, TimeUnit unit);

    /**
     * 删除指定 Key 的缓存数据。
     *
     * <p>当数据库中的数据发生变更时，应及时删除对应的缓存数据，
     * 以确保缓存与数据库的一致性。常见的缓存更新策略有：</p>
     * <ul>
     *   <li><b>Cache Aside（旁路缓存）：</b>先更新数据库，再删除缓存。</li>
     *   <li><b>Read/Write Through：</b>缓存服务代理数据库读写，自动同步。</li>
     *   <li><b>Write Behind：</b>先写入缓存，异步批量写入数据库。</li>
     * </ul>
     *
     * <p>DDDJava 框架推荐使用 Cache Aside 模式，即先更新数据库，再调用此方法删除缓存。</p>
     *
     * @param key 缓存键，不能为 {@code null} 或空字符串
     */
    void delete(String key);

    /**
     * 检查指定 Key 是否存在于缓存中。
     *
     * <p>用于判断缓存中是否存在指定的 Key。注意：即使 Key 存在，
     * 其值也可能即将过期，调用方应做好缓存未命中的兼容处理。</p>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>判断用户是否在短时间内重复操作（防重）。</li>
     *   <li>检查分布式锁是否已被占用。</li>
     *   <li>验证 Token 是否已存在于黑名单中。</li>
     * </ul>
     *
     * @param key 缓存键，不能为 {@code null} 或空字符串
     * @return {@code true} 如果 Key 存在且未过期，{@code false} 否则
     */
    boolean exists(String key);
}