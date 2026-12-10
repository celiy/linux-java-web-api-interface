package com.jwai.linux_jwai.utils.websocket;

import com.pty4j.PtyProcess;
import com.pty4j.PtyProcessBuilder;
import org.jspecify.annotations.NonNull;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TerminalWebSocketHandler extends TextWebSocketHandler {
    // Attribute to store processes open by connection
    private final Map<String, PtyProcess> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        // Runs when the client connects

        try {
            Map<String, String> env = new HashMap<>(System.getenv());
            env.put("TERM", "xterm-256color");

            PtyProcess process = new PtyProcessBuilder()
                    .setCommand(new String[]{"/bin/bash"})
                    .setDirectory(System.getProperty("user.home"))
                    .setEnvironment(env)
                    .start();

            sessions.put(session.getId(), process);

            // Read terminal output in a separate thread and stream it to the client
            Thread readerThread = new Thread(() -> {
                try (InputStream in = process.getInputStream()) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = in.read(buffer)) != -1) {
                        if (!session.isOpen()) {
                            break;
                        }
                        String output = new String(buffer, 0, len, StandardCharsets.UTF_8);
                        session.sendMessage(new TextMessage(output));
                    }
                } catch (IOException ignored) {
                    // Stream closed when process exits or client disconnects
                }
            });
            readerThread.setDaemon(true);
            readerThread.start();
        } catch (IOException e) {
            System.out.println(e.toString());
        }
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) throws Exception {
        PtyProcess process = sessions.get(session.getId());
        if (process == null || !process.isAlive()) {
            return;
        }

        OutputStream out = process.getOutputStream();
        out.write(message.getPayload().getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        // Runs when the client disconnects, used to kill the process after this

        PtyProcess process = sessions.remove(session.getId());
        if (process != null) {
            process.destroyForcibly();
        }
    }
}
