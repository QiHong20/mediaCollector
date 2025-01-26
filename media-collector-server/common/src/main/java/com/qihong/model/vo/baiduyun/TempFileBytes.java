package com.qihong.model.vo.baiduyun;

import com.qihong.model.vo.SkipFileInputStream;
import com.qihong.utils.FileUtils;
import com.qihong.utils.UuidUtils;
import lombok.Data;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

@Data
public class TempFileBytes {
    private final File file;

    private long skip = 0;
    private long dataLength = 0;

    private final Boolean isTemp;

    public void finish() {
        if (isTemp) {
            this.file.delete();
        }
    }

    public TempFileBytes(File file) {
        this.file = file;
        this.isTemp = false;
    }

    public TempFileBytes() {
        this.file = FileUtils.createTempFile(UuidUtils.getStringUuid(), ".baiduTempFile");
        this.isTemp = true;
        this.file.deleteOnExit();
    }

    public byte[] getBytes() {
        return FileUtils.toBytes(file);
    }

    public void write(byte[] bytes) {
        try (FileOutputStream os = new FileOutputStream(file, true)) {
            os.write(bytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public InputStream getInputStream() {
        try {
            return new SkipFileInputStream(file, skip, dataLength, this);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public long getSize() {
        return file.length();
    }

    public String getFileName() {
        return file.getName();
    }

    public boolean exists() {
        return file.exists();
    }
}
