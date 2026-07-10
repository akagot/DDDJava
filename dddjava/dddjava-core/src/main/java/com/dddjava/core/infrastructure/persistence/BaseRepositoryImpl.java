package com.dddjava.core.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dddjava.core.base.BaseEntity;
import com.dddjava.core.domain.repository.BaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * MyBatis-Plus 基础仓储实现抽象类。
 *
 * <p>基于 MyBatis-Plus 的 {@link BaseMapper} 提供通用的 CRUD 操作实现。
 * 所有需要数据库操作的仓储实现类都应继承此类，无需重复编写基础的增删改查代码。</p>
 *
 * <p><b>自动填充机制：</b></p>
 * <ul>
 *   <li>保存时自动填充 {@code createTime} 和 {@code updateTime} 字段。</li>
 *   <li>更新时自动填充 {@code updateTime} 字段。</li>
 *   <li>配合 {@link MyMetaObjectHandler} 实现完整的审计字段自动填充。</li>
 * </ul>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>模板方法模式：</b>通过泛型 + BaseMapper 实现通用的 CRUD，子类只需声明 Mapper 类型。</li>
 *   <li><b>领域友好：</b>方法命名遵循 DDD 领域术语（save/findById），内部适配 MyBatis-Plus API。</li>
 *   <li><b>事务支持：</b>批量操作方法使用 {@link Transactional} 注解确保原子性。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Repository
 * public class UserRepositoryImpl extends BaseRepositoryImpl<UserMapper, User, Long>
 *         implements UserRepository {
 *
 *     public UserRepositoryImpl(UserMapper mapper) {
 *         super(mapper);
 *     }
 *
 *     // 自定义查询方法
 *     public List<User> findByUsername(String username) {
 *         return mapper.selectList(
 *             Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
 *     }
 * }
 * }</pre>
 *
 * @param <M>  MyBatis-Plus Mapper 类型，必须继承 {@link BaseMapper}
 * @param <T>  实体类型，必须继承 {@link BaseEntity}
 * @param <ID> 主键类型
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseRepository
 * @see BaseMapper
 * @see BaseEntity
 */
public abstract class BaseRepositoryImpl<M extends BaseMapper<T>, T extends BaseEntity, ID>
        implements BaseRepository<T, ID> {

    /**
     * MyBatis-Plus Mapper 实例。
     *
     * <p>通过 {@link Autowired} 注入，子类通过构造函数传入具体的 Mapper 类型。</p>
     */
    @Autowired
    protected M mapper;

    /**
     * 构造基础仓储实现。
     *
     * <p>子类必须调用此构造方法，将具体的 Mapper 实例传入。</p>
     *
     * @param mapper MyBatis-Plus Mapper 实例，不能为 {@code null}
     */
    protected BaseRepositoryImpl(M mapper) {
        this.mapper = mapper;
    }

    /**
     * 保存聚合根。
     *
     * <p>根据实体 ID 是否为空，自动判断执行插入还是更新操作。
     * 保存时自动填充 {@code createTime} 和 {@code updateTime} 字段。</p>
     *
     * @param entity 要保存的聚合根，不能为 {@code null}
     * @return 保存后的聚合根（包含生成的 ID）
     */
    @Override
    public T save(T entity) {
        if (entity.getId() == null) {
            // 新增：设置创建时间和更新时间
            entity.setCreateTime(LocalDateTime.now());
            entity.setUpdateTime(LocalDateTime.now());
            mapper.insert(entity);
        } else {
            // 更新：只更新更新时间
            entity.setUpdateTime(LocalDateTime.now());
            mapper.updateById(entity);
        }
        return entity;
    }

    /**
     * 根据标识查找聚合根。
     *
     * <p>通过主键 ID 查询实体，如果找不到则返回空 Optional。</p>
     *
     * @param id 聚合根唯一标识，不能为 {@code null}
     * @return 包含聚合根的 Optional，如果不存在则返回 {@link Optional#empty()}
     */
    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(mapper.selectById((java.io.Serializable) id));
    }

    /**
     * 查找所有聚合根。
     *
     * <p>返回所有未逻辑删除的实体。注意：数据量较大时应使用分页查询。</p>
     *
     * @return 聚合根列表，如果没有数据则返回空列表
     */
    @Override
    public List<T> findAll() {
        return mapper.selectList(null);
    }

    /**
     * 根据标识删除聚合根。
     *
     * <p>如果实体启用了逻辑删除（{@code deleted} 字段），
     * 则执行软删除；否则执行物理删除。</p>
     *
     * @param id 聚合根唯一标识，不能为 {@code null}
     */
    @Override
    public void deleteById(ID id) {
        mapper.deleteById((java.io.Serializable) id);
    }

    /**
     * 判断指定标识的聚合根是否存在。
     *
     * <p>通过主键查询判断实体是否存在，无需加载完整数据。</p>
     *
     * @param id 聚合根唯一标识，不能为 {@code null}
     * @return {@code true} 如果聚合根存在，否则 {@code false}
     */
    @Override
    public boolean existsById(ID id) {
        return mapper.selectCount(
                Wrappers.<T>lambdaQuery().eq(BaseEntity::getId, id)) > 0;
    }

    /**
     * 批量保存聚合根。
     *
     * <p>将多个实体一次性插入数据库。注意：此方法不会自动填充
     * {@code createTime} 和 {@code updateTime}，需配合 {@link MyMetaObjectHandler} 使用。</p>
     *
     * @param entities 要保存的聚合根列表，不能为 {@code null}
     * @return 保存成功的记录数
     */
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    public int saveBatch(List<T> entities) {
        if (entities == null || entities.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (T entity : entities) {
            save(entity);
            count++;
        }
        return count;
    }

    /**
     * 批量更新聚合根。
     *
     * <p>将多个实体一次性更新到数据库。
     * 注意：此方法不会自动填充 {@code updateTime}，需配合 {@link MyMetaObjectHandler} 使用。</p>
     *
     * @param entities 要更新的聚合根列表，不能为 {@code null}
     * @return 更新成功的记录数
     */
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    public int updateBatch(List<T> entities) {
        if (entities == null || entities.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (T entity : entities) {
            if (entity.getId() != null) {
                entity.setUpdateTime(LocalDateTime.now());
                mapper.updateById(entity);
                count++;
            }
        }
        return count;
    }
}