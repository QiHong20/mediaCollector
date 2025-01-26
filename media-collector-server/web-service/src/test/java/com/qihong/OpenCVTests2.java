package com.qihong;

import lombok.extern.slf4j.Slf4j;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameRecorder;

@Slf4j
public class OpenCVTests2 {

    public static void main(String[] args) throws Exception {
//        convert("F:\\temp\\地狱男爵\\地狱男爵.mp4", "F:\\temp2\\1.mp4");
        convert("F:\\temp\\功夫\\功夫.mkv", "F:\\temp\\功夫\\功夫.flv");


    }


    public static void convert(String inputFile, String outputFile) throws Exception {
        FFmpegFrameGrabber grabber = FFmpegFrameGrabber.createDefault(inputFile);
//        grabber.setOption("rtsp_transport", rtspTransportType);
        grabber.start();

        FrameRecorder recorder = new FFmpegFrameRecorder(outputFile, grabber.getImageWidth(), grabber.getImageHeight(), grabber.getAudioChannels());
        //avcodec.AV_CODEC_ID_H264  //AV_CODEC_ID_MPEG4
        recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
        recorder.setFormat("flv");
        recorder.setFrameRate(grabber.getFrameRate());
        recorder.setSampleRate(grabber.getSampleRate());
        recorder.setVideoBitrate(grabber.getVideoBitrate());
        recorder.setAspectRatio(grabber.getAspectRatio());
        recorder.setAudioBitrate(grabber.getAudioBitrate());
        recorder.setAudioOptions(grabber.getAudioOptions());
        recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
        Frame frame;
        recorder.start();
        while ((frame = grabber.grabFrame()) != null) {
            recorder.setTimestamp(grabber.getTimestamp());
            recorder.record(frame);
        }

    }
}
