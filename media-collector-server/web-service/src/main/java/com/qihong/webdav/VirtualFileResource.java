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
import io.milton.common.ContentTypeUtils;
import io.milton.common.RangeUtils;
import io.milton.common.ReadingException;
import io.milton.common.WritingException;
import io.milton.http.Auth;
import io.milton.http.PropertyManager;
import io.milton.http.Range;
import io.milton.http.Request;
import io.milton.http.exceptions.BadRequestException;
import io.milton.http.exceptions.ConflictException;
import io.milton.http.exceptions.NotAuthorizedException;
import io.milton.http.exceptions.NotFoundException;
import io.milton.http.fs.FileContentService;
import io.milton.http.fs.FileSystemResourceFactory;
import io.milton.http.fs.FsResource;
import io.milton.property.PropertySource;
import io.milton.resource.*;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.namespace.QName;
import java.io.*;
import java.util.List;
import java.util.Map;

/**
 *
 */
public class VirtualFileResource extends VirtualResource implements PropFindableResource,/*CopyableResource, DeletableResource,*/ GetableResource/*, MoveableResource, , ReplaceableResource*/, MultiNamespaceCustomPropertyResource {

    private static final Logger log = LoggerFactory.getLogger(VirtualFileResource.class);

    public VirtualFileResource(String host, VirtualFileSystemResourceFactory factory, ThirdFileResource thirdFileResource) {
        super(host, factory, thirdFileResource);
    }

    public static VirtualFileResource from(VirtualResource virtualDirectoryResource, ThirdFileResource v) {
        return new VirtualFileResource(virtualDirectoryResource.host, virtualDirectoryResource.factory, v);
    }


    @Override
    public Long getContentLength() {
        return this.thirdFileResource.getFileSize();
    }

    @Override
    public String getContentType(String preferredList) {
        String mime = ContentTypeUtils.findContentTypes(this.thirdFileResource.getFilePath());
        String s = ContentTypeUtils.findAcceptableContentType(mime, preferredList);
        if (log.isTraceEnabled()) {
            log.trace("getContentType: preferred: {} mime: {} selected: {}", preferredList, mime, s);
        }
        return s;
    }

    @Override
    public String checkRedirect(Request arg0) {
        return null;
    }

    @Override
    public void sendContent(OutputStream out, Range range, Map<String, String> params, String contentType) throws IOException, NotFoundException {
        InputStream in = null;
        try {
            in = this.thirdFileResource.getInputStream();

            if (range != null) {
                log.info("sendContent: ranged content: {}", this.thirdFileResource.getFilePath());
                RangeUtils.writeRange(in, range, out);
            } else {
                log.info("sendContent: send whole file {}", this.thirdFileResource.getFilePath());
                IOUtils.copy(in, out);
            }
            out.flush();
        } catch (FileNotFoundException e) {
            throw new NotFoundException("Couldnt locate content");
        } catch (ReadingException | WritingException e) {
            throw new IOException(e);
        } finally {
            IOUtils.closeQuietly(in);
        }
    }

    /**
     * @{@inheritDoc}
     */
    @Override
    public Long getMaxAgeSeconds(Auth auth) {
        return 60L;
    }

    @Override
    public Object getProperty(QName name) {
//        final PropertyManager propertyManager = factory.getPropertyManager();
//        if (propertyManager != null) {
//            return propertyManager.getProperty(name, this);
//        }
        return null;
    }

    @Override
    public void setProperty(QName name, Object value) throws PropertySource.PropertySetException, NotAuthorizedException {
//        final PropertyManager propertyManager = factory.getPropertyManager();
//        if (propertyManager != null) {
//            propertyManager.setProperty(name, value, this);
//            factory.getWsManager().ifPresent(wsManager -> wsManager.notifyUpdated(factory.toResourcePath(file)));
//        }
    }

    @Override
    public PropertySource.PropertyMetaData getPropertyMetaData(QName name) {
//        final PropertyManager propertyManager = factory.getPropertyManager();
//        if (propertyManager != null) {
//            return propertyManager.getPropertyMetaData(name, this);
//        }
        return null;
    }

    @Override
    public List<QName> getAllPropertyNames() {
//        final PropertyManager propertyManager = factory.getPropertyManager();
//        if (propertyManager != null) {
//            return propertyManager.getAllPropertyNames(this);
//        }
        return null;
    }

}
