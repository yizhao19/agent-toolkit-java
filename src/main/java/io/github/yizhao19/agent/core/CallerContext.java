package io.github.yizhao19.agent.core;

import java.util.Set;

/** 调用方上下文：谁在调用、拥有哪些权限。 */
public record CallerContext(String callerId, Set<String> permissions) {

    public CallerContext {
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }

    public boolean hasAll(Set<String> required) {
        return permissions.containsAll(required);
    }
}
