package org.project.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
public class ClientSim {
        public static void main(String[] args) throws InterruptedException {
            String host = "127.0.0.1";
            int port = 9000;
            NioEventLoopGroup group = new NioEventLoopGroup();//what does this do
            try {
                //pls explain from this line downards)(explain line by line)
                Bootstrap b = new Bootstrap();

                b.group(group)
                        .channel(NioSocketChannel.class)
                        .handler(new ChannelInitializer<Channel>() {
                            @Override
                            protected void initChannel(Channel ch) {
                                ch.pipeline().addLast(new SimpleClientHandler());
                            }
                        });

                Channel ch = b.connect(host, port).sync().channel();

                // send some movement commands periodically
                for (int i = 0; i < 20; i++) {
                    String cmd = String.format("MOVE %.2f %.2f\n", Math.random()*2-1, Math.random()*2-1);
                    ch.writeAndFlush(Unpooled.copiedBuffer(cmd.getBytes()));
                    Thread.sleep(100);
                }

                ch.close().sync();
            } finally {
                group.shutdownGracefully();
            }
        }
    }

    class SimpleClientHandler extends SimpleChannelInboundHandler<Object> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, Object msg) { // what does theis channelhandlectx do
            // ignore for now or print raw
            System.out.println("Received server data chunk");
        }
    }


