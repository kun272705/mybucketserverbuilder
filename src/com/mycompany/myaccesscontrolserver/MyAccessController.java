package com.mycompany.myaccesscontrolserver;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;

@Sharable
public class MyAccessController extends AccessController {

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {

  }

}

