package org.project.networking;

import org.project.core.GameLoop;
import org.project.core.PlayerInput;
import io.netty.channel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class GameServerHandler extends SimpleChannelInboundHandler<String> {

    private static final Logger log = LoggerFactory.getLogger(GameServerHandler.class);
    private final GameLoop gameLoop;
    private final String playerId;

    public GameServerHandler(GameLoop gameLoop) {
        this.gameLoop = gameLoop;
        this.playerId = UUID.randomUUID().toString();
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        log.info("Client connected: {}", playerId);
        gameLoop.addPlayer(playerId, ctx.channel());
        // greet client
        gameLoop.sendToPlayer(playerId, "WELCOME " + playerId + "\n");
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        msg = msg.trim();
        if (msg.isEmpty()) return;

        // Update lastSeen immediately (also updated in offerInput)
        // Do NOT accept any client-supplied playerId -> UUID forging prevention
        try {
            if (msg.startsWith("MOVE")) {
                String[] parts = msg.split("\\s+");
                if (parts.length >= 3) {
                    double dx = Double.parseDouble(parts[1]);
                    double dy = Double.parseDouble(parts[2]);
                    PlayerInput input = PlayerInput.move(playerId, dx, dy);
                    gameLoop.offerInput(playerId, input);
                }
            } else if (msg.startsWith("/say ")) {
                String text = msg.substring(5).trim();
                PlayerInput input = PlayerInput.chatMsg(playerId, text);
                gameLoop.offerInput(playerId, input);
            } else if (msg.startsWith("/name ")) {
                String name = msg.substring(6).trim();
                PlayerInput input = PlayerInput.nameChange(playerId, name);
                gameLoop.offerInput(playerId, input);
            } else if (msg.equals("PING")) {
                // update last seen; optionally reply directly
                // Reply with PONG immediately from this thread (cheap)
                ctx.writeAndFlush(ctx.alloc().buffer().writeBytes("PONG\n".getBytes()));
                // Also record as a ping input so server tick sees activity if needed
                PlayerInput input = PlayerInput.ping(playerId);
                gameLoop.offerInput(playerId, input);
            } else {
                // unknown commands could be chat fallback or ignored
                // treat as chat
                PlayerInput input = PlayerInput.chatMsg(playerId, msg);
                gameLoop.offerInput(playerId, input);
            }
        } catch (NumberFormatException ex) {
            log.warn("Invalid numeric input from {}: {}", playerId, msg);
        } catch (Exception ex) {
            log.error("Unexpected error parsing msg: {}", msg, ex);
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        log.info("Client disconnected: {}", playerId);
        gameLoop.removePlayer(playerId);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("Handler exception for {}: ", playerId, cause);
        ctx.close();
    }
}
