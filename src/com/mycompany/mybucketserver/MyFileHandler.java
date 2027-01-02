package com.mycompany.mybucketserver;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.cookie.Cookie;
import io.netty.handler.codec.http.cookie.ServerCookieDecoder;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.util.AsciiString;

@Sharable
public class MyFileHandler extends ChannelInboundHandlerAdapter {

  private Logger logger = LoggerFactory.getLogger(MyFileHandler.class);

  private Path dataRoot;

  public MyFileHandler(Path dataRoot) {

    this.dataRoot = dataRoot;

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

    String sessionId = null;

    if (cookie != null && cookie.length() > 0) {

      String cookie2 = cookie.toString();
      List<Cookie> cookie3 = ServerCookieDecoder.STRICT.decodeAll(cookie2);

      for (Cookie tmp : cookie3) {

        if (tmp.name().equals("session_id")) {

          sessionId = tmp.value();

          break;

        }

      }

    }

    CharSequence method = requestHeaders.method();

    if (method == null || method.length() == 0) {

      handleHttpError(ctx, 400);

      return;

    }

    if (
      AsciiString.contentEquals(method, HttpMethod.POST.asciiName()) ||
      AsciiString.contentEquals(method, HttpMethod.HEAD.asciiName()) ||
      AsciiString.contentEquals(method, HttpMethod.GET.asciiName()) ||
      AsciiString.contentEquals(method, HttpMethod.PATCH.asciiName()) ||
      AsciiString.contentEquals(method, HttpMethod.DELETE.asciiName())
    ) {

    } else {

      handleHttpError(ctx, 501);

      return;

    }

    String method2 = method.toString();

    CharSequence path = requestHeaders.path();

    if (path == null || path.length() == 0) {

      handleHttpError(ctx, 400);

      return;

    }

    if (path.charAt(0) != '/') {

      handleHttpError(ctx, 403);

      return;

    }

    String path2 = path.toString();
    QueryStringDecoder path3 = QueryStringDecoder.builder().build(path2);

    String path4 = path3.path();

    Map<String, List<String>> parameters = path3.parameters();

    List<String> fileNames = parameters.get("file_name");

    String fileName = (fileNames != null && fileNames.size() > 0) ? fileNames.get(0) : null;

    List<String> fileGroups = parameters.get("file_group");

    //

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

