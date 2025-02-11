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

import com.qihong.model.entity.Library;
import com.qihong.service.ILibraryService;
import com.qihong.service.ThirdFileResource;
import com.qihong.utils.SpringContextUtils;
import io.milton.http.*;
import io.milton.http.exceptions.NotAuthorizedException;
import io.milton.resource.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Represents a directory in a physical file system.
 */
@Slf4j
public class VirtualDirectoryResource extends VirtualResource implements CollectionResource, PropFindableResource, /*MakeCollectionableResource, PutableResource, CopyableResource, DeletableResource, MoveableResource,  LockingCollectionResource,*/ GetableResource {
    public VirtualDirectoryResource(String host, VirtualFileSystemResourceFactory factory, ThirdFileResource thirdFileResource) {
        super(host, factory, thirdFileResource);
    }

    public static VirtualDirectoryResource from(VirtualDirectoryResource virtualDirectoryResource, ThirdFileResource thirdFileResource) {
        return new VirtualDirectoryResource(virtualDirectoryResource.host, virtualDirectoryResource.factory, thirdFileResource);
    }

    public static VirtualDirectoryResource from(String host, VirtualFileSystemResourceFactory factory, ThirdFileResource thirdFileResource) {
        return new VirtualDirectoryResource(host, factory, thirdFileResource);
    }


    public static String insertSsoPrefix(String abUrl, String prefix) {
        // need to insert the ssoPrefix immediately after the host and port
        int pos = abUrl.indexOf("/", 8);
        String s = abUrl.substring(0, pos) + "/" + prefix;
        s += abUrl.substring(pos);
        return s;
    }


    @Override
    public Resource child(String name) {
        //TODO 获取当前目录下的一子文件

        return null;
    }


    @Override
    public List<? extends Resource> getChildren() {
//        ArrayList<FsResource> list = new ArrayList<>();
//        File[] files = Arrays.stream(Optional.ofNullable(this.filePath.listFiles()).orElse(new File[0]))
//                .sorted(Comparator.comparing(File::isDirectory).reversed().thenComparing(File::getName))
//                .toArray(File[]::new);
//        for (File fchild : files) {
//            FsResource res = factory.resolveFile(this.host, fchild);
//            if (res != null) {
//                list.add(res);
//            } else {
//                log.error("Couldnt resolve file {}", fchild.getAbsolutePath());
//            }
//        }
//        return list;

        List<ThirdFileResource> childList = this.thirdFileResource.getChildList();


        return childList.stream().map(v -> v.getIsDirectory() ? VirtualDirectoryResource.from(this, v) : VirtualFileResource.from(this, v)).toList();


    }

    /**
     * Will redirect if a default page has been specified on the factory
     *
     * @param request
     * @return
     */
    @Override
    public String checkRedirect(Request request) {
//        if (factory.getDefaultPage() != null) {
//            final boolean hasSlash = request.getAbsoluteUrl().endsWith("/");
//            return (hasSlash ? request.getAbsoluteUrl() : request.getAbsoluteUrl() + "/") + factory.getDefaultPage();
//        } else {
//            return null;
//        }
//
        return null;
    }


    /**
     * Will generate a listing of the contents of this directory, unless the
     * factory's allowDirectoryBrowsing has been set to false.
     * <p>
     * If so it will just output a message saying that access has been disabled.
     *
     * @param out
     * @param range
     * @param params
     * @param contentType
     * @throws IOException
     * @throws NotAuthorizedException
     */
    @Override
    public void sendContent(OutputStream out, Range range, Map<String, String> params, String contentType) throws IOException, NotAuthorizedException {
        //String uri = "/" + factory.getContextPath() + subpath;
        XmlWriter w = new XmlWriter(out, StandardCharsets.UTF_8);
        w.open("html");
        w.open("head");
        w.writeText(""
                + "<script type=\"text/javascript\" language=\"javascript1.1\">\n"
                + "    var fNewDoc = false;\n"
                + "  </script>\n"
                + "  <script LANGUAGE=\"VBSCRIPT\">\n"
                + "    On Error Resume Next\n"
                + "    Set EditDocumentButton = CreateObject(\"SharePoint.OpenDocuments.3\")\n"
                + "    fNewDoc = IsObject(EditDocumentButton)\n"
                + "  </script>\n"
                + "  <script type=\"text/javascript\" language=\"javascript1.1\">\n"
                + "    var L_EditDocumentError_Text = \"The edit feature requires a SharePoint-compatible application and Microsoft Internet Explorer 4.0 or greater.\";\n"
                + "    var L_EditDocumentRuntimeError_Text = \"Sorry, couldnt open the document.\";\n"
                + "    function editDocument(strDocument) {\n"
                + "      strDocument = 'http://192.168.1.2:8080' + strDocument; "
                + "      if (fNewDoc) {\n"
                + "        if (!EditDocumentButton.EditDocument(strDocument)) {\n"
                + "          alert(L_EditDocumentRuntimeError_Text + ' - ' + strDocument); \n"
                + "        }\n"
                + "      } else { \n"
                + "        alert(L_EditDocumentError_Text + ' - ' + strDocument); \n"
                + "      }\n"
                + "    }\n"
                + "  </script>\n");


        w.close("head");
        w.open("body");
        w.begin("h1").open().writeText(this.getName()).close();
        w.open("table");
        for (Resource r : Optional.ofNullable(getChildren()).orElse(List.of())) {
            w.open("tr");

            w.open("td");
//            String path = buildHref(getFile().getCanonicalPath().substring(factory.getRoot().getCanonicalPath().length()).replace('\\', '/'), r.getName());
            String path = "/webdav"+this.thirdFileResource.getFilePath()  +(StringUtils.equals(this.thirdFileResource.getFilePath() ,"/")?"":"/")+ r.getName();

//            String path = "";
            w.begin("a").writeAtt("href", path).open().writeText(r.getName()).close();

            w.begin("a").writeAtt("href", "#").writeAtt("onclick", "editDocument('" + path + "')").open().writeText("(edit with office)").close();

            w.close("td");

            w.begin("td").open().writeText(r.getModifiedDate() + "").close();
            w.close("tr");
        }
        w.close("table");
        w.close("body");
        w.close("html");
        w.flush();
    }

    @Override
    public Long getMaxAgeSeconds(Auth auth) {
        return null;
    }

    @Override
    public String getContentType(String accepts) {
        return "text/html;charset=utf-8";
    }

    @Override
    public Long getContentLength() {
        return null;
    }

    private String buildHref(String uri, String name) {
        String abUrl = uri;

        if (!abUrl.endsWith("/")) {
            abUrl += "/";
        }
        if (ssoPrefix == null) {
            return abUrl + name;
        } else {
            // This is to match up with the prefix set on SimpleSSOSessionProvider in MyCompanyDavServlet
            String s = insertSsoPrefix(abUrl, ssoPrefix);
            return s += name;
        }
    }
}







