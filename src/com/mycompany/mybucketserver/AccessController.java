package com.mycompany.mybucketserver;

import io.netty.handler.codec.http2.Http2Headers;

public interface AccessController {

  boolean verify(Http2Headers headers) throws Exception;

}

