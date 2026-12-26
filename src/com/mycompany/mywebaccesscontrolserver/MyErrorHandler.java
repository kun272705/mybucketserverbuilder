package com.mycompany.mywebaccesscontrolserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http2.Http2FrameStream;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;

@Sharable
public class MyErrorHandler extends ErrorHandler {

  private Logger logger = LoggerFactory.getLogger(MyErrorHandler.class);

  @Override
  public void handleError(ChannelHandlerContext ctx, Object msg, int status) {

    Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

    Http2FrameStream stream = headersFrame.stream();

    Http2Headers headers = headersFrame.headers();

    Http2Headers headers2 = new DefaultHttp2Headers();
    headers2.status(String.valueOf(status));

    Http2HeadersFrame headersFrame2 = new DefaultHttp2HeadersFrame(headers2, true);

    ctx.writeAndFlush(headersFrame2.stream(stream));

    logger.info("{} {} {} {}", headers.get("x-forwarded-for"), headers.method(), headers.path(), status);

  }

}

