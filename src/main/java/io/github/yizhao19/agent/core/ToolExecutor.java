package io.github.yizhao19.agent.core;

import io.github.yizhao19.agent.audit.AuditLog;
import io.github.yizhao19.agent.security.RateLimiter;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * 工具调用的统一入口，依次执行：
 * 工具查找 → 参数校验 → 权限校验 → 限流 → 执行 → 审计记录。
 * 任一步骤失败都会记录审计并抛出带错误码的 {@link ToolCallException}。
 */
public final class ToolExecutor {

    private final ToolRegistry registry;
    private final RateLimiter rateLimiter;
    private final AuditLog auditLog;

    public ToolExecutor(ToolRegistry registry, RateLimiter rateLimiter, AuditLog auditLog) {
        this.registry = Objects.requireNonNull(registry);
        this.rateLimiter = Objects.requireNonNull(rateLimiter);
        this.auditLog = Objects.requireNonNull(auditLog);
    }

    public Object invoke(String toolName, Map<String, Object> arguments, CallerContext caller) {
        Map<String, Object> args = arguments == null ? Map.of() : arguments;
        try {
            Tool tool = registry.find(toolName).orElseThrow(() ->
                    new ToolCallException(ToolCallException.Code.TOOL_NOT_FOUND, "工具不存在: " + toolName));

            for (String required : tool.requiredArguments()) {
                if (!args.containsKey(required) || args.get(required) == null) {
                    throw new ToolCallException(ToolCallException.Code.MISSING_ARGUMENT,
                            "缺少必填参数: " + required);
                }
            }

            if (!caller.hasAll(tool.requiredPermissions())) {
                throw new ToolCallException(ToolCallException.Code.PERMISSION_DENIED,
                        "调用方 " + caller.callerId() + " 无权调用工具: " + toolName);
            }

            if (!rateLimiter.tryAcquire(caller.callerId())) {
                throw new ToolCallException(ToolCallException.Code.RATE_LIMITED,
                        "调用过于频繁，请稍后再试: " + caller.callerId());
            }

            Object result = tool.execute(args);
            auditLog.record(new AuditLog.Entry(Instant.now(), caller.callerId(), toolName, true, "ok"));
            return result;
        } catch (ToolCallException e) {
            auditLog.record(new AuditLog.Entry(Instant.now(), caller.callerId(), toolName, false, e.code().name()));
            throw e;
        } catch (Exception e) {
            auditLog.record(new AuditLog.Entry(Instant.now(), caller.callerId(), toolName, false,
                    ToolCallException.Code.EXECUTION_FAILED.name()));
            throw new ToolCallException(ToolCallException.Code.EXECUTION_FAILED,
                    "工具执行失败: " + toolName, e);
        }
    }
}
