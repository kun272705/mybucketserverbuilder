package com.mycompany.mybucketserver;

import java.util.Set;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.cookie.Cookie;
import io.netty.handler.codec.http.cookie.ServerCookieDecoder;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.util.AsciiString;

@Sharable
public class MyAccessController extends ChannelInboundHandlerAdapter {

  private MyPermissionVerifier permissionVerifier;

  private ChannelHandler fileManager;

  public MyAccessController(MyPermissionVerifier permissionVerifier, ChannelHandler fileManager) {

    this.permissionVerifier = permissionVerifier;

    this.fileManager = fileManager;

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {

    if (! (msg instanceof Http2HeadersFrame)) {

      ctx.fireChannelRead(msg);

      return;

    }

    Http2HeadersFrame requestHeadersFrame = (Http2HeadersFrame) msg;

    Http2Headers requestHeaders = requestHeadersFrame.headers();

    CharSequence cookie = requestHeaders.get(HttpHeaderNames.COOKIE);

    CharSequence method = requestHeaders.method();

    CharSequence path = requestHeaders.path();

    if (method == null || method.length() == 0) {

      handleHttpError(ctx, 400);

      return;

    }

    if (path == null || path.length() == 0) {

      handleHttpError(ctx, 400);

      return;

    }

    if (path.charAt(0) != '/') {

      handleHttpError(ctx, 403);

      return;

    }

    String sessionId = "";

    if (cookie != null && cookie.length() > 0) {

      String cookie2 = cookie.toString();
      Set<Cookie> cookie3 = ServerCookieDecoder.STRICT.decode(cookie2);

      for (Cookie tmp : cookie3) {

        if ("SESSION_ID" == tmp.name().toUpperCase()) {

          sessionId = tmp.value();

          break;

        }

      }

    }

    String method2 = method.toString();

    String path2 = path.toString();
    String path3 = QueryStringDecoder.decodeComponent(path2);

    boolean isPermitted = permissionVerifier.verify(sessionId, method2, path3);

    if (! isPermitted) {

      handleHttpError(ctx, 403);

      return;

    }

    ctx.pipeline().addLast(fileManager);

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

