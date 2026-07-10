package com.dddjava.example.user.infrastructure.persistence;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dddjava.example.user.domain.model.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口（MyBatis-Plus）。
 *
 * <p>UserMapper 是 MyBatis-Plus 的 Mapper 接口，继承自 {@link BaseMapper}，
 * 自动获得 CRUD 操作方法，无需手动编写 SQL。</p>
 *
 * <p><b>MyBatis-Plus 提供的核心能力：</b></p>
 * <ul>
 *   <li><b>CRUD 操作：</b>insert、updateById、deleteById、selectById 等。</li>
 *   <li><b>条件构造器：</b>LambdaQueryWrapper / LambdaUpdateWrapper，类型安全查询。</li>
 *   <li><b>分页插件：</b>自动分页查询，配合 PaginationInnerInterceptor 使用。</li>
 *   <li><b>逻辑删除：</b>通过 {@code @TableLogic} 注解实现软删除。</li>
 *   <li><b>乐观锁：</b>通过 {@code @Version} 注解实现并发控制。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 条件查询
 * LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
 * wrapper.eq(User::getUsername, "zhangsan");
 * User user = userMapper.selectOne(wrapper);
 *
 * // 分页查询
 * Page<User> page = new Page<>(1, 10);
 * userMapper.selectPage(page, wrapper);
 * }</pre>
 *
 * <p><b>注意：</b>MMyBatis-Plus 的 Mapper 接口不需要实现类，
 * 框架会自动生成代理对象。复杂查询可通过 XML 或注解方式编写自定义 SQL。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseMapper
 * @see User
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // MyBatis-Plus BaseMapper 已提供标准 CRUD 方法，无需额外定义
    // 如需自定义查询，可在此添加方法签名，并在 XML 中编写 SQL
}