# agent-toolkit-java

> Java Agent 工具调用工程模板：让大模型的工具调用有权限、有审计、有限流，而不是裸奔。

![CI](https://github.com/yizhao19/agent-toolkit-java/actions/workflows/main.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)
![Tests](https://img.shields.io/badge/Tests-JUnit%205-blue?style=flat-square)

## 业务场景

**问题**：企业把大模型接进业务系统后，模型能调用查订单、改数据、发通知等工具。没有治理层时，越权调用、刷接口、出事查不到是谁干的，都是真实事故源。

**方案**：所有工具调用走统一入口，依次过参数校验 → 权限校验 → 令牌桶限流 → 执行 → 审计落盘；工具描述可自动生成 Function Calling 格式，Spring Boot 项目引入 Starter 即自动装配。

**效果**：无权限调用在执行前被拒绝、超频调用被限流、每次调用都有审计记录可查。4 个测试场景覆盖正常调用、缺参数、越权、限流，CI 每次提交自动验证。

## 为什么需要它

很多 Agent Demo 把工具直接暴露给大模型：参数不校验、权限不控制、调用不留痕、频率不限流。
一旦接入真实业务，这四件事任何一件出问题都是事故。这个模板把它们收敛到一个统一入口：

```
工具查找 → 参数校验 → 权限校验 → 限流 → 执行 → 审计记录
```

## 核心能力

| 能力 | 说明 |
|---|---|
| 工具注册 | 线程安全的 `ToolRegistry`，工具以接口形式声明名称、权限与必填参数 |
| 参数校验 | 必填参数缺失时拒绝调用，并返回结构化错误码 |
| 权限控制 | 每个工具声明所需权限，调用方上下文统一校验 |
| 调用限流 | 按调用方独立计数的令牌桶，避免单个调用方耗尽配额 |
| 调用审计 | 每次调用（成功或失败）都记录审计条目，可替换为数据库实现 |

## 快速开始

```java
Tool weather = new Tool() {
    public String name() { return "weather.query"; }
    public String description() { return "查询指定城市的天气"; }
    public Set<String> requiredPermissions() { return Set.of("weather:read"); }
    public Set<String> requiredArguments() { return Set.of("city"); }
    public Object execute(Map<String, Object> args) {
        return args.get("city") + "：晴，26°C";
    }
};

ToolExecutor executor = new ToolExecutor(
        new ToolRegistry().register(weather),
        new RateLimiter(10, Duration.ofMinutes(1)),
        new AuditLog.InMemory());

Object result = executor.invoke("weather.query",
        Map.of("city", "苏州"),
        new CallerContext("demo-user", Set.of("weather:read")));
```

## 运行示例与测试

```bash
# 运行测试
mvn test

# 运行最小示例
mvn -q compile && java -cp target/classes io.github.yizhao19.agent.example.Demo

# 或用 Docker 一键运行示例
docker build -t agent-toolkit-java . && docker run --rm agent-toolkit-java
```

## 项目结构

```
src/main/java/io/github/yizhao19/agent/
├── core/       Tool、ToolRegistry、ToolExecutor、CallerContext
├── security/   RateLimiter（令牌桶限流）
├── audit/      AuditLog（审计接口与内存实现）
└── example/    Demo（最小可运行示例）
```

## 路线图

- [x] 工具注册、参数校验、权限控制、限流、审计
- [x] Spring Boot Starter 自动装配
- [x] 工具描述自动生成（对接大模型 Function Calling 格式）
- [x] 审计日志数据库实现与查询接口
- [x] SSE 流式结果返回示例

## License

[MIT](LICENSE)
