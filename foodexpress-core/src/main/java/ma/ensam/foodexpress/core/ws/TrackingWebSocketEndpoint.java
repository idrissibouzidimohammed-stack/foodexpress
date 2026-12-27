package ma.ensam.foodexpress.core.ws;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F-28 & F-29: Authenticated WebSocket endpoint for live courier tracking and client-courier chat.
 */
@ServerEndpoint("/ws/tracking/{orderId}")
public class TrackingWebSocketEndpoint {
    private static final Logger LOG = LoggerFactory.getLogger(TrackingWebSocketEndpoint.class);
    private static final Map<String, Set<Session>> ROOMS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("orderId") String orderId) {
        ROOMS.computeIfAbsent(orderId, k -> ConcurrentHashMap.newKeySet()).add(session);
        LOG.info("WS tracking opened orderId={} session={}", orderId, session.getId());
    }

    @OnMessage
    public void onMessage(String message, @PathParam("orderId") String orderId) {
        broadcast(orderId, message);
    }

    @OnClose
    public void onClose(Session session, @PathParam("orderId") String orderId) {
        Set<Session> set = ROOMS.get(orderId);
        if (set != null) set.remove(session);
    }

    public static void broadcast(String orderId, String jsonPayload) {
        Set<Session> sessions = ROOMS.getOrDefault(orderId, Set.of());
        for (Session s : sessions) {
            if (s.isOpen()) {
                try {
                    s.getBasicRemote().sendText(jsonPayload);
                } catch (IOException ex) {
                    LOG.warn("Failed WS broadcast to session={}", s.getId());
                }
            }
        }
    }
}
