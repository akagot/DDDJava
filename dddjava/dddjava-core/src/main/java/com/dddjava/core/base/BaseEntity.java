package com.dddjava.core.base;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DDD 基础实体抽象类。
 *
 * <p>所有领域实体（Entity）都应继承此类，它提供了实体的通用基础字段，
 * 包括：主键ID、创建时间、更新时间、创建人、更新人、逻辑删除标记、乐观锁版本号。</p>
 *
 * <p><b>设计理念：</b></p>
 * <ul>
 *   <li><b>主键ID：</b>使用 Long 类型，推荐配合 {@code SnowflakeIdGenerator} 雪花算法生成分布式唯一ID。</li>
 *   <li><b>逻辑删除：</b>通过 {@code deleted} 字段实现软删除，数据不物理删除，符合审计与恢复需求。</li>
 *   <li><b>乐观锁：</b>通过 {@code version} 字段实现并发控制，每次更新版本号自增，防止并发覆盖。</li>
 *   <li><b>审计字段：</b>{@code createTime / updateTime / createBy / updateBy} 用于追踪数据的创建和修改信息。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Data
 * @EqualsAndHashCode(callSuper = true)
 * public class User extends BaseEntity {
 *     private String username;
 *     private String email;
 * }
 * }</pre>
 *
 * <p>注意：该类不包含 JPA 注解，仅作为 POJO 基础类。如需 JPA 支持，
 * 可在子类或具体的持久化实现中添加相应的 JPA 注解。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
@Data
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 实体主键ID。
     * <p>使用分布式雪花算法生成，确保全局唯一性。</p>
     */
    private Long id;

    /**
     * 创建时间。
     * <p>实体首次持久化时自动填充，记录数据创建的时间点。</p>
     */
    private LocalDateTime createTime;

    /**
     * 最后更新时间。
     * <p>每次实体发生变更时自动更新，记录数据最后一次修改的时间点。</p>
     */
    private LocalDateTime updateTime;

    /**
     * 创建人。
     * <p>记录创建该实体的操作者标识（如用户ID或用户名）。</p>
     */
    private String createBy;

    /**
     * 最后更新人。
     * <p>记录最后一次修改该实体的操作者标识。</p>
     */
    private String updateBy;

    /**
     * 逻辑删除标记。
     * <p>{@code true} 表示已删除，{@code false} 或 {@code null} 表示未删除。
     * 配合逻辑删除拦截器使用，查询时自动过滤已删除数据。</p>
     */
    private Boolean deleted;

    /**
     * 乐观锁版本号。
     * <p>每次更新操作时版本号自增，用于防止并发更新冲突。
     * 更新时需比对版本号，若版本号不匹配则抛出并发冲突异常。</p>
     */
    private Integer version;
}