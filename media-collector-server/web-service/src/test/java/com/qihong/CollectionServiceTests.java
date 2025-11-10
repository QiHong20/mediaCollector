package com.qihong;

import com.qihong.model.entity.Collections;
import com.qihong.model.vo.CollectionAddRequestVO;
import com.qihong.service.ICollectionsService;
import com.qihong.utils.DateUtils;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = Application.class)
@Slf4j
@ActiveProfiles("qihong")
public class CollectionServiceTests {

    @Autowired
    private ICollectionsService collectionsService;

//    @Test
//    public void filePath() throws InterruptedException {
//        List<Cartoon> list = cartoonService.list(new QueryWrapper<Cartoon>().isNotNull("file_path").isNull("parent_file_path"));
//        for (Cartoon cartoon : list) {
//            File file = new File(cartoon.getFilePath());
//            cartoon.setParentFilePath(file.getParentFile().getAbsolutePath());
//            cartoonService.updateById(cartoon);
//        }
//    }


    /**
     * 匹配漫画title：title
     */
    @Test
    public void ruleEqual() {
        Date date = DateUtils.parse("2000-03-15 00:00:00");
        while (true) {
            date = DateUtils.plusMonths(date, 1);
            Date startDay = DateUtils.firstDayOfMonth(date);
            Date endDay = DateUtils.lastDayOfMonth(date);
            String dateF = DateUtils.format(startDay, "yyyy-MM-dd") + "||||" + DateUtils.format(endDay, "yyyy-MM-dd");
            String s = "{\"libraryId\":14,\"id\":null,\"name\":\"" + DateUtils.format(date, "yyyy年MM月合集") + "\",\"isAutoCollect\":null,\"rule\":{\"type\":1,\"operator\":\"and\",\"child\":[{\"type\":2,\"condition\":{\"field\":\"premiered\",\"operator\":\"between\",\"value\":\"" + dateF + "\",\"showValue\":[\"2023-12-01\",\"2023-12-31\"]},\"operator\":\"and\",\"child\":[]}],\"condition\":{\"field\":null,\"value\":null,\"showValue\":null,\"operator\":null,\"queryUrl\":null,\"queryKey\":null}}}";
            CollectionAddRequestVO parse = JsonUtils.parse(s, CollectionAddRequestVO.class);
            Collections byNameAndLibraryId = collectionsService.getByNameAndLibraryId(parse.getName(), parse.getLibraryId());
            if (byNameAndLibraryId != null) {
                continue;
            }

            collectionsService.add(parse);
            if (date.after(new Date())) {
                return;
            }
        }


    }
    /**
     * 匹配漫画title：title
     */
    @Test
    public void runall() {
        collectionsService.autoRuleRunAll();
    }


}
