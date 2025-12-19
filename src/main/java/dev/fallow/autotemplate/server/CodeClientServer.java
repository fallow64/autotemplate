package dev.fallow.autotemplate.server;

import dev.dfonline.flint.Flint;
import dev.dfonline.flint.User;
import dev.dfonline.flint.hypercube.Mode;
import dev.dfonline.flint.hypercube.Plot;
import dev.fallow.autotemplate.AutoTemplateClient;
import dev.fallow.autotemplate.config.AutoTemplateConfig;
import dev.fallow.autotemplate.template.TemplatePlacer;
import dev.fallow.autotemplate.util.TemplateUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3i;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WebSocket server implementing the CodeClient Item API.
 * <p>
 * TODO: this is much more of a shim than an implementation.
 */
public class CodeClientServer extends WebSocketServer {
    private static CodeClientServer instance = null;
    private final Map<WebSocket, List<ItemStack>> templateQueues = new HashMap<>();

    public CodeClientServer(int port) {
        super(new InetSocketAddress(port));
        setReuseAddr(true);
    }

    public static synchronized void startServer() {
        if (instance != null) {
            stopServer();
        }

        AutoTemplateConfig config = AutoTemplateConfig.HANDLER.instance();
        if (!config.enableCodeClientServer) {
            return;
        }

        try {
            instance = new CodeClientServer(config.codeClientServerPort);
            instance.start();
            AutoTemplateClient.LOGGER.info("ItemAPI server started on port {}", config.codeClientServerPort);
        } catch (Exception e) {
            AutoTemplateClient.LOGGER.error("Failed to start ItemAPI server: {}", e.getMessage());
        }
    }

    public static synchronized void stopServer() {
        if (instance != null) {
            try {
                instance.stop(1000);
                AutoTemplateClient.LOGGER.info("ItemAPI server stopped");
            } catch (Exception e) {
                AutoTemplateClient.LOGGER.error("Error stopping ItemAPI server: {}", e.getMessage());
            } finally {
                instance = null;
            }
        }
    }

    public static synchronized void restartServer() {
        stopServer();
        startServer();
    }

    public static boolean isRunning() {
        return instance != null;
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        AutoTemplateClient.LOGGER.info("ItemAPI: New connection from {}", conn.getRemoteSocketAddress());
        templateQueues.put(conn, new ArrayList<>());
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        AutoTemplateClient.LOGGER.info("ItemAPI: Connection closed: {}", reason);
        templateQueues.remove(conn);
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        try {
            handleMessage(conn, message);
        } catch (Exception e) {
            conn.send("internal error");
            AutoTemplateClient.LOGGER.error("Internal error on message", e);
        }
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        AutoTemplateClient.LOGGER.error("WebSocket Error", ex);
    }

    @Override
    public void onStart() {
        AutoTemplateClient.LOGGER.info("ItemAPI server started successfully");
    }

    private void handleMessage(WebSocket conn, String message) {
        message = message.trim();

        if (message.equals("place")) {
            handlePlaceStart(conn);
        } else if (message.equals("place go")) {
            handlePlaceGo(conn);
        } else if (message.equals("place swap") || message.equals("place compact")) {
            // ignore for now
        } else if (message.startsWith("place ")) {
            String templateData = message.substring(6); // Remove "place " prefix
            handlePlaceAdd(conn, templateData);
        } else if (message.startsWith("scopes ")) {
            // scopes are not implemented :3
            conn.send("auth");
        } else if (message.equals("mode")) {
            // spawn, play, build, code
            String mode = switch (Flint.getUser().getMode()) {
                case SPAWN -> "spawn";
                case PLAY -> "play";
                case DEV, CODE_SPECTATE -> "code";
                case BUILD -> "build";
                case NONE -> "error unknown mode";
            };
            conn.send(mode);
        } else {
            conn.send("error unknown command");
        }
    }

    private void handlePlaceStart(WebSocket conn) {
        List<ItemStack> queue = templateQueues.get(conn);
        if (queue != null) {
            queue.clear();
        } else {
            conn.send("not initialized");
        }
    }

    private void handlePlaceAdd(WebSocket conn, String templateData) {
        List<ItemStack> queue = templateQueues.get(conn);
        if (queue == null) {
            conn.send("not initialized");
            return;
        }

        ItemStack template = TemplateUtil.defaultTemplateFromData(templateData);
        if (template.isEmpty()) {
            conn.send("invalid template");
            return;
        }

        queue.add(template);
    }

    private void handlePlaceGo(WebSocket conn) {
        User user = Flint.getUser();

        // Validate user is in a plot
        Plot plot = user.getPlot();
        if (plot == null) {
            conn.send("error not in plot");
            return;
        }

        // Validate user is in dev mode
        if (user.getMode() != Mode.DEV) {
            conn.send("error not in dev mode");
            return;
        }

        List<ItemStack> queue = templateQueues.get(conn);
        if (queue == null || queue.isEmpty()) {
            return;
        }

        // Place templates
        Vec3i origin = plot.getDevOrigin();
        TemplatePlacer placer = new TemplatePlacer(
                origin,
                new ArrayList<>(queue), // Copy the queue
                AutoTemplateConfig.HANDLER.instance().getTemplatePlacerConfig()
        );

        try {
            placer.run();
            queue.clear();
            conn.send("place done");
        } catch (Exception e) {
            conn.send("internal error while placing");
        }
    }
}
