package websocket;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

public class WebSocketClient implements WebSocket.Listener {

    private volatile WebSocket webSocket;

    private final Consumer<String> onMessageReceived;

    private final StringBuilder buffer = new StringBuilder();

    private final HttpClient httpClient =
        HttpClient.newHttpClient();

    private final AtomicBoolean connecting =
        new AtomicBoolean(false);

    private final AtomicBoolean reconnectScheduled =
        new AtomicBoolean(false);

    private final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r);
            thread.setDaemon(true);
            return thread;
        });

    public WebSocketClient(
            Consumer<String> onMessageReceived) {

        this.onMessageReceived = onMessageReceived;
    }

    public void connect() {

        if (webSocket != null
                && !webSocket.isInputClosed()
                && !webSocket.isOutputClosed()) {
            return;
        }

        if (!connecting.compareAndSet(false, true)) {
            return;
        }

        httpClient.newWebSocketBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .buildAsync(
                URI.create("ws://127.0.0.1:8085"),
                this
            )
            .whenComplete((ws, error) -> {

                connecting.set(false);

                if (error != null) {

                    System.out.println(
                        "WebSocket gagal terhubung"
                    );

                    reconnect();
                }
            });
    }

    private void reconnect() {

        if (!reconnectScheduled.compareAndSet(
                false, true)) {
            return;
        }

        System.out.println(
            "Mencoba koneksi ulang dalam 3 detik..."
        );

        scheduler.schedule(() -> {

            reconnectScheduled.set(false);
            connect();

        }, 3, TimeUnit.SECONDS);
    }

    @Override
    public void onOpen(WebSocket webSocket) {

        this.webSocket = webSocket;

        buffer.setLength(0);

        System.out.println("WebSocket connected");

        webSocket.request(1);

        // Sinkronisasi ulang setelah koneksi berhasil
        if (onMessageReceived != null) {

            SwingUtilities.invokeLater(() -> {

                onMessageReceived.accept(
                    "{\"type\":\"layanan_updated\"}"
                );

                onMessageReceived.accept(
                    "{\"type\":\"transaksi_updated\"}"
                );
            });
        }
    }

    @Override
    public CompletionStage<?> onText(
            WebSocket webSocket,
            CharSequence data,
            boolean last) {

        buffer.append(data);

        if (last) {

            String message = buffer.toString();

            buffer.setLength(0);

            System.out.println(
                "Received real-time update: " + message
            );

            if (onMessageReceived != null) {

                SwingUtilities.invokeLater(() ->
                    onMessageReceived.accept(message)
                );
            }
        }

        webSocket.request(1);

        return null;
    }

    public void sendMessage(String message) {

        WebSocket ws = this.webSocket;

        if (ws != null && !ws.isOutputClosed()) {

            ws.sendText(message, true);

        } else {

            System.out.println(
                "WebSocket belum terhubung"
            );
        }
    }

    @Override
    public void onError(
            WebSocket webSocket,
            Throwable error) {

        this.webSocket = null;

        webSocket.abort();

        System.out.println(
            "WebSocket error: " + error.getMessage()
        );

        reconnect();
    }

    @Override
    public CompletionStage<?> onClose(
            WebSocket webSocket,
            int statusCode,
            String reason) {

        this.webSocket = null;

        System.out.println("WebSocket disconnected");

        reconnect();

        return null;
    }
}