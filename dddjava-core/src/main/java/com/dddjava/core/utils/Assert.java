package com.dddjava.core.utils;

import com.dddjava.core.exception.BusinessException;
import com.dddjava.core.exception.ErrorCode;
import com.dddjava.core.exception.NotFoundException;
import com.dddjava.core.exception.ValidationException;

import java.util.Collection;
import java.util.Objects;

/**
 * 业务断言工具类。
 *
 * <p>提供一系列静态断言方法，用于快速校验业务规则和参数合法性。
 * 当断言条件不满足时，自动抛出对应的业务异常，简化代码中的校验逻辑。</p>
 *
 * <p><b>设计理念：</b></p>
 * <ul>
 *   <li><b>快速失败：</b>在方法入口处进行参数校验，问题尽早暴露。</li>
 *   <li><b>语义化：</b>方法名清晰表达断言意图，代码即文档。</li>
 *   <li><b>统一异常：</b>断言失败时抛出 DDDJava 框架的标准异常，由全局异常处理器统一处理。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * public void createUser(CreateUserCommand command) {
 *     Assert.notNull(command, "创建用户命令不能为空");
 *     Assert.notEmpty(command.getUsername(), "用户名不能为空");
 *     Assert.isTrue(command.getAge() >= 0, "年龄不能为负数");
 *     Assert.notNull(user, () -> new NotFoundException("用户不存在"));
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see BusinessException
 * @see ValidationException
 * @see NotFoundException
 */
public final class Assert {

    private Assert() {
        // 工具类，禁止实例化
    }

    /**
     * 断言对象不为 null。
     *
     * @param object  要检查的对象
     * @param message 断言失败时的错误消息
     * @throws ValidationException 如果对象为 null
     */
    public static void notNull(Object object, String message) {
        if (object == null) {
            throw new ValidationException(message);
        }
    }

    /**
     * 断言对象不为 null，支持自定义异常类型。
     *
     * @param object          要检查的对象
     * @param exceptionSupplier 异常提供者，当断言失败时调用
     * @param <T>             异常类型
     * @throws T 如果对象为 null
     */
    public static <T extends BusinessException> void notNull(Object object, java.util.function.Supplier<T> exceptionSupplier) {
        if (object == null) {
            throw exceptionSupplier.get();
        }
    }

    /**
     * 断言字符串不为空。
     *
     * @param text    要检查的字符串
     * @param message 断言失败时的错误消息
     * @throws ValidationException 如果字符串为 null 或空字符串
     */
    public static void notEmpty(String text, String message) {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(message);
        }
    }

    /**
     * 断言集合不为空。
     *
     * @param collection 要检查的集合
     * @param message    断言失败时的错误消息
     * @throws ValidationException 如果集合为 null 或空集合
     */
    public static void notEmpty(Collection<?> collection, String message) {
        if (collection == null || collection.isEmpty()) {
            throw new ValidationException(message);
        }
    }

    /**
     * 断言布尔表达式为 true。
     *
     * @param expression 要检查的布尔表达式
     * @param message    断言失败时的错误消息
     * @throws ValidationException 如果表达式为 false
     */
    public static void isTrue(boolean expression, String message) {
        if (!expression) {
            throw new ValidationException(message);
        }
    }

    /**
     * 断言布尔表达式为 true，支持自定义异常类型。
     *
     * @param expression       要检查的布尔表达式
     * @param exceptionSupplier 异常提供者，当断言失败时调用
     * @param <T>             异常类型
     * @throws T 如果表达式为 false
     */
    public static <T extends BusinessException> void isTrue(boolean expression, java.util.function.Supplier<T> exceptionSupplier) {
        if (!expression) {
            throw exceptionSupplier.get();
        }
    }

    /**
     * 断言对象不为 null，适用于查找场景。
     *
     * <p>当从数据库查询但找不到记录时，抛出 NotFoundException。</p>
     *
     * @param object  要检查的对象
     * @param message 断言失败时的错误消息
     * @throws NotFoundException 如果对象为 null
     */
    public static void notNullForFind(Object object, String message) {
        if (object == null) {
            throw new NotFoundException(message);
        }
    }

    /**
     * 断言两个对象相等。
     *
     * @param expected 期望值
     * @param actual   实际值
     * @param message  断言失败时的错误消息
     * @throws ValidationException 如果两个对象不相等
     */
    public static void equals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new ValidationException(message);
        }
    }

    /**
     * 断言数值大于指定值。
     *
     * @param value   要检查的数值
     * @param target  目标值
     * @param message 断言失败时的错误消息
     * @throws ValidationException 如果 value <= target
     */
    public static void greaterThan(Number value, Number target, String message) {
        if (value == null || target == null || value.doubleValue() <= target.doubleValue()) {
            throw new ValidationException(message);
        }
    }

    /**
     * 断言数值大于等于指定值。
     *
     * @param value   要检查的数值
     * @param target  目标值
     * @param message 断言失败时的错误消息
     * @throws ValidationException 如果 value < target
     */
    public static void greaterThanOrEqual(Number value, Number target, String message) {
        if (value == null || target == null || value.doubleValue() < target.doubleValue()) {
            throw new ValidationException(message);
        }
    }

    /**
     * 断言业务错误码不是 SUCCESS（即存在异常）。
     * <p>用于快速判断业务操作结果是否成功，如果成功则抛出异常。</p>
     *
     * @param code    业务错误码
     * @param message 异常消息
     * @throws BusinessException 如果 code == ErrorCode.SUCCESS
     */
    public static void notSuccess(int code, String message) {
        if (code == ErrorCode.SUCCESS) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
        }
    }
}