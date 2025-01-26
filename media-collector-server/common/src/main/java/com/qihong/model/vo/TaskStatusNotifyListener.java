package com.qihong.model.vo;

enum TaskStatus {
    finish, start, progress, error
}

public interface TaskStatusNotifyListener {

    default void finish() {

    }

    default void start() {

    }

    default void progress(Double progress, String detail) {

    }

    default void error(String message) {

    }
}
