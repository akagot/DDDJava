package com.dddjava.core.application.dto;

/**
 * 装配器（Assembler）接口 —— DTO 与 Entity 之间的双向转换器。
 *
 * <p>Assembler 是 DDD 应用层中用于 DTO（数据传输对象）与 Entity（领域实体）之间
 * 相互转换的接口。它封装了对象映射的逻辑，避免领域模型泄露到表现层，同时保持
 * 应用层与领域层之间的清晰边界。</p>
 *
 * <p><b>设计原则：</b></p>
 * <ul>
 *   <li><b>关注点分离：</b>将对象转换逻辑从业务逻辑中剥离，保持代码整洁。</li>
 *   <li><b>双向转换：</b>支持从 Entity 到 DTO（输出）和从 DTO 到 Entity（输入）两个方向的转换。</li>
 *   <li><b>领域模型保护：</b>DTO 不包含领域逻辑，仅作为数据容器，防止领域模型泄露到外部。</li>
 *   <li><b>可扩展性：</b>不同的接口层（Web、RPC、MQ 消费端）可使用不同的 Assembler 实现。</li>
 * </ul>
 *
 * <p><b>使用场景：</b></p>
 * <ul>
 *   <li><b>Controller 层：</b>将 Command/DTO 输入转换为领域实体，将领域实体转换为 VO/DTO 输出。</li>
 *   <li><b>RPC 接口：</b>在远程调用中转换内部领域对象与外部协议对象。</li>
 *   <li><b>消息消费：</b>将接收到的消息体转换为领域对象进行处理。</li>
 *   <li><b>批量处理：</b>在批量操作中高效转换大量对象。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Component
 * public class UserAssembler implements Assembler<UserDTO, User> {
 *
 *     @Override
 *     public UserDTO toDTO(User user) {
 *         if (user == null) return null;
 *         return UserDTO.builder()
 *                 .id(user.getId())
 *                 .username(user.getUsername())
 *                 .email(user.getEmail())
 *                 .avatar(user.getAvatar())
 *                 .createdAt(user.getCreateTime())
 *                 .build();
 *     }
 *
 *     @Override
 *     public User toEntity(UserDTO dto) {
 *         if (dto == null) return null;
 *         User user = new User();
 *         user.setId(dto.getId());
 *         user.setUsername(dto.getUsername());
 *         user.setEmail(dto.getEmail());
 *         user.setAvatar(dto.getAvatar());
 *         return user;
 *     }
 * }
 * }</pre>
 *
 * @param <D> DTO（数据传输对象）类型，通常实现 {@link com.dddjava.core.base.BaseDTO}
 * @param <E> Entity（领域实体）类型，通常继承 {@link com.dddjava.core.base.BaseEntity}
 * @author DDDJava Team
 * @since 1.0.0
 */
public interface Assembler<D, E> {

    /**
     * 将领域实体（Entity）转换为数据传输对象（DTO）。
     *
     * <p>通常用于从应用层向表现层返回数据时，将领域实体转换为 DTO。
     * 转换时应只提取客户端需要的数据，避免暴露内部领域结构。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>如果 entity 为 {@code null}，应返回 {@code null}。</li>
     *   <li>不应在此方法中执行数据库查询或远程调用，保持转换的纯粹性。</li>
     *   <li>对于复杂对象，可能需要嵌套调用其他 Assembler 的子转换方法。</li>
     *   <li>可以使用 MapStruct、ModelMapper 等工具库简化映射代码。</li>
     * </ul>
     *
     * @param entity 领域实体对象，可能为 {@code null}
     * @return 对应的 DTO 对象，如果 entity 为 {@code null} 则返回 {@code null}
     */
    D toDTO(E entity);

    /**
     * 将数据传输对象（DTO）转换为领域实体（Entity）。
     *
     * <p>通常用于从表现层接收输入数据时，将 DTO 或 Command 转换为领域实体。
     * 转换后的实体通常用于创建新对象或更新已有对象。</p>
     *
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>如果 dto 为 {@code null}，应返回 {@code null}。</li>
     *   <li>此方法通常只用于创建新实体或进行部分更新，不应包含完整的业务逻辑。</li>
     *   <li>对于更新场景，建议先查询已有实体，再将 DTO 中的字段覆盖到实体上，
     *       而不是通过此方法创建全新的实体。</li>
     *   <li>转换后的实体可能未包含所有必要字段（如 ID、审计字段），调用方需自行填充。</li>
     * </ul>
     *
     * @param dto 数据传输对象，可能为 {@code null}
     * @return 对应的领域实体对象，如果 dto 为 {@code null} 则返回 {@code null}
     */
    E toEntity(D dto);
}