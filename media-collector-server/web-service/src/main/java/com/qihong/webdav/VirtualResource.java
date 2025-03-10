/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package com.qihong.webdav;

import com.qihong.service.ThirdFileResource;
import io.milton.http.*;
import io.milton.http.Request.Method;
import io.milton.http.http11.auth.DigestResponse;
import io.milton.resource.*;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;

/**
 *
 */
public abstract class VirtualResource implements Resource, DigestResource
        /*, MoveableResource, CopyableResource, LockableResource, */ {

    private static final Logger log = LoggerFactory.getLogger(VirtualResource.class);
    final VirtualFileSystemResourceFactory factory;
    final String host;

    protected Auth auth;

    protected ThirdFileResource thirdFileResource;

    public VirtualResource(String host,
                           VirtualFileSystemResourceFactory factory,
                           ThirdFileResource thirdFileResource) {
        this.host = host;
        this.factory = factory;
        this.thirdFileResource = thirdFileResource;
    }


    @Override
    public String getUniqueId() {
        if (StringUtils.isNotEmpty(thirdFileResource.getFilePath())) {
            return DigestUtils.md5Hex(thirdFileResource.getFilePath());
        }else{
            return DigestUtils.md5Hex(thirdFileResource.getFileSize()+"");
        }

    }

    @Override
    public String getName() {
        return thirdFileResource.getFilePath();
    }

    @Override
    public Object authenticate(String user, String password) {
        return factory.getSecurityManager().authenticate(user, password);
    }

    //
    public Object authenticate(DigestResponse digestRequest) {
        return factory.getSecurityManager().authenticate(digestRequest);
    }

    public boolean isDigestAllowed() {
        return factory.isDigestAllowed();
    }

    @Override
    public boolean authorise(Request request, Method method, Auth auth) {
        boolean b = factory.getSecurityManager().authorise(request, method, auth, this);
        if (log.isTraceEnabled()) {
            log.trace("authorise: result=" + b);
        }
        this.auth = auth;
        return b;
    }

    @Override
    public String getRealm() {
        String r = factory.getRealm(this.host);
        if (r == null) {
            throw new NullPointerException("Got null realm from: " + factory.getClass() + " for host=" + this.host);
        }
        return r;
    }

    @Override
    public Date getModifiedDate() {
        return new Date();
    }

    public Date getCreateDate() {
        return null;
    }


}
