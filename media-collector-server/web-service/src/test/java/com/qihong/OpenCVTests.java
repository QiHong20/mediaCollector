package com.qihong;

import lombok.extern.slf4j.Slf4j;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.*;

@Slf4j
public class OpenCVTests {

    public static void main(String[] args) throws Exception {
//        convert("F:\\temp\\地狱男爵\\地狱男爵.mp4", "F:\\temp2\\1.mp4");
        convert("C:\\myfile\\temp\\赎罪.mp4", "C:\\myfile\\temp\\\\1.ts");
    }


    public static void convert(String inputFile, String outputFile) throws Exception {
//        OpenCVFrameGrabber grabber = OpenCVFrameGrabber.createDefault(inputFile);
//        OpenCVFrameGrabber grabber = OpenCVFrameGrabber.createDefault(new File(inputFile));
        FFmpegFrameGrabber grabber = FFmpegFrameGrabber.createDefault(inputFile);
        Frame captured_frame;
        FrameRecorder recorder = null;
//        grabber.setTimestamp();

        try {
            grabber.start();
            recorder = new FFmpegFrameRecorder(outputFile, grabber.getImageWidth(), grabber.getImageHeight(), grabber.getAudioChannels());
//            recorder = new OpenCVFrameRecorder(outputFile, grabber.getImageWidth(), grabber.getImageHeight());
            recorder.setVideoCodec(avcodec.AV_CODEC_ID_MPEG4);
//            recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
//            recorder.setFormat("mp4");
//            recorder.setVideoCodec(avcodec.AV_CODEC_ID_MPEG2TS);
//            recorder.setVideoCodec(avcodec.AV_CODEC_ID_MPEG2VIDEO);
//            recorder.setVideoCodec(avcodec.AV_CODEC_ID_MPEG1VIDEO);
//            recorder.setFormat("mp4");
            recorder.setFrameRate(grabber.getFrameRate());
            recorder.setSampleRate(grabber.getSampleRate());
            recorder.setVideoBitrate(grabber.getVideoBitrate());
            recorder.setAspectRatio(grabber.getAspectRatio());
            recorder.setAudioBitrate(grabber.getAudioBitrate());
            recorder.setAudioOptions(grabber.getAudioOptions());
            recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
            recorder.start();

            while (true) {
                captured_frame = grabber.grabFrame();
                log.info("{}", captured_frame.timestamp);
                if (captured_frame.timestamp >= 25066666) {
                    break;
                }
                if (captured_frame == null) {
                    System.out.println("转码完成");
                    break;
                }
                recorder.record(captured_frame);
            }

        } catch (FrameRecorder.Exception e) {
            e.printStackTrace();
        } finally {
            if (recorder != null) {
                try {
                    recorder.close();
                } catch (Exception e) {
                    System.out.println("recorder.close异常" + e);
                }
            }

            try {
                grabber.close();
            } catch (FrameGrabber.Exception e) {
                System.out.println("frameGrabber.close异常" + e);
            }
        }
    }
}
