package com.mycompany.mybucketserver;

import io.netty.channel.ChannelHandler.Sharable;

@Sharable
public class MyFileManager extends FileManager {

  private AccessController accessController = new MyAccessController();

}

