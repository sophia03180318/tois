package com.jcca.tois.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jcca.tois.dao.CongxingDataMapper;
import com.jcca.tois.common.ItsmQueueReq;
import com.jcca.tois.common.redis.RedisService;
import com.jcca.tois.entity.CongxingData;
import com.jcca.tois.service.CongxingDataService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @description:
 * @author: sophia
 * @create: 2025/10/17 17:06
 **/
@Service
public class CongxingDataServiceImpl extends ServiceImpl<CongxingDataMapper, CongxingData> implements CongxingDataService {

    @Resource
    private RedisService redisService;
    String BROKER_QUEUE_KEY = "_broker_alarm_queue";
    int CONGXING = 70; // 通信质量

    @Override
    public void addAlarm(CongxingData alarmData) {
        try {
            this.saveOrUpdate(alarmData);
            ItsmQueueReq itsmReq = prepareAndSaveAlarm(alarmData);
            redisService.convertAndSend(BROKER_QUEUE_KEY, JSONUtil.toJsonStr(itsmReq));
            log.debug("告警同步成功");
        }catch (Exception e){
            log.error("告警同步失败:"+e);
        }

    }


    private ItsmQueueReq prepareAndSaveAlarm(CongxingData alarmData) {
        ItsmQueueReq itsmReq = new ItsmQueueReq();
        itsmReq.setCascoAlarmType(CONGXING);
        if (ObjectUtil.isNotNull(alarmData.getRecoverTime())) {
            itsmReq.setAlarmState(1);
        } else {
            itsmReq.setAlarmState(0);
        }
        itsmReq.setAlarmContent(alarmData.getSourceObject() + "[" + alarmData.getSourceIp() + "] " + alarmData.getAlarmDescription());
        itsmReq.setAlarmTime(alarmData.getOccurTime());
        itsmReq.setEventId(alarmData.getEventId());
        itsmReq.setAlarmType(alarmData.getAlarmCode());
        itsmReq.setSourceObject(alarmData.getSourceObject());
        itsmReq.setSourceIp(alarmData.getSourceIp());
        return itsmReq;
    }
}