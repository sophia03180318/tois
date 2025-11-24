package com.jcca.tois.common.data;

import lombok.Data;

/**
 * @author HanHW
 * @description 通信质量监督数据
 * @className CongxingData
 * @date 2023/7/12 17:26
 * @since 2.0.5.0
 */
@Data
public class CongxingData {

    //告警的唯一ID
    private String id;

    //告警发生时间 yyyy-MM-dd HH:mm:ss
    private String occurTime;

    //告警来源设备
    private String assetName;

    //告警所属通道
    private String lineName;

    //告警等级
    private Integer severity;

    //告警内容
    private String descr;

    //告警恢复时间，为null是告警，不为null是告警恢复
    private String recoverTime;

    //告警所属铁路线
    private String railway;
}
