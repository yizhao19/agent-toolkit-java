package io.github.yizhao19.agent.core;

import io.github.yizhao19.agent.audit.AuditLog;
import io.github.yizhao19.agent.security.RateLimiter;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToolExecutorTest {

    private final AuditLog.InMemory auditLog = new AuditLog.InMemory();

    private ToolExecutor executor(int capacity) {
        Tool echo = new Tool() {
            @Override public String name() { return "echo"; }
            @Override public String description() { return "原样返回 text"; }
            @Override public Set<String> requiredPermissions() { return Set.of("echo:use"); }
            @Override public Set<String> requiredArguments() { return Set.of("text"); }
            @Override public Object execute(Map<String, Object> arguments) {
                return arguments.get("text");
            }
        };
        return new ToolExecutor(new ToolRegistry().register(echo),
                new RateLimiter(capacity, Duration.ofMinutes(1)), auditLog);
    }

    @Test
    void invokesToolAndRecordsAudit() {
        Object result = executor(10).invoke("echo", Map.of("text", "hi"),
                new CallerContext("u1", Set.of("echo:use")));
        assertEquals("hi", result);
        assertTrue(auditLog.entries().get(0).success());
    }

    @Test
    void rejectsMissingArgument() {
        ToolCallException e = assertThrows(ToolCallException.class, () ->
                executor(10).invoke("echo", Map.of(), new CallerContext("u1", Set.of("echo:use"))));
        assertEquals(ToolCallException.Code.MISSING_ARGUMENT, e.code());
    }

    @Test
    void rejectsCallerWithoutPermission() {
        ToolCallException e = assertThrows(ToolCallException.class, () ->
                executor(10).invoke("echo", Map.of("text", "hi"), new CallerContext("u2", Set.of())));
        assertEquals(ToolCallException.Code.PERMISSION_DENIED, e.code());
    }

    @Test
    void rateLimitsPerCaller() {
        ToolExecutor executor = executor(1);
        CallerContext caller = new CallerContext("u3", Set.of("echo:use"));
        executor.invoke("echo", Map.of("text", "first"), caller);
        ToolCallException e = assertThrows(ToolCallException.class, () ->
                executor.invoke("echo", Map.of("text", "second"), caller));
        assertEquals(ToolCallException.Code.RATE_LIMITED, e.code());
    }
}
