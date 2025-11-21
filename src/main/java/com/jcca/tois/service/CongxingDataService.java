package com.jcca.tois.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.jcca.tois.entity.CongxingData;

/**
 * @description: 处理
 * @author: sophia
 * @create: 2025/10/17 17:04
 **/
public interface CongxingDataService extends IService<CongxingData> {

    void addAlarm(CongxingData alarmData);


}