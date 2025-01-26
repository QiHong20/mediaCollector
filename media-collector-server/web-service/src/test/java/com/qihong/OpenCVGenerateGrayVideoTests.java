package com.qihong;

import com.qihong.imghandler.ImageGrayFilter;
import lombok.extern.slf4j.Slf4j;
import org.bytedeco.javacv.*;

import java.awt.image.BufferedImage;

@Slf4j
public class OpenCVGenerateGrayVideoTests {

    public static void main(String[] args) throws Exception {
//        convert("F:\\temp\\地狱男爵\\地狱男爵.mp4", "F:\\temp2\\1.mp4");
        convert("F:\\temp\\功夫\\功夫.mkv", "F:\\temp_test\\功夫.mkv");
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
//            recorder.setVideoCodec(avcodec.AV_CODEC_ID_MPEG4);
//            recorder.setFrameRate(grabber.getFrameRate());
//            recorder.setSampleRate(grabber.getSampleRate());
//            recorder.setVideoBitrate(grabber.getVideoBitrate());
//            recorder.setAspectRatio(grabber.getAspectRatio());
//            recorder.setAudioBitrate(grabber.getAudioBitrate());
//            recorder.setAudioOptions(grabber.getAudioOptions());
//            recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
//            recorder.setAudioCodec(avcodec.AV_CODEC_ID_MPEG4);
            recorder.setFormat("mp4");
            recorder.start();
            Java2DFrameConverter java2DFrameConverter = new Java2DFrameConverter();
            ImageGrayFilter imageGrayFilter = new ImageGrayFilter();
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

//                recorder.record(captured_frame);

                BufferedImage bufferedImage = java2DFrameConverter.convert(captured_frame);
                if (bufferedImage == null) continue;
                BufferedImage destImage = imageGrayFilter.filter(bufferedImage);
                Frame convert = java2DFrameConverter.convert(destImage);
//                convert.samples = captured_frame.samples;
                captured_frame.image = convert.image;
                recorder.record(captured_frame);


//                Frame frame = grabber.grabSamples();
//                if (frame != null) {
//                    recorder.record(frame);
//                }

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
