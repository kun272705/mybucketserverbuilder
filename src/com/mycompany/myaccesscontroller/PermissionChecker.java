package com.mycompany.myaccesscontroller;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public abstract class PermissionChecker extends ChannelInboundHandlerAdapter {

  public abstract void checkPermission(ChannelHandlerContext ctx, Object msg, String path);

}

