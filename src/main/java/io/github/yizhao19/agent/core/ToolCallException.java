package io.github.yizhao19.agent.core;

/** 工具调用被拒绝或执行失败时抛出，{@link #code()} 可直接映射为 API 错误码。 */
public class ToolCallException extends RuntimeException {

    public enum Code {
        TOOL_NOT_FOUND,
        MISSING_ARGUMENT,
        PERMISSION_DENIED,
        RATE_LIMITED,
        EXECUTION_FAILED
    }

    private final Code code;

    public ToolCallException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public ToolCallException(Code code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public Code code() {
        return code;
    }
}
