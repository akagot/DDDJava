package com.dddjava.core.base;

import java.io.Serializable;

/**
 * DDD 数据传输对象（DTO）标记接口。
 *
 * <p>DTO（Data Transfer Object）用于在不同层之间传输数据，尤其是在应用层与
 * 表现层之间传递数据。DTO 不包含业务逻辑，仅作为数据容器。</p>
 *
 * <p><b>设计目的：</b></p>
 * <ul>
 *   <li><b>层间解耦：</b>隔离领域模型与外部接口，防止领域模型泄露到表现层。</li>
 *   <li><b>数据裁剪：</b>只传输客户端需要的数据，减少网络传输量，提升性能。</li>
 *   <li><b>数据聚合：</b>可将多个领域对象的数据聚合到一个 DTO 中，方便前端展示。</li>
 *   <li><b>安全性：</b>避免直接将领域实体暴露给外部，防止敏感字段泄露。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Data
 * @Builder
 * @NoArgsConstructor
 * @AllArgsConstructor
 * public class UserDTO implements BaseDTO {
 *     private Long id;
 *     private String username;
 *     private String email;
 *     private String avatar;
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
public interface BaseDTO extends Serializable {
}