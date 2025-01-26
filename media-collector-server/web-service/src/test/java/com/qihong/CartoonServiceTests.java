package com.qihong;

import com.qihong.model.entity.Cartoon;
import com.qihong.model.vo.CollectionRuleDataVO;
import com.qihong.model.vo.RuleConditionVO;
import com.qihong.model.vo.enums.RuleConditionOperatorEnum;
import com.qihong.service.CollectionsRulesServiceImpl;
import com.qihong.service.ICartoonService;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
@ActiveProfiles("qihong")
public class CartoonServiceTests {

    @Autowired
    private ICartoonService cartoonService;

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

        CollectionRuleDataVO collectionsRules = new CollectionRuleDataVO();

        RuleConditionVO ruleConditionVO = new RuleConditionVO();
        ruleConditionVO.setOperator(RuleConditionOperatorEnum.EQUAL.getOperator());
        ruleConditionVO.setField("title");
        ruleConditionVO.setValue("[QTE個人翻譯] [アヘ丸] 弩助平獣・ヒノエ[捕獲訓練] (モンスターハンターライズ) [中国翻訳]");
        collectionsRules.setCondition(ruleConditionVO);


        List<Cartoon> list = Lists.newArrayList(cartoonService.getAllById(8333), cartoonService.getAllById(8300));


        CollectionRuleDataVO collectionsRulesRoot = new CollectionRuleDataVO();
        collectionsRulesRoot.setChild(Lists.newArrayList(collectionsRules));
        collectionsRulesRoot.setOperator("and");

        List<Cartoon> checked = list.stream().filter(v -> CollectionsRulesServiceImpl.check(collectionsRulesRoot.getChild(), collectionsRulesRoot.getOperator(), v)).toList();


        System.out.println(checked.size());
        System.out.println(checked);

    }

    /**
     * 匹配漫画tag ：
     */
    @Test
    public void ruleContain() {

        CollectionRuleDataVO collectionsRules = new CollectionRuleDataVO();

        RuleConditionVO ruleConditionVO = new RuleConditionVO();
        ruleConditionVO.setOperator(RuleConditionOperatorEnum.CONTAIN.getOperator());
        ruleConditionVO.setField("tagList.![tag]");
        ruleConditionVO.setValue("身體改造");
        collectionsRules.setCondition(ruleConditionVO);


        List<Cartoon> list = Lists.newArrayList(cartoonService.getAllById(8333), cartoonService.getAllById(8300));


        CollectionRuleDataVO collectionsRulesRoot = new CollectionRuleDataVO();
        collectionsRulesRoot.setChild(Lists.newArrayList(collectionsRules));
        collectionsRulesRoot.setOperator("and");

        List<Cartoon> checked = list.stream().filter(v -> CollectionsRulesServiceImpl.check(collectionsRulesRoot.getChild(), collectionsRulesRoot.getOperator(), v)).toList();


        System.out.println(checked.size());
        System.out.println(checked);

    }



}
