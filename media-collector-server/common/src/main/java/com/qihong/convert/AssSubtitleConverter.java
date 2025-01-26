package com.qihong.convert;

import com.qihong.model.vo.SubItemVo;
import com.qihong.utils.SubUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class AssSubtitleConverter implements SubtitlesConverter {
    @Override
    public String convert(String content, SubtitlesType targetType) {
        switch (targetType) {
            case SRT:
                return convertToSrt(content);
            case ASS:
            default:
                return content;
        }
    }

    private String convertToSrt(String content) {
        String[] split = StringUtils.split(content, "\r\n");
        int index = ArrayUtils.indexOf(split, "[Events]");
        if (index < 0) {
            System.err.println("未找到[events]");
            throw new RuntimeException("未找到[events]");
        }
        String[] subarray = ArrayUtils.subarray(split, index + 2, split.length);
        String formatLine = split[index + 1];
        int startIndex = 1;
        int endIndex = 2;
        int textIndex = 9;
        //处理format 行，获取start坐标，end坐标和text坐标
        String format = StringUtils.split(formatLine, ":")[1];
        String[] formatDataKeys = StringUtils.split(format, ",");
        int counter = 0;
        for (String formatDataKey : formatDataKeys) {
            if (StringUtils.equals("Start", formatDataKey.trim())) {
                startIndex = counter;
            }
            if (StringUtils.equals("End", formatDataKey.trim())) {
                endIndex = counter;
            }
            if (StringUtils.equals("Text", formatDataKey.trim())) {
                textIndex = counter;
            }
            counter++;
        }
        List<SubItemVo> subItemVos = new ArrayList<>();
        for (String subItem : subarray) {
            if (StringUtils.isEmpty(subItem)) {
                continue;
            }
            final String[] subDatas = StringUtils.splitByWholeSeparatorPreserveAllTokens(subItem, ",");
            final String startTime = subDatas[startIndex];
            final String endTime = subDatas[endIndex];
            String[] contents = ArrayUtils.subarray(subDatas, textIndex, subDatas.length);
            final String subText = StringUtils.join(contents);
            SubItemVo subItemVo = new SubItemVo();
            subItemVo.setStartTime(startTime);
            subItemVo.setStart(SubUtils.computeTime(startTime));
            subItemVo.setEndTime(endTime);
            subItemVo.setEnd(SubUtils.computeTime(endTime));
            subItemVo.setContent(SubUtils.getAssContent(subText));
            subItemVos.add(subItemVo);
        }
        subItemVos.sort((o1, o2) -> (int) (o1.getStart() - o2.getStart()));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < subItemVos.size(); i++) {
            sb.append(i + 1).append("\r\n");
            SubItemVo subItemVo = subItemVos.get(i);
            // 时间转换
            sb.append(subItemVo.getStartTime()).append(" --> ").append(subItemVo.getEndTime()).append("\r\n");
            sb.append(subItemVo.getContent()).append("\r\n\r\n");
        }
        return sb.toString();
    }
}
