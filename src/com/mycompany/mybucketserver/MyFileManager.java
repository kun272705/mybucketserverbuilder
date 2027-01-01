package com.mycompany.mybucketserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.util.AsciiString;

@Sharable
public class MyFileManager extends ChannelInboundHandlerAdapter {

  private Logger logger = LoggerFactory.getLogger(MyFileManager.class);

  private Path dataRoot;

  public MyFileManager(Path dataRoot) {

    this.dataRoot = dataRoot;

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {

    ctx.fireChannelRead(msg);

  }

  @Override
  public void channelReadComplete(ChannelHandlerContext ctx) {

    ctx.flush();

    ctx.fireChannelReadComplete();

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

    ctx.close();

    ctx.fireExceptionCaught(cause);

  }

  public void handleHttpError(ChannelHandlerContext ctx, int statusCode) {

    AsciiString statusCode2 = HttpResponseStatus.valueOf(statusCode).codeAsText();

    Http2Headers responseHeaders = new DefaultHttp2Headers().status(statusCode2);

    Http2HeadersFrame responseHeadersFrame = new DefaultHttp2HeadersFrame(responseHeaders, true);

    ctx.write(responseHeadersFrame);

  }

}

