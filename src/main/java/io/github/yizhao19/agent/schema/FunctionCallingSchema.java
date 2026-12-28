package io.github.yizhao19.agent.schema;

import io.github.yizhao19.agent.core.Tool;
import io.github.yizhao19.agent.core.ToolRegistry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 把已注册工具生成大模型 Function Calling 格式的工具描述（OpenAI 兼容结构）。 */
public final class FunctionCallingSchema {

    private FunctionCallingSchema() {
    }

    public static Map<String, Object> describe(Tool tool) {
        Map<String, Object> properties = new LinkedHashMap<>();
        for (String arg : tool.requiredArguments()) {
            properties.put(arg, Map.of("type", "string", "description", arg));
        }
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("type", "object");
        parameters.put("properties", properties);
        parameters.put("required", new ArrayList<>(tool.requiredArguments()));

        Map<String, Object> function = new LinkedHashMap<>();
        function.put("name", tool.name().replace('.', '_'));
        function.put("description", tool.description());
        function.put("parameters", parameters);

        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "function");
        schema.put("function", function);
        return schema;
    }

    public static List<Map<String, Object>> describeAll(ToolRegistry registry) {
        return registry.all().stream().map(FunctionCallingSchema::describe).toList();
    }
}
