package com.qihong.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

@Slf4j
public class DataHandler {
    private int skipCount;
    private final int totalDataLength;
    private int writeLength = 0;
    private Boolean isWritten = false;
    private Boolean isError = false;
    private Boolean isFinished = false;
    private ByteArrayOutputStream os=new ByteArrayOutputStream();
    private OutputStream target;

    public DataHandler() {
        this.totalDataLength = 0;

    }

    public byte[] getBytes() {
            return os.toByteArray();

    }

    public DataHandler(OutputStream os, int startSkip, int totalDataLength) {
        this.target = os;
        this.skipCount = startSkip;
        this.totalDataLength = totalDataLength;
    }


    public Boolean isWritten() {
        return isWritten;
    }

    public Boolean getFinished() {
        return isFinished;
    }

    public Boolean isError() {
        return isError;
    }


    private void finish() throws IOException {
        this.isFinished = true;
        byte[] byteArray = os.toByteArray();
        this.target.write(byteArray);
    }

    public void handle(byte[] datas) {
        if (os == null||target==null) {
            return;
        }
        isWritten = true;
        try {
            if (isError) {
                return;
            }
            if (writeLength >= totalDataLength) {
                if (!this.isFinished) {
                    this.finish();
                }
                return;
            }
            int dataLength = datas.length;
            if (skipCount <= 0) {
                writeLength += dataLength;
                if (writeLength > totalDataLength) {
                    os.write(Arrays.copyOf(datas, dataLength - (writeLength - totalDataLength)));
                    os.flush();
                } else {
                    os.write(datas);
                    os.flush();

                }

//                    os.write(datas);
            } else if (skipCount >= dataLength) {
                skipCount -= dataLength;
            } else {
                //skipCount < dataLength
                writeLength = writeLength + (dataLength - skipCount);
                if (writeLength > totalDataLength) {
                    os.write(Arrays.copyOfRange(datas, skipCount, dataLength - (writeLength - totalDataLength)));
                    os.flush();

                } else {
                    byte[] bytes = Arrays.copyOfRange(datas, skipCount, dataLength);
                    os.write(bytes);
                    os.flush();
                }

//                    byte[] bytes = Arrays.copyOfRange(datas, skipCount, dataLength);
//                    os.write(bytes);
                skipCount = 0;
            }
        } catch (Exception e) {
            log.error("error is", e);
            isError = true;
        }
    }
}
