package org.project.networking;

import org.project.core.GameLoop;
import org.project.core.PlayerInput;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.util.CharsetUtil;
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
        }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        msg = msg.trim();
        if (msg.isEmpty()) return;

        if (msg.startsWith("MOVE")) {
            String[] parts = msg.split("\\s+");
            try {
                double dx = Double.parseDouble(parts[1]);
                double dy = Double.parseDouble(parts[2]);
                PlayerInput input = new PlayerInput(playerId, dx, dy);
                gameLoop.offerInput(playerId, input);
            } catch (Exception e) {
                log.warn("Invalid MOVE: {}", msg);
            }
        }
    }

    @Override
        public void channelInactive(ChannelHandlerContext ctx) {
            log.info("Client disconnected: {}", playerId);
            gameLoop.removePlayer(playerId);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            log.error("Handler exception", cause);
            ctx.close();
        }


}
