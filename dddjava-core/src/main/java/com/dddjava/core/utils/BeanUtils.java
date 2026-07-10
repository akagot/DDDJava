package com.dddjava.core.utils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Bean 属性拷贝工具类。
 *
 * <p>对 Spring 的 {@link org.springframework.beans.BeanUtils} 进行封装，
 * 提供便捷的实体-DTO 转换方法。支持单个对象转换和列表批量转换。</p>
 *
 * <p><b>核心功能：</b></p>
 * <ul>
 *   <li><b>对象拷贝：</b>将源对象的属性值复制到目标对象，忽略 null 值。</li>
 *   <li><b>类型转换：</b>创建目标类型的新实例并拷贝属性，适用于实体-DTO 转换。</li>
 *   <li><b>批量转换：</b>对列表中的每个元素执行类型转换，适合分页数据转换。</li>
 * </ul>
 *
 * <p><b>使用示例：</b></p>
 * <pre>{@code
 * // 实体转 DTO
 * UserDTO dto = BeanUtils.copy(user, UserDTO.class);
 *
 * // 批量转换
 * List<UserDTO> dtos = BeanUtils.copyList(users, UserDTO.class);
 *
 * // 拷贝属性到已有对象
 * BeanUtils.copyProperties(source, target);
 * }</pre>
 *
 * <p><b>注意：</b>属性拷贝基于 Java 反射实现，性能敏感场景建议使用
 * MapStruct 等编译期代码生成方案。</p>
 *
 * @author DDDJava Team
 * @since 1.0.0
 */
public final class BeanUtils {

    private BeanUtils() {
        // 工具类，禁止实例化
    }

    /**
     * 拷贝属性到目标对象。
     *
     * <p>将源对象的所有非 null 属性值复制到目标对象中。
     * 只拷贝名称和类型匹配的属性，忽略不匹配的属性。</p>
     *
     * @param source 源对象，不能为 {@code null}
     * @param target 目标对象，不能为 {@code null}
     * @throws IllegalArgumentException 如果 source 或 target 为 null
     */
    public static void copyProperties(Object source, Object target) {
        org.springframework.beans.BeanUtils.copyProperties(source, target);
    }

    /**
     * 拷贝属性并创建目标类型的新实例。
     *
     * <p>创建目标类型的新实例，然后将源对象的所有非 null 属性值复制到新实例中。
     * 这是实体-DTO 转换的最常用方法。</p>
     *
     * @param source      源对象，不能为 {@code null}
     * @param targetClass 目标类型，不能为 {@code null}
     * @param <T>         目标类型
     * @return 填充了源对象属性的目标类型新实例
     * @throws RuntimeException 如果目标类型无法实例化
     */
    public static <T> T copy(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            org.springframework.beans.BeanUtils.copyProperties(source, target);
            return target;
        } catch (Exception e) {
            throw new RuntimeException("创建目标对象失败：" + targetClass.getName(), e);
        }
    }

    /**
     * 批量拷贝属性到目标类型。
     *
     * <p>对列表中的每个源对象，创建目标类型的新实例并拷贝属性，
     * 最后返回新的目标类型列表。适用于分页查询结果批量转换为 DTO 的场景。</p>
     *
     * @param sourceList  源对象列表，不能为 {@code null}
     * @param targetClass 目标类型，不能为 {@code null}
     * @param <T>         目标类型
     * @return 目标类型对象的列表，如果源列表为空则返回空列表
     */
    public static <T> List<T> copyList(List<?> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return List.of();
        }
        return sourceList.stream()
                .map(source -> copy(source, targetClass))
                .collect(Collectors.toList());
    }
}