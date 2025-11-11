package org.project.networking;

import org.project.core.GameLoop;
import org.project.core.PlayerInput;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.util.CharsetUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class GameServerHandler extends SimpleChannelInboundHandler<ByteBuf> {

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
        protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
            // Very simple protocol: text lines like "MOVE dx dy"
            String s = msg.toString(CharsetUtil.UTF_8).trim();
            if (s.isEmpty()) return;

            // parse naive
            if (s.startsWith("MOVE")) {
                String[] parts = s.split("\\s+");
                try {
                    double dx = Double.parseDouble(parts[1]);
                    double dy = Double.parseDouble(parts[2]);
                    PlayerInput input = new PlayerInput(playerId, dx, dy);
                    gameLoop.offerInput(playerId, input);
                } catch (Exception e) {
                    log.warn("Invalid MOVE: {}", s);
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
