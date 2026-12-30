package com.mycompany.mybucketserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.epoll.EpollIoHandler;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http2.Http2FrameCodec;
import io.netty.handler.codec.http2.Http2FrameCodecBuilder;
import io.netty.handler.codec.http2.Http2MultiplexHandler;

public class MyHttpServer {

  public static void main(String[] args) {

    Logger logger = LoggerFactory.getLogger(MyHttpServer.class);

    Path dataRoot = Path.of(args[0]);

    String inetAddr = args[1];
    int inetPort = Integer.parseInt(args[2]);

    MyPermissionVerifier permissionVerifier = new MyPermissionVerifier();

    ChannelHandler fileManager = new MyFileManager(dataRoot);

    ChannelHandler accessController = new MyAccessController(permissionVerifier, fileManager);

    ChannelInitializer<SocketChannel> channelInitializer = new ChannelInitializer<SocketChannel>() {

      @Override
      public void initChannel(SocketChannel socketChannel) {

        Http2FrameCodec http2FrameCodec = Http2FrameCodecBuilder.forServer().build();

        Http2MultiplexHandler accessController2 = new Http2MultiplexHandler(accessController);

        ChannelPipeline channelPipeline = socketChannel.pipeline();
        channelPipeline.addLast(http2FrameCodec);
        channelPipeline.addLast(accessController2);

      }

    };

    EventLoopGroup eventLoopGroup = new MultiThreadIoEventLoopGroup(EpollIoHandler.newFactory());

    Thread shutdownHook = new Thread() {

      @Override
      public void run() {

        if (eventLoopGroup.isShuttingDown()) {

          return;

        }

        eventLoopGroup.shutdownGracefully();

        logger.info("Gracefully shutting down the server");

      }

    };

    Runtime.getRuntime().addShutdownHook(shutdownHook);

    ServerBootstrap serverBootstrap = new ServerBootstrap();
    serverBootstrap.childHandler(channelInitializer);
    serverBootstrap.group(eventLoopGroup);
    serverBootstrap.channel(EpollServerSocketChannel.class);

    try {

      ChannelFuture channelFuture = serverBootstrap.bind(inetAddr, inetPort).sync();

      logger.info("Started the server");

      channelFuture.channel().closeFuture().sync();

    } catch (Exception e) {

      logger.error("Unable to start the server", e);

    }

    eventLoopGroup.shutdownGracefully();

    logger.info("Gracefully shutting down the server");

  }

}

