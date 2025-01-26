package com.qihong.utils;

import lombok.Data;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.flac.metadatablock.MetadataBlockDataPicture;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.TagField;
import org.jaudiotagger.tag.flac.FlacTag;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AudioUtils {
    @Data
    public static class AudioTagVO {
        private List<TagField> tagList = new ArrayList<>();


        private Tag tag;

        public byte[] getImageBytes() {
            if (tag instanceof FlacTag flacTag) {
                List<MetadataBlockDataPicture> images = flacTag.getImages();
                if (images.size() > 0) {
                    return images.get(0).getImageData();
                }

//                for (MetadataBlockDataPicture image : images) {

//                    System.out.println(image.getId());
//                    IOUtils.write(image.getImageData(), new FileOutputStream("C:\\myfile\\temp_audio\\" + image.getId() + ".jpg"));
//                }

            }
            return null;
        }


    }

    public static AudioTagVO getTag(String flacFile) {

        return getTag(new File(flacFile));
    }

    public static AudioTagVO getTag(File flacFile) {
        try {
            AudioTagVO audioTagVO = new AudioTagVO();
            AudioFile audioFile = AudioFileIO.read(flacFile);
            Tag tag = audioFile.getTag();
            Iterator<TagField> fields = tag.getFields();
            for (Iterator<TagField> it = fields; it.hasNext(); ) {
                TagField tagField = it.next();
//                System.out.println(tagField.getId() + " : " + tagField);

                audioTagVO.getTagList().add(tagField);
            }
            audioTagVO.setTag(tag);

//            if (tag instanceof FlacTag flacTag) {
//                List<MetadataBlockDataPicture> images = flacTag.getImages();
//
//                for (MetadataBlockDataPicture image : images) {
//
//                    System.out.println(image.getId());
//                    IOUtils.write(image.getImageData(), new FileOutputStream("C:\\myfile\\temp_audio\\" + image.getId() + ".jpg"));
//                }
//
//            }

            System.out.println(tag);
            System.out.println(audioFile.getAudioHeader());
            return audioTagVO;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {


        getTag(new File("C:\\myfile\\temp_audio\\01. 周杰伦 - 夜曲.flac"));
        getTag(new File("C:\\myfile\\temp_audio\\周杰伦.寻找周杰伦.flac"));
    }
}
