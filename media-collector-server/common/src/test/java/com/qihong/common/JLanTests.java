//package com.qihong.common;
//
//import org.alfresco.jlan.netbios.server.NetBIOSNameServer;
//import org.alfresco.jlan.server.config.InvalidConfigurationException;
//import org.alfresco.jlan.server.core.DeviceContextException;
//import org.alfresco.jlan.smb.server.SMBServer;
//
//import java.io.IOException;
//
//public class JLanTests {
//    public static void main(String[] args) throws IOException, DeviceContextException, InvalidConfigurationException {
//        // 创建服务器配置
/// /        ServerConfiguration config = new ServerConfiguration("SMB Server");
/// /
/// /        // 创建虚拟文件系统
/// /        VirtualFileSystem virtualFileSystem = new VirtualFileSystem("VirtualFS") {
/// /            private final Map<String, byte[]> virtualFiles = new HashMap<>();
/// /
/// /            {
/// /                // 初始化虚拟文件
/// /                virtualFiles.put("/folder1/file1.txt", "Hello, this is file1!".getBytes());
/// /                virtualFiles.put("/folder2/file2.txt", "Hello, this is file2!".getBytes());
/// /            }
/// /
/// /            @Override
/// /            public DiskInterface getDiskInterface(String shareName) {
/// /                return new VirtualDiskInterface();
/// /            }
/// /
/// /            private class VirtualDiskInterface extends DiskInterface {
/// /                @Override
/// /                public DiskDeviceContext getContext() {
/// /                    return new DiskDeviceContext("VirtualFS");
/// /                }
/// /
/// /                @Override
/// /                public boolean fileExists(String fileName) {
/// /                    return virtualFiles.containsKey(fileName);
/// /                }
/// /
/// /                @Override
/// /                public FileOpenParams openFile(String fileName, int openFlags, AccessMode accessMode, FileAttribute fileAttr) throws IOException {
/// /                    if (virtualFiles.containsKey(fileName)) {
/// /                        byte[] fileData = virtualFiles.get(fileName);
/// /                        return new FileOpenParams(new ByteArrayInputStream(fileData), fileData.length);
/// /                    }
/// /                    throw new FileNotFoundException("File not found: " + fileName);
/// /                }
/// /
/// /                @Override
/// /                public void closeFile(FileOpenParams fileParams) {
/// /                    // 关闭文件时不需要特殊处理
/// /                }
/// /            }
/// /        };
/// /
/// /        // 配置共享
/// /        config.addShare(new ShareDetails("VirtualShare", virtualFileSystem));
//
//
/// /        ServerConfiguration mCfg = new ServerConfiguration("SMB Server");
//        PersistentServerConfiguration mCfg = new PersistentServerConfiguration();
//        NetBIOSNameServer netBIOSNameServer = new NetBIOSNameServer(mCfg);
//
//        mCfg.addServer(netBIOSNameServer);
//
//        // 启动 SMB 服务器
//        SMBServer smbServer = new SMBServer(mCfg);
//
//        smbServer.startServer();
//
//        System.out.println("SMB Server started. Share name: VirtualShare");
//    }
//}
