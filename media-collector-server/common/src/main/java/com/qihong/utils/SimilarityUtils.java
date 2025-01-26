package com.qihong.utils;

import info.debatty.java.stringsimilarity.JaroWinkler;
import org.apache.commons.collections4.CollectionUtils;

import java.util.*;

/**
 * 相似度工具类
 */
public class SimilarityUtils {

    /**
     * 计算两个列表的相似度
     * https://blog.csdn.net/u014539465/article/details/105353638/
     */
    public static <T> double similarity(Collection<T> listA, Collection<T> listB) {
        if (CollectionUtils.isEmpty(listA) || CollectionUtils.isEmpty(listB)) {
            return 0.0D;
        }
        Set<T> all = new HashSet<>(listA);
        all.addAll(listB);

        List<Integer> aVector = all.stream().map(v -> listA.contains(v) ? 1 : 0).toList();
        List<Integer> bVector = all.stream().map(v -> listB.contains(v) ? 1 : 0).toList();


        int sum = 0;
        for (int i = 0; i < aVector.size(); i++) {
            sum += aVector.get(i) * bVector.get(i);
        }
        return sum / (getSum(aVector) * getSum(bVector));
    }

    private static double getSum(List<Integer> vector) {
        int sum = 0;
        for (Integer integer : vector) {
            sum += integer * integer;
        }
        return Math.sqrt(sum);
    }

    /**
     * 计算两个句子之间的相似度
     *
     * @param textA
     * @param textB
     * @param <T>
     * @return
     */
    public static double similarity(String textA, String textB) {
        JaroWinkler jw = new JaroWinkler();
        return jw.similarity(textA, textB);
    }



    private static List<String> toCharList(String text) {
        char[] chars = text.toCharArray();
        List<String> list = new ArrayList<>();
        for (char aChar : chars) {
            list.add(String.valueOf(aChar));
        }

        return list;
    }

    public static void main(String[] args) {
//        List<Integer> a = Lists.newArrayList(1, 2, 5);
//        List<Integer> b = Lists.newArrayList(2, 3);
//        List<Integer> c = Lists.newArrayList(1, 5);
//
//        System.out.println("" + similarity(a, b));
//        System.out.println("" + similarity(b, c));
//        System.out.println("" + similarity(a, c));


        System.out.println(similarity("My string", "My tsring"));


        System.out.println(similarity("My string", "My ntrisg"));


        JaroWinkler jw = new JaroWinkler();

        // substitution of s and t
        System.out.println(jw.similarity("奥様は元ヤリマン 第二巻", "奥様は元ヤリマン"));

        // substitution of s and n
        System.out.println(jw.similarity("奥様は元ヤリマン", "OVA義姉はヤンママ授乳中 ＃2"));
    }
}
