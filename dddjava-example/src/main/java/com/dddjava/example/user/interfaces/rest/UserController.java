package com.dddjava.example.user.interfaces.rest;

import com.dddjava.core.base.PageResult;
import com.dddjava.core.base.R;
import com.dddjava.example.user.application.dto.*;
import com.dddjava.example.user.application.service.UserApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理 REST 控制器（UserController）。
 *
 * <p>用户控制器是 DDD 四层架构中的接口层（Interfaces Layer），
 * 负责接收 HTTP 请求、参数校验、调用应用服务、返回统一响应格式。</p>
 *
 * <p><b>接口列表：</b></p>
 * <ul>
 *   <li>POST /api/v1/users — 创建用户</li>
 *   <li>GET /api/v1/users/{id} — 根据 ID 查询用户</li>
 *   <li>PUT /api/v1/users/{id} — 更新用户信息</li>
 *   <li>DELETE /api/v1/users/{id} — 删除用户（逻辑删除）</li>
 *   <li>GET /api/v1/users/page — 分页查询用户</li>
 *   <li>GET /api/v1/users/username/{username} — 根据用户名查询用户</li>
 * </ul>
 *
 * <p><b>统一响应格式：</b></p>
 * <pre>{@code
 * {
 *   "code": 0,
 *   "message": "操作成功",
 *   "data": { ... },
 *   "timestamp": 1694419200000,
 *   "traceId": "abc123...def456"
 * }
 * }</pre>
 *
 * @author DDDJava Team
 * @since 1.0.0
 * @see UserApplicationService
 * @see R
 */
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "用户管理", description = "用户增删改查接口")
public class UserController {

    /**
     * 用户应用服务。
     */
    private final UserApplicationService userApplicationService;

    /**
     * 构造用户控制器。
     *
     * @param userApplicationService 用户应用服务
     */
    public UserController(UserApplicationService userApplicationService) {
        this.userApplicationService = userApplicationService;
    }

    /**
     * 创建用户。
     *
     * <p>接收 CreateUserCommand 命令，执行用户创建流程。
     * 创建成功后返回完整的用户信息。</p>
     *
     * @param command 创建用户命令（请求体，JSON 格式）
     * @return 包含用户 DTO 的统一响应
     */
    @PostMapping
    @Operation(summary = "创建用户", description = "创建一个新用户，用户名和邮箱必须唯一")
    public R<UserDTO> createUser(
            @Valid @RequestBody CreateUserCommand command) {
        UserDTO userDTO = userApplicationService.createUser(command);
        return R.ok("用户创建成功", userDTO);
    }

    /**
     * 根据 ID 查询用户。
     *
     * <p>通过用户唯一标识查询用户详情。
     * 如果用户不存在，返回 404 错误。</p>
     *
     * @param id 用户 ID（路径参数）
     * @return 包含用户 DTO 的统一响应
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询用户", description = "根据用户ID查询用户详情")
    public R<UserDTO> getUserById(
            @Parameter(description = "用户ID", required = true, example = "1234567890123456789")
            @PathVariable Long id) {
        UserDTO userDTO = userApplicationService.getUserById(id);
        return R.ok(userDTO);
    }

    /**
     * 更新用户信息。
     *
     * <p>支持部分更新，仅更新用户提供的非空字段。
     * 已删除的用户不可更新。</p>
     *
     * @param id      用户 ID（路径参数）
     * @param command 更新用户命令（请求体，JSON 格式）
     * @return 包含更新后用户 DTO 的统一响应
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新用户", description = "更新用户信息，支持部分更新（仅更新非空字段）")
    public R<UserDTO> updateUser(
            @Parameter(description = "用户ID", required = true, example = "1234567890123456789")
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserCommand command) {
        UserDTO userDTO = userApplicationService.updateUser(id, command);
        return R.ok("用户更新成功", userDTO);
    }

    /**
     * 删除用户（逻辑删除）。
     *
     * <p>将用户状态标记为 DELETED，数据不物理删除。
     * 此操作不可逆，请谨慎使用。</p>
     *
     * @param id 用户 ID（路径参数）
     * @return 操作结果的统一响应
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "逻辑删除用户（将状态标记为DELETED），不可逆操作")
    public R<Void> deleteUser(
            @Parameter(description = "用户ID", required = true, example = "1234567890123456789")
            @PathVariable Long id) {
        userApplicationService.deleteUser(id);
        return R.ok("用户删除成功", null);
    }

    /**
     * 分页查询用户。
     *
     * <p>支持按关键词模糊搜索和按状态筛选。
     * 默认每页 10 条数据，可通过 pageSize 参数调整。</p>
     *
     * @param query 用户查询参数（请求参数）
     * @return 包含分页结果的统一响应
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询用户", description = "支持关键词搜索和状态筛选的分页查询")
    public R<PageResult<UserDTO>> pageUsers(
            @Valid @ModelAttribute UserQuery query) {
        PageResult<UserDTO> pageResult = userApplicationService.pageUsers(query);
        return R.ok(pageResult);
    }

    /**
     * 根据用户名查询用户。
     *
     * <p>用户名在系统中全局唯一，此接口用于按用户名快速查找用户。</p>
     *
     * @param username 用户名（路径参数）
     * @return 包含用户 DTO 的统一响应
     */
    @GetMapping("/username/{username}")
    @Operation(summary = "根据用户名查询用户", description = "通过全局唯一的用户名查找用户")
    public R<UserDTO> getUserByUsername(
            @Parameter(description = "用户名", required = true, example = "zhangsan")
            @PathVariable String username) {
        UserDTO userDTO = userApplicationService.getUserByUsername(username);
        return R.ok(userDTO);
    }
}