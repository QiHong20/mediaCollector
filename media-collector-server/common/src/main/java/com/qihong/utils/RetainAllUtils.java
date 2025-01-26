package com.qihong.utils;

import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class RetainAllUtils {

    @Data
    public static class CompareOldNewList<T> {
        private List<T> needDeleteList;

        private List<T> needAddList;
        private Collection<T> retainAll;
    }

    public static <T> CompareOldNewList<T> compareForDeleteAndAdd(List<T> oldList, List<T> newList) {
        Collection<T> retainAll = CollectionUtils.retainAll(oldList, newList);

        CompareOldNewList<T> objectCompareOldNewList = new CompareOldNewList<>();
        List<T> needDeleteList = new ArrayList<>(oldList);
        needDeleteList.removeAll(retainAll);


        List<T> needAddList = new ArrayList<>(newList);
        needAddList.removeAll(retainAll);


        objectCompareOldNewList.setRetainAll(retainAll);
        objectCompareOldNewList.setNeedDeleteList(needDeleteList);
        objectCompareOldNewList.setNeedAddList(needAddList);

        return objectCompareOldNewList;

    }
}
