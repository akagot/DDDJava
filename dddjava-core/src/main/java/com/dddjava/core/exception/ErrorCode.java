package com.dddjava.core.exception;

/**
 * 业务错误码常量接口。
 *
 * <p>定义 DDDJava 框架中所有标准业务错误码，涵盖了从成功到各类异常场景的状态码。
 * 所有错误码遵循 HTTP 状态码的语义约定，便于与前端及网关层对接。</p>
 *
 * <p><b>错误码分类：</b></p>
 * <ul>
 *   <li><b>0：</b>操作成功，无异常。</li>
 *   <li><b>4xx：</b>客户端错误，由请求参数、权限等客户端侧问题导致。</li>
 *   <li><b>5xx：</b>服务端错误，由服务器内部异常或服务不可用导致。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 抛出业务异常时使用错误码
 * throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
 *
 * // 返回统一响应时使用错误码
 * return R.fail(ErrorCode.BAD_REQUEST, "参数校验失败");
 *
 * // 判断响应是否成功
 * if (ErrorCode.SUCCESS == result.getCode()) {
 *     // 处理成功逻辑
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BusinessException
 */
public interface ErrorCode {

    /**
     * 操作成功。
     * <p>请求已成功处理，无任何异常发生。</p>
     */
    int SUCCESS = 0;

    /**
     * 请求参数错误（400）。
     * <p>客户端发送的请求参数不合法，如参数缺失、格式错误、校验失败等。</p>
     */
    int BAD_REQUEST = 400;

    /**
     * 未授权（401）。
     * <p>用户未登录或登录凭证已过期，需要重新登录获取有效的认证令牌。</p>
     */
    int UNAUTHORIZED = 401;

    /**
     * 禁止访问（403）。
     * <p>用户已登录但权限不足，无权执行当前操作或访问当前资源。</p>
     */
    int FORBIDDEN = 403;

    /**
     * 资源不存在（404）。
     * <p>请求的目标资源不存在，如查询的数据库记录已被删除或从未创建。</p>
     */
    int NOT_FOUND = 404;

    /**
     * 资源冲突（409）。
     * <p>请求与当前资源状态冲突，如重复创建已存在的记录、并发更新冲突等。</p>
     */
    int CONFLICT = 409;

    /**
     * 服务器内部错误（500）。
     * <p>服务器内部发生未预期的异常，如空指针、数据库连接失败等。</p>
     */
    int INTERNAL_ERROR = 500;

    /**
     * 服务不可用（503）。
     * <p>服务器暂时无法处理请求，如服务过载、停机维护、依赖服务不可用等。</p>
     */
    int SERVICE_UNAVAILABLE = 503;
}