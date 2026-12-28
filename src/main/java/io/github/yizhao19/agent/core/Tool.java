package io.github.yizhao19.agent.core;

import java.util.Map;
import java.util.Set;

/**
 * Agent 可调用的工具。实现方只需声明名称、所需权限、必填参数与执行逻辑，
 * 参数校验、权限控制、限流与审计由 {@link ToolExecutor} 统一处理。
 */
public interface Tool {

    /** 工具唯一名称，例如 {@code weather.query}。 */
    String name();

    /** 工具用途说明，可直接用于生成给大模型的工具描述。 */
    String description();

    /** 调用该工具所需的权限集合，空集合表示无需特殊权限。 */
    default Set<String> requiredPermissions() {
        return Set.of();
    }

    /** 必填参数名，缺失时执行器会拒绝调用。 */
    default Set<String> requiredArguments() {
        return Set.of();
    }

    /** 执行工具。参数已通过必填校验。 */
    Object execute(Map<String, Object> arguments) throws Exception;
}
