package io.github.yizhao19.agent.audit;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.List;

/**
 * 文件审计实现：每条记录一行 TSV 落盘，并提供按工具/调用方查询。
 * 结构与数据库表一致（at, caller_id, tool_name, success, detail），
 * 迁移到 MySQL 时只需把 append 换成 INSERT、query 换成 SELECT。
 */
public final class FileAuditLog implements AuditLog {

    private final Path file;

    public FileAuditLog(Path file) {
        this.file = file;
    }

    @Override
    public synchronized void record(Entry entry) {
        String line = String.join("\t",
                entry.at().toString(), entry.callerId(), entry.toolName(),
                String.valueOf(entry.success()), entry.detail().replace('\t', ' ')) + "\n";
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<Entry> query(String toolName, String callerId) {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                    .map(line -> line.split("\t", 5))
                    .filter(parts -> parts.length == 5)
                    .map(parts -> new Entry(Instant.parse(parts[0]), parts[1], parts[2],
                            Boolean.parseBoolean(parts[3]), parts[4]))
                    .filter(e -> toolName == null || e.toolName().equals(toolName))
                    .filter(e -> callerId == null || e.callerId().equals(callerId))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
