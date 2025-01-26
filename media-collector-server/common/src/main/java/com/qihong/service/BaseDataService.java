package com.qihong.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qihong.model.vo.SelectItem;
import com.qihong.utils.JsonUtils;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BaseDataService {
    private static List<ISO639_2> iso639_2List;

    @Data
    public static class ISO639_2 implements Serializable, SelectItem<String> {
        private String iso639_2;
        private String iso639_1;

        private String sil14;

        private String englishName;

        private String chineseName;

        @Override
        public String getItemLabel() {
            return chineseName;
        }

        @Override
        public String getItemId() {
            return iso639_2;
        }
    }


    @PostConstruct
    public void init() throws IOException {
        ClassPathResource classPathResource = new ClassPathResource("639-2.json");
        try (InputStream inputStream = classPathResource.getInputStream()) {
            String optionsJson = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
            List<List<String>> parse = JsonUtils.parse(optionsJson, new TypeReference<List<List<String>>>() {
            });
            iso639_2List = parse.stream().map(v -> {
                ISO639_2 iso6392 = new ISO639_2();
                iso6392.setIso639_2(v.get(0));
                iso6392.setIso639_1(v.get(1));
                iso6392.setSil14(v.get(2));
                iso6392.setEnglishName(v.get(3));
                iso6392.setChineseName(v.get(4));
                return iso6392;
            }).collect(Collectors.toList());
        }

//        log.debug("初始化639-2：{}", JsonUtils.toJsonPretty(iso639_2List));
    }

    public static Collection<ISO639_2> getList() {

        return Collections.unmodifiableCollection(iso639_2List);
    }


    public static String getChinese(String language) {
        for (ISO639_2 iso6392 : iso639_2List) {
            if (StringUtils.equalsIgnoreCase(iso6392.getIso639_2(), language)) {
                return iso6392.getChineseName();
            }
        }
        for (ISO639_2 iso6392 : iso639_2List) {
            if (StringUtils.equalsIgnoreCase(iso6392.getIso639_1(), language)) {
                return iso6392.getChineseName();
            }
        }
        for (ISO639_2 iso6392 : iso639_2List) {
            if (StringUtils.equalsIgnoreCase(iso6392.getSil14(), language)) {
                return iso6392.getChineseName();
            }
        }
        return language;
    }
}
