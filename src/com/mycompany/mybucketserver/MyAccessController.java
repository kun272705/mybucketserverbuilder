package com.mycompany.mybucketserver;

import io.netty.handler.codec.http2.Http2Headers;

public class MyAccessController implements AccessController {

  public boolean verify(Http2Headers headers) throws Exception {

    return false;

  }

}

