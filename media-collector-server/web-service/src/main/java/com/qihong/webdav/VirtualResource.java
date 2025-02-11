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
import io.milton.resource.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;

/**
 *
 */
public abstract class VirtualResource implements Resource
        /*, MoveableResource, CopyableResource, LockableResource, DigestResource*/ {

    private static final Logger log = LoggerFactory.getLogger(VirtualResource.class);
    final VirtualFileSystemResourceFactory factory;
    final String host;
    String ssoPrefix;

    protected ThirdFileResource thirdFileResource;
//    protected abstract void doCopy(File dest) throws NotAuthorizedException;

    public VirtualResource(String host, VirtualFileSystemResourceFactory factory, ThirdFileResource thirdFileResource) {
        this.host = host;
        this.factory = factory;

        this.thirdFileResource = thirdFileResource;
    }


    @Override
    public String getUniqueId() {
        return thirdFileResource.getFilePath();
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
//    public Object authenticate(DigestResponse digestRequest) {
//        return factory.getSecurityManager().authenticate(digestRequest);
//    }

//    public boolean isDigestAllowed() {
//        return factory.isDigestAllowed();
//    }

    @Override
    public boolean authorise(Request request, Method method, Auth auth) {
        boolean b = factory.getSecurityManager().authorise(request, method, auth, this);
        if (log.isTraceEnabled()) {
            log.trace("authorise: result=" + b);
        }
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

    public int compareTo(Resource o) {
        return this.getName().compareTo(o.getName());
    }


//    public LockResult lock(LockTimeout timeout, LockInfo lockInfo) throws NotAuthorizedException {
//        final LockResult lockResult = factory.getLockManager().lock(timeout, lockInfo, this);
//        factory.getWsManager().ifPresent(wsManager -> wsManager.notifyLocked(factory.toResourcePath(filePath)));
//        return lockResult;
//    }
//
//    public LockResult refreshLock(String token, LockTimeout timeout) throws NotAuthorizedException {
//        final LockResult lockResult = factory.getLockManager().refresh(token, timeout, this);
//        factory.getWsManager().ifPresent(wsManager -> wsManager.notifyLocked(factory.toResourcePath(filePath)));
//        return lockResult;
//    }
//
//    public void unlock(String tokenId) throws NotAuthorizedException {
//        factory.getLockManager().unlock(tokenId, this);
//        factory.getWsManager().ifPresent(wsManager -> wsManager.notifyUnlocked(factory.toResourcePath(filePath)));
//    }

//    public LockToken getCurrentLock() {
//        if (factory.getLockManager() != null) {
//            return factory.getLockManager().getCurrentToken(this);
//        } else {
//            log.warn("getCurrentLock called, but no lock manager: file: " + filePath.getAbsolutePath());
//            return null;
//        }
//    }
}
