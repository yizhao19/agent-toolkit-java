package io.github.yizhao19.agent.audit;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 工具调用审计日志。生产环境可替换为数据库或消息队列实现，
 * 接口保持不变。
 */
public interface AuditLog {

    void record(Entry entry);

    record Entry(Instant at, String callerId, String toolName, boolean success, String detail) {
    }

    /** 内存实现，适合示例与测试。 */
    final class InMemory implements AuditLog {
        private final List<Entry> entries = new CopyOnWriteArrayList<>();

        @Override
        public void record(Entry entry) {
            entries.add(entry);
        }

        public List<Entry> entries() {
            return List.copyOf(entries);
        }
    }
}
