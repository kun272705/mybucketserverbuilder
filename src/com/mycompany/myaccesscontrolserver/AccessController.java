package com.mycompany.myaccesscontrolserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public abstract class AccessController extends ChannelInboundHandlerAdapter {

  public abstract void controlAccess(ChannelHandlerContext ctx, Object msg, String path);

}

