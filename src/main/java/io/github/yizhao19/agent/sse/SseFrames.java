package io.github.yizhao19.agent.sse;

/** SSE 流式帧编码：把工具执行结果分片推送给前端。 */
public final class SseFrames {

    private SseFrames() {
    }

    public static String event(String name, String data) {
        StringBuilder frame = new StringBuilder();
        frame.append("event: ").append(name).append('\n');
        for (String line : data.split("\n", -1)) {
            frame.append("data: ").append(line).append('\n');
        }
        return frame.append('\n').toString();
    }

    public static String done() {
        return "data: [DONE]\n\n";
    }
}
