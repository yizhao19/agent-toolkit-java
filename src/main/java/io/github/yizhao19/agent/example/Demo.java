package io.github.yizhao19.agent.example;

import io.github.yizhao19.agent.audit.AuditLog;
import io.github.yizhao19.agent.core.CallerContext;
import io.github.yizhao19.agent.core.Tool;
import io.github.yizhao19.agent.core.ToolExecutor;
import io.github.yizhao19.agent.core.ToolRegistry;
import io.github.yizhao19.agent.security.RateLimiter;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

/** 最小可运行示例：注册一个天气工具并完成一次受控调用。 */
public final class Demo {

    public static void main(String[] args) {
        Tool weather = new Tool() {
            @Override public String name() { return "weather.query"; }
            @Override public String description() { return "查询指定城市的天气"; }
            @Override public Set<String> requiredPermissions() { return Set.of("weather:read"); }
            @Override public Set<String> requiredArguments() { return Set.of("city"); }
            @Override public Object execute(Map<String, Object> arguments) {
                return arguments.get("city") + "：晴，26°C";
            }
        };

        AuditLog.InMemory auditLog = new AuditLog.InMemory();
        ToolExecutor executor = new ToolExecutor(
                new ToolRegistry().register(weather),
                new RateLimiter(10, Duration.ofMinutes(1)),
                auditLog);

        CallerContext caller = new CallerContext("demo-user", Set.of("weather:read"));
        System.out.println(executor.invoke("weather.query", Map.of("city", "苏州"), caller));
        auditLog.entries().forEach(e -> System.out.println("审计: " + e));
    }
}
