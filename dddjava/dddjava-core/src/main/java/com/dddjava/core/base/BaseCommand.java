package com.dddjava.core.base;

import java.io.Serializable;

/**
 * CQRS 命令（Command）标记接口。
 *
 * <p>在 CQRS（命令查询职责分离）架构中，Command 表示一个意图或操作请求，
 * 用于修改系统状态。每个 Command 通常对应一个具体的业务操作。</p>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>单一职责：</b>一个 Command 只表示一个操作意图，如"创建用户"、"更新订单状态"。</li>
 *   <li><b>命令式命名：</b>命名应使用动词开头，如 {@code CreateUserCommand}、{@code UpdateOrderCommand}。</li>
 *   <li><b>不可变性：</b>推荐将 Command 设计为不可变对象，确保命令执行的一致性。</li>
 *   <li><b>数据校验：</b>Command 对象应包含基本的字段校验（如非空、长度限制等）。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Data
 * @Builder
 * @NoArgsConstructor
 * @AllArgsConstructor
 * public class CreateUserCommand implements BaseCommand {
 *     @NotBlank(message = "用户名不能为空")
 *     private String username;
 *     @Email(message = "邮箱格式不正确")
 *     private String email;
 *     @Size(min = 6, max = 20, message = "密码长度6-20位")
 *     private String password;
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseQuery
 */
public interface BaseCommand extends Serializable {
}