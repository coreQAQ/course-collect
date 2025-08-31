package com.core.coursecollect.common;

import java.util.regex.Pattern;

public class CommonUtils {

    // 非法字符正则表达式
    private static final String INVALID_CHARACTERS_REGEX = "[\\\\/:*?\"<>|\\n\\r]";

    public static boolean containsInvalidCharacters(String str) {
        Pattern pattern = Pattern.compile(INVALID_CHARACTERS_REGEX);
        return pattern.matcher(str).find();
    }

    /**
     * 获取与当前时间的差并转换为秒
     *
     * @param past 单位毫秒
     * @return
     */
    public static long diff(long past) {
        return System.currentTimeMillis() - past;
    }

}