package com.dddjava.core.exception;

import lombok.Getter;

/**
 * 系统异常（System Exception）基类。
 *
 * <p>SysException 是 DDDJava 框架中所有<b>技术性、非业务预期异常</b>的根类，继承自
 * {@link RuntimeException}，与 {@link BusinessException} 平级。
 * 它用于表示由基础设施故障、第三方服务不可用、网络超时、序列化失败、空指针等
 * 非业务原因导致的异常。此类异常通常对用户不可见，需要以 <b>ERROR</b> 级别记录日志，
 * 并触发运维告警。</p>
 *
 * <p><b>业务异常 vs 系统异常的区分原则：</b></p>
 *
 * <p>在领域驱动设计中，清晰区分「业务异常」与「系统异常」是异常治理的核心。两者的
 * 处理策略、日志级别、告警方式与对用户的暴露程度均不同。判断标准如下：</p>
 *
 * <table border="1">
 * <caption>业务异常与系统异常对照表</caption>
 * <tr><th>维度</th><th>BusinessException（业务异常）</th><th>SysException（系统异常）</th></tr>
 * <tr><td>触发原因</td><td>业务规则不满足，如余额不足、库存不够、参数非法</td><td>技术故障，如 DB 连接失败、RPC 超时、NPE、序列化错误</td></tr>
 * <tr><td>可预期性</td><td>业务流程中的预期分支，属于正常业务流转</td><td>非预期，代表系统出现缺陷或环境异常</td></tr>
 * <tr><td>日志级别</td><td>WARN（需关注但不一定是故障）</td><td>ERROR（必须告警）</td></tr>
 * <tr><td>用户可见</td><td>是，消息应面向用户，可直接返回前端</td><td>否，对外应脱敏为“系统繁忙，请稍后重试”</td></tr>
 * <tr><td>处理方式</td><td>全局异常处理器转换为业务错误码返回</td><td>全局异常处理器兜底为 500，记录堆栈并告警</td></tr>
 * <tr><td>是否重试</td><td>一般不重试，引导用户修正输入</td><td>部分场景可重试（如网络抖动），但需配合重试策略</td></tr>
 * <tr><td>典型子类</td><td>NotFoundException、ValidationException、ForbiddenException</td><td>由具体基础设施层抛出，如数据库异常、RPC 异常</td></tr>
 * </table>
 *
 * <p><b>判定口诀：</b>「业务规则不满足」抛 BusinessException，「系统跑不动/出错了」抛 SysException。
 * 例如：用户下单时余额不足属于业务异常；下单时数据库连接超时属于系统异常。</p>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 1. 第三方服务调用失败
 * try {
 *     rpcResult = userServiceFeignClient.getUser(userId);
 * } catch (FeignException e) {
 *     throw new SysException(ErrorCode.INTERNAL_ERROR, "调用用户服务失败", e);
 * }
 *
 * // 2. 序列化失败
 * try {
 *     String json = objectMapper.writeValueAsString(obj);
 * } catch (JsonProcessingException e) {
 *     throw new SysException(ErrorCode.INTERNAL_ERROR, "对象序列化失败", e);
 * }
 *
 * // 3. 全局异常处理器中统一兜底
 * @ExceptionHandler(SysException.class)
 * public R<?> handleSysException(SysException e) {
 *     log.error("[系统异常] code={}, msg={}", e.getCode(), e.getMessage(), e);
 *     // 对外脱敏，不暴露内部堆栈
 *     return R.fail(ErrorCode.INTERNAL_ERROR, "系统繁忙，请稍后重试");
 * }
 * }</pre>
 *
 * <p><b>设计说明：</b></p>
 * <ul>
 *   <li>继承 {@link RuntimeException}，作为非受检异常，避免技术细节污染领域层签名。</li>
 *   <li>携带 {@code code} 字段用于标识系统异常类型，便于分类告警与统计。</li>
 *   <li>携带 {@code data} 字段用于附加诊断数据（如失败的请求体、节点信息），仅用于日志，不返回前端。</li>
 *   <li>提供带 {@code cause} 的构造方法，保留原始异常堆栈，便于根因定位。</li>
 * </ul>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BusinessException
 * @see ErrorCode
 */
@Getter
public class SysException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 系统异常错误码。
     *
     * <p>对应 {@link ErrorCode} 中定义的常量（通常为 {@link ErrorCode#INTERNAL_ERROR}
     * 或 {@link ErrorCode#SERVICE_UNAVAILABLE}），用于标识异常类型、分类告警与指标统计。</p>
     */
    private final int code;

    /**
     * 异常附加诊断数据。
     *
     * <p>可携带与异常相关的诊断信息，如失败的请求参数、目标服务地址、节点标识等。
     * 该字段<b>仅用于日志记录与排查</b>，不应返回给前端，避免泄露内部实现细节。</p>
     */
    private final Object data;

    /**
     * 构造系统异常。
     *
     * <p>适用于无需保留原始异常堆栈的场景。</p>
     *
     * @param code    系统异常错误码，参见 {@link ErrorCode}
     * @param message 错误描述信息，应包含足够的上下文以便排查
     */
    public SysException(int code, String message) {
        super(message);
        this.code = code;
        this.data = null;
    }

    /**
     * 构造系统异常（带附加诊断数据）。
     *
     * @param code    系统异常错误码，参见 {@link ErrorCode}
     * @param message 错误描述信息
     * @param data    异常附加诊断数据，仅用于日志，不返回前端
     */
    public SysException(int code, String message, Object data) {
        super(message);
        this.code = code;
        this.data = data;
    }

    /**
     * 构造系统异常（带原始异常原因）。
     *
     * <p>推荐在捕获底层异常（如 IOException、SQLException、FeignException）后包装为
     * SysException 时使用，通过 {@code cause} 保留完整的原始堆栈，便于根因定位。</p>
     *
     * @param code    系统异常错误码，参见 {@link ErrorCode}
     * @param message 错误描述信息，应说明在执行什么操作时发生了什么故障
     * @param cause   原始异常，不能为 {@code null}
     */
    public SysException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.data = null;
    }

    /**
     * 构造系统异常（带原始异常原因和附加诊断数据）。
     *
     * @param code    系统异常错误码，参见 {@link ErrorCode}
     * @param message 错误描述信息
     * @param cause   原始异常
     * @param data    异常附加诊断数据，仅用于日志
     */
    public SysException(int code, String message, Throwable cause, Object data) {
        super(message, cause);
        this.code = code;
        this.data = data;
    }
}
