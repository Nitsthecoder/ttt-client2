package backend;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.Map;
import java.util.concurrent.CompletionStage;

public class OnlineClient {

    public interface Listener {
        void onHello(String wsId);
        void onMatchCreated(String sessionId, String matchName, String code, String symbol);
        void onMatchJoined(String sessionId, String matchName, String code, String symbol);
        void onState(Map<String, Object> state);
        void onError(String message);
    }

    private final ObjectMapper mapper = new ObjectMapper();
    private final Listener listener;

    private WebSocket ws;

    public OnlineClient(Listener listener) {
        this.listener = listener;
    }

    public void connect(String wsUrl) {
        HttpClient client = HttpClient.newHttpClient();
        ws = client.newWebSocketBuilder()
                .buildAsync(URI.create(wsUrl), new WebSocket.Listener() {

                    private final StringBuilder buf = new StringBuilder();

                    @Override
                    public void onOpen(WebSocket webSocket) {
                        webSocket.request(1);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        buf.append(data);
                        if (last) {
                            String msg = buf.toString();
                            buf.setLength(0);
                            handleIncoming(msg);
                        }
                        webSocket.request(1);
                        return null;
                    }

                    @Override
                    public void onError(WebSocket webSocket, Throwable error) {
                        SwingUtilities.invokeLater(() -> listener.onError("WebSocket error: " + error.getMessage()));
                    }
                }).join();
    }

    public void createMatch(String matchName, String username) {
        send("CREATE_MATCH", Map.of("matchName", matchName, "username", username));
    }

    public void joinMatch(String matchName, String code, String username) {
        send("JOIN_MATCH", Map.of("matchName", matchName, "code", code, "username", username));
    }

    public void sendMove(String sessionId, int index) {
        send("MOVE", Map.of("sessionId", sessionId, "index", index));
    }

    private void send(String type, Map<String, Object> data) {
        try {
            String json = mapper.writeValueAsString(Map.of("type", type, "data", data));
            ws.sendText(json, true);
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> listener.onError("Send failed: " + e.getMessage()));
        }
    }

    @SuppressWarnings("unchecked")
    private void handleIncoming(String json) {
        try {
            Map<String, Object> msg = mapper.readValue(json, Map.class);
            String type = (String) msg.get("type");
            Map<String, Object> data = (Map<String, Object>) msg.get("data");

            SwingUtilities.invokeLater(() -> {
                switch (type) {
                    case "HELLO" -> listener.onHello((String) data.get("wsId"));
                    case "MATCH_CREATED" -> listener.onMatchCreated(
                            (String) data.get("sessionId"),
                            (String) data.get("matchName"),
                            (String) data.get("code"),
                            (String) data.get("symbol")
                    );
                    case "MATCH_JOINED" -> listener.onMatchJoined(
                            (String) data.get("sessionId"),
                            (String) data.get("matchName"),
                            (String) data.get("code"),
                            (String) data.get("symbol")
                    );
                    case "STATE" -> listener.onState(data);
                    case "ERROR" -> listener.onError((String) data.get("message"));
                    default -> listener.onError("Unknown message type: " + type);
                }
            });

        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> listener.onError("Bad message: " + e.getMessage()));
        }
    }
}
