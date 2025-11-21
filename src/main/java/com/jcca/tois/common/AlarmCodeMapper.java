package com.jcca.tois.common;

import java.util.HashMap;
import java.util.Map;

/**
 * @description: 告警类型映射类
 * @author: sophia
 * @create: 2025/10/20 13:42
 **/
public class AlarmCodeMapper {
    private static final Map<Integer, String> ALARM_CODE_MAP = new HashMap<>();

    static {
        ALARM_CODE_MAP.put(1001, "通道中断");
        ALARM_CODE_MAP.put(1003, "通道误码");
        ALARM_CODE_MAP.put(1005, "光功率低");
        ALARM_CODE_MAP.put(1006, "光功率高");
        ALARM_CODE_MAP.put(1007, "流量偏大");
        ALARM_CODE_MAP.put(1008, "流量为零");
        ALARM_CODE_MAP.put(1009, "信号强度低");
        ALARM_CODE_MAP.put(1010, "信号强度高");
        ALARM_CODE_MAP.put(1011, "通道中断");
        ALARM_CODE_MAP.put(1012, "通道中断");
        ALARM_CODE_MAP.put(2001, "CPU偏大");
        ALARM_CODE_MAP.put(2002, "内存偏大");
        ALARM_CODE_MAP.put(2003, "邻居信息变化");
        ALARM_CODE_MAP.put(2004, "接口down变up");
        ALARM_CODE_MAP.put(2005, "接口新增");
        ALARM_CODE_MAP.put(2007, "接口down");
        ALARM_CODE_MAP.put(2008, "接口流量大");
        ALARM_CODE_MAP.put(200, "接口误码");


    }

    public static String getTitleByCode(Integer code) {
        return ALARM_CODE_MAP.getOrDefault(code, "未知告警类型");
    }
}