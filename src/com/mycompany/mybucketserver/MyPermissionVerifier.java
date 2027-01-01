package com.mycompany.mybucketserver;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyPermissionVerifier {

  private Logger logger = LoggerFactory.getLogger(MyPermissionVerifier.class);

  public MyPermissionVerifier() {

  }

  public boolean verify(String sessionId, String method, String path, String fileName, List<String> fileGroups) {

    return false;

  }

}

