package com.qihong;

import com.google.common.collect.Lists;
import com.qihong.utils.JsonUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;

import java.util.List;
import java.util.Map;


@Slf4j
public class SpelTests {
    @Data
    public static class MyObject {
        private String name;
        private Integer age;
        private Integer score;

        public MyObject(String name, Integer age, Integer score) {
            this.name = name;
            this.age = age;
            this.score = score;
        }
    }

    @Data
    public static class Target {
        private Long v1;
    }
    public static void main(String[] args) {
        List<MyObject> list = Lists.newArrayList(
                new MyObject("小明", 15, 2),
                new MyObject("小黄", 16, 2),
                new MyObject("小白", 19, 3),
                new MyObject("小1", 20, 3));


        try {
            ExpressionParser parser = new SpelExpressionParser();

//            Expression expression = parser.parseExpression("{v1:^[age>15].![age * score]}");
            Expression expression = parser.parseExpression("{v1:123}");
            Map target = expression.getValue(list, Map.class);
            log.info("target:{}", JsonUtils.toJson(target));

        } finally {

        }


        try {
            ExpressionParser parser = new SpelExpressionParser();

            Expression expression = parser.parseExpression("{v1:?[age>15].![age * score].get(0)}");
            Map target = expression.getValue(list, Map.class);
            log.info("target:{}", JsonUtils.toJson(target));

        } finally {

        }


        try {
            ExpressionParser parser = new SpelExpressionParser();

            Expression expression = parser.parseExpression("?[age>15].![age * score]");
            List<String> names = expression.getValue(list, List.class);
            log.info("获取大于15岁的的年龄*分数:{}", JsonUtils.toJson(names));

        } finally {

        }


        try {
            ExpressionParser parser = new SpelExpressionParser();
            Expression expression = parser.parseExpression("![name]");
            List<String> names = expression.getValue(list, List.class);
            log.info("获取所有名字列表:{}", JsonUtils.toJson(names));
        } finally {

        }
        try {
            ExpressionParser parser = new SpelExpressionParser();

            Expression expression = parser.parseExpression("?[age>16].![name]");
            List<String> names = expression.getValue(list, List.class);
            log.info("获取大于15岁所有名字列表:{}", JsonUtils.toJson(names));

        } finally {

        }


        try {
            ExpressionParser parser = new SpelExpressionParser();

            Expression expression = parser.parseExpression("?[age>16].![name].get(0)");
            List<String> names = expression.getValue(list, List.class);
            log.info("获取大于15岁的第一个名字:{}", JsonUtils.toJson(names));

        } finally {

        }

        try {
            ExpressionParser parser = new SpelExpressionParser();

            Expression expression = parser.parseExpression("$[age>15]");
            List<MyObject> names = expression.getValue(list, List.class);
            log.info("获取大于15岁的最后一个:{}", JsonUtils.toJson(names));

        } finally {

        }

        try {
            ExpressionParser parser = new SpelExpressionParser();

            Expression expression = parser.parseExpression("$[age>15].name");
            List<String> names = expression.getValue(list, List.class);
            log.info("获取大于15岁的最后一个的名字:{}", JsonUtils.toJson(names));

        } finally {

        }


        try {
            ExpressionParser parser = new SpelExpressionParser();

            Expression expression = parser.parseExpression("($[age>15].age) * ($[age>15].score)");
            List<String> names = expression.getValue(list, List.class);
            log.info("获取大于15岁的最后一个的年龄*分数:{}", JsonUtils.toJson(names));

        } finally {

        }


    }
}
