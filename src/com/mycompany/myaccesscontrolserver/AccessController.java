package com.mycompany.myaccesscontrolserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http2.Http2FrameStream;
import io.netty.handler.codec.http2.Http2Headers;

public abstract class AccessController extends ChannelInboundHandlerAdapter {

  public abstract void controlAccess(ChannelHandlerContext ctx, Http2FrameStream stream, Http2Headers headers);

}

