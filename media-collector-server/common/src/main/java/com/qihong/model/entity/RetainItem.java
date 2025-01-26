package com.qihong.model.entity;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public interface RetainItem {

    Integer getRetainId();

    public static <T extends RetainItem> java.util.Collection<T> getRetainCollection(List<List<T>> collect) {

        Collection<T> target = null;

        for (List<T> collection : collect) {
            if (target == null) {
                target = collection;
            } else {
                target = CollectionUtils.retainAll(target, collection, new Equator<T>() {

                    @Override
                    public boolean equate(T o1, T o2) {
                        return Objects.equals(o1.getRetainId(), o2.getRetainId());
                    }

                    @Override
                    public int hash(T o) {
                        return 0;
                    }
                });
            }

        }
        return target;
    }
}
