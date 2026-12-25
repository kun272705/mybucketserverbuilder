package com.mycompany.myaccesscontrolserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.Http2FrameStream;
import io.netty.handler.codec.http2.Http2Headers;

@Sharable
public class MyAccessController extends AccessController {

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

      Http2FrameStream stream = headersFrame.stream();

      Http2Headers headers = headersFrame.headers();

      controlAccess(ctx, stream, headers);

    }

  }

  @Override
  public void controlAccess(ChannelHandlerContext ctx, Http2FrameStream stream, Http2Headers headers) {

  }

}

