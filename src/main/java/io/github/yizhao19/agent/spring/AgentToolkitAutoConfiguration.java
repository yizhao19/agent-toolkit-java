package io.github.yizhao19.agent.spring;

import io.github.yizhao19.agent.audit.AuditLog;
import io.github.yizhao19.agent.core.ToolExecutor;
import io.github.yizhao19.agent.core.ToolRegistry;
import io.github.yizhao19.agent.security.RateLimiter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Spring Boot Starter 自动装配：引入依赖后自动注册
 * ToolRegistry / RateLimiter / AuditLog / ToolExecutor 四个 Bean，
 * 业务方只需把 Tool 实现声明为 Bean 并注册即可。
 */
@AutoConfiguration
public class AgentToolkitAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ToolRegistry toolRegistry() {
        return new ToolRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    public RateLimiter rateLimiter() {
        return new RateLimiter(60, java.time.Duration.ofSeconds(1));
    }

    @Bean
    @ConditionalOnMissingBean
    public AuditLog auditLog() {
        return new AuditLog.InMemory();
    }

    @Bean
    @ConditionalOnMissingBean
    public ToolExecutor toolExecutor(ToolRegistry registry, RateLimiter limiter, AuditLog auditLog) {
        return new ToolExecutor(registry, limiter, auditLog);
    }
}
