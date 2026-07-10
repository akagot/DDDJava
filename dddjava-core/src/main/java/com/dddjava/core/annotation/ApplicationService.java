package com.dddjava.core.annotation;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 应用服务（ApplicationService）注解。
 *
 * <p>用于标记应用层的服务类。应用服务是领域驱动设计中应用层的核心组件，
 * 负责协调领域对象（实体、值对象、领域服务）来完成特定的用例（Use Case）。</p>
 *
 * <p><b>职责范围：</b></p>
 * <ul>
 *   <li><b>用例编排：</b>协调领域对象完成一个完整的业务用例，如"用户注册"、"下单"。</li>
 *   <li><b>事务管理：</b>控制数据库事务边界，确保业务操作的原子性。</li>
 *   <li><b>权限校验：</b>在调用领域逻辑之前进行权限验证。</li>
 *   <li><b>事件发布：</b>在聚合根持久化后发布领域事件。</li>
 *   <li><b>DTO转换：</b>将领域对象转换为 DTO 返回给表现层。</li>
 * </ul>
 *
 * <p><b>与 DomainService 的区别：</b></p>
 * <ul>
 *   <li><b>ApplicationService：</b>属于应用层，负责协调领域对象完成用例，处理事务和权限。</li>
 *   <li><b>DomainService：</b>属于领域层，包含核心业务逻辑，不依赖基础设施。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @ApplicationService
 * public class UserApplicationService {
 *     private final UserRepository userRepository;
 *     private final DomainEventPublisher eventPublisher;
 *
 *     @Transactional
 *     public UserDTO register(RegisterCommand command) {
 *         // 1. 校验
 *         if (userRepository.existsByEmail(command.getEmail())) {
 *             throw new DuplicateException("邮箱已注册");
 *         }
 *         // 2. 创建领域对象
 *         User user = User.create(command.getUsername(), command.getEmail());
 *         // 3. 持久化
 *         userRepository.save(user);
 *         // 4. 发布事件
 *         eventPublisher.publishAll(user.getEvents());
 *         user.clearEvents();
 *         // 5. 返回DTO
 *         return UserDTO.from(user);
 *     }
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see DomainService
 * @see Component
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface ApplicationService {

    /**
     * Spring Bean 的名称。
     *
     * <p>如果不指定，则默认使用类名首字母小写作为 Bean 名称。</p>
     *
     * @return Bean 名称
     */
    @AliasFor(annotation = Component.class, attribute = "value")
    String value() default "";
}