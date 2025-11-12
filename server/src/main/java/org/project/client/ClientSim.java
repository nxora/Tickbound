package org.project.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.util.CharsetUtil;

public class ClientSim {
    public static void main(String[] args) throws InterruptedException {
        String host = "127.0.0.1";
        int port = 9000;
        NioEventLoopGroup group = new NioEventLoopGroup();
        try {
            Bootstrap b = new Bootstrap();

            b.group(group)
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<Channel>() {
                        @Override
                        protected void initChannel(Channel ch) {
                            ch.pipeline()
                                    .addLast(new LineBasedFrameDecoder(512))
                                    .addLast(new StringDecoder(CharsetUtil.UTF_8))
                                    .addLast(new SimpleClientHandler());
                        }
                    });

            Channel ch = b.connect(host, port).sync().channel();

            // send a /name to set display name
            ch.writeAndFlush(Unpooled.copiedBuffer(("/name " + "Dave" + "\n").getBytes()));

            // send some movement commands periodically and PINGs
            for (int i = 0; i < 40; i++) {
                if (i % 10 == 0) {
                    // every 10 iterations say hello
                    String say = String.format("/say Hello from client iteration %d\n", i);
                    ch.writeAndFlush(Unpooled.copiedBuffer(say.getBytes()));
                }

                // movement
                String cmd = String.format("MOVE %.2f %.2f\n", Math.random()*2-1, Math.random()*2-1);
                ch.writeAndFlush(Unpooled.copiedBuffer(cmd.getBytes()));

                // send a heartbeat occasionally
                if (i % 5 == 0) {
                    ch.writeAndFlush(Unpooled.copiedBuffer("PING\n".getBytes()));
                }

                Thread.sleep(100);
            }

            ch.close().sync();
        } finally {
            group.shutdownGracefully();
        }
    }
}

class SimpleClientHandler extends SimpleChannelInboundHandler<String> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        // print server messages: SNAPSHOT, CHAT, PONG, WELCOME, etc.
        System.out.println("SERVER -> " + msg.trim());
    }
}
