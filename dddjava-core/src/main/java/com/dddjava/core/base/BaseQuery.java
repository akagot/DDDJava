package com.dddjava.core.base;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * CQRS 查询（Query）基础类。
 *
 * <p>在 CQRS 架构中，Query 表示一个查询请求，用于读取数据而不修改系统状态。
 * 本类封装了通用的分页查询参数，所有需要分页的查询对象可继承此类。</p>
 *
 * <p><b>分页参数说明：</b></p>
 * <ul>
 *   <li><b>pageNum：</b>当前页码，从 1 开始计数。默认值为 1。</li>
 *   <li><b>pageSize：</b>每页显示条数。默认值为 10，建议不超过 100 以防止性能问题。</li>
 *   <li><b>orderBy：</b>排序字段名，对应数据库列名或实体属性名。</li>
 *   <li><b>orderDirection：</b>排序方向，{@code "ASC"} 表示升序，{@code "DESC"} 表示降序。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * @Data
 * @EqualsAndHashCode(callSuper = true)
 * public class UserQuery extends BaseQuery {
 *     private String username;
 *     private String email;
 *     private Integer status;
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseCommand
 * @see PageResult
 */
@Data
@Accessors(chain = true)
public abstract class BaseQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码，从 1 开始。
     * <p>默认值为 1，表示第一页。</p>
     */
    private Integer pageNum = 1;

    /**
     * 每页显示条数。
     * <p>默认值为 10，最大建议不超过 100，避免一次性查询过多数据导致性能问题。</p>
     */
    private Integer pageSize = 10;

    /**
     * 排序字段名。
     * <p>对应数据库中的列名或实体中的属性名，如 {@code "create_time"}、{@code "username"}。</p>
     */
    private String orderBy;

    /**
     * 排序方向。
     * <p>可选值：{@code "ASC"}（升序）或 {@code "DESC"}（降序）。</p>
     */
    private String orderDirection;
}