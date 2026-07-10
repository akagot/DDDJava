package com.dddjava.example.user.application.dto;

import com.dddjava.core.base.BaseQuery;
import com.dddjava.example.user.domain.model.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 用户查询参数（UserQuery）。
 *
 * <p>在 CQRS 架构中，UserQuery 是一个查询对象，用于封装用户列表查询的筛选条件。
 * 继承自 {@link BaseQuery}，自动获得分页参数（pageNum、pageSize、orderBy、orderDirection）。</p>
 *
 * <p><b>查询条件：</b></p>
 * <ul>
 *   <li><b>keyword：</b>模糊搜索关键词，匹配用户名、昵称、邮箱。</li>
 *   <li><b>status：</b>按用户状态筛选，为空则查询所有状态。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * UserQuery query = new UserQuery();
 * query.setKeyword("张");
 * query.setStatus(UserStatus.ACTIVE);
 * query.setPageNum(1);
 * query.setPageSize(20);
 * PageResult<UserDTO> result = userApplicationService.pageUsers(query);
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseQuery
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(description = "用户查询参数")
public class UserQuery extends BaseQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 模糊搜索关键词。
     * <p>匹配范围：用户名、昵称、邮箱。支持中文、英文、数字搜索。</p>
     */
    @Schema(description = "搜索关键词（匹配用户名/昵称/邮箱）", example = "张三")
    private String keyword;

    /**
     * 用户状态筛选。
     * <p>可选值：{@code ACTIVE}、{@code DISABLED}、{@code DELETED}。
     * 为空时查询所有状态。</p>
     */
    @Schema(description = "用户状态", example = "ACTIVE")
    private UserStatus status;
}