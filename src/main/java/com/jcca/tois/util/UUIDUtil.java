package com.jcca.tois.util;

import java.util.UUID;

public class UUIDUtil {

    /**
     * 生成 32 位不带横线的 UUID
     */
    public static String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
