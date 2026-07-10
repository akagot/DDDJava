package com.dddjava.core.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页查询结果封装类。
 *
 * <p>PageResult 是 DDDJava 框架中统一的分页响应模型，用于封装分页查询的返回结果。
 * 所有分页接口的返回值都应使用此类进行包装，确保前后端分页数据结构的一致性。</p>
 *
 * <p><b>分页字段说明：</b></p>
 * <ul>
 *   <li><b>total：</b>总记录数，即符合查询条件的全部数据条数。</li>
 *   <li><b>pages：</b>总页数，根据 total 和 size 自动计算得出。</li>
 *   <li><b>current：</b>当前页码，从 1 开始计数。</li>
 *   <li><b>size：</b>每页显示条数。</li>
 *   <li><b>records：</b>当前页的数据列表。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 在 Service 层构建分页结果
 * List<UserDTO> userList = userRepository.findByPage(query);
 * long total = userRepository.countByQuery(query);
 * return PageResult.of(total, userList, query.getPageNum(), query.getPageSize());
 *
 * // 在 Controller 层返回
 * @GetMapping("/list")
 * public R<PageResult<UserDTO>> list(UserQuery query) {
 *     return R.ok(userService.page(query));
 * }
 * }</pre>
 *
 * @param <T> 分页数据列表中元素的类型
 * @author DDDJava Team
 * @since 1.0.0
 * @see BaseQuery
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总记录数。
     * <p>符合查询条件的数据总条数，用于前端计算总页数和显示总数。</p>
     */
    private Long total;

    /**
     * 总页数。
     * <p>根据 {@code total / size} 向上取整计算得出。</p>
     */
    private Integer pages;

    /**
     * 当前页码。
     * <p>从 1 开始计数，表示当前返回的是第几页数据。</p>
     */
    private Integer current;

    /**
     * 每页显示条数。
     * <p>与查询请求中的 {@code pageSize} 保持一致。</p>
     */
    private Integer size;

    /**
     * 当前页的数据列表。
     * <p>当没有数据时，返回空列表而非 {@code null}。</p>
     */
    private List<T> records;

    /**
     * 静态工厂方法 - 创建分页结果。
     *
     * <p>根据传入的总记录数、数据列表、当前页码和每页大小构建分页结果对象。
     * 总页数会自动计算，数据列表为空时使用空列表。</p>
     *
     * @param total   总记录数
     * @param records 当前页数据列表
     * @param current 当前页码
     * @param size    每页显示条数
     * @param <T>     数据元素类型
     * @return 分页结果对象
     */
    public static <T> PageResult<T> of(long total, List<T> records, int current, int size) {
        // 计算总页数：总记录数除以每页大小，向上取整
        int pages = (int) Math.ceil((double) total / size);

        return PageResult.<T>builder()
                .total(total)
                .pages(pages)
                .current(current)
                .size(size)
                .records(records != null ? records : Collections.emptyList())
                .build();
    }

    /**
     * 静态工厂方法 - 创建空的分页结果。
     *
     * <p>当查询结果为空时，可使用此方法快速构建一个空的分页结果对象。</p>
     *
     * @param <T> 数据元素类型
     * @return 空的分页结果对象
     */
    public static <T> PageResult<T> empty() {
        return PageResult.<T>builder()
                .total(0L)
                .pages(0)
                .current(1)
                .size(10)
                .records(Collections.emptyList())
                .build();
    }
}