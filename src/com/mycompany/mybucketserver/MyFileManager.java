package com.mycompany.mybucketserver;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandler.Sharable;

@Sharable
public class MyFileManager extends ChannelDuplexHandler {

  private MyAccessController accessController = new MyAccessController();

}

