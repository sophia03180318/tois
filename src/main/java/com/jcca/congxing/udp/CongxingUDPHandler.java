package com.jcca.congxing.udp;

import com.alibaba.fastjson.JSON;
import com.jcca.congxing.BrokerConfig;
import com.jcca.congxing.SpringUtil;
import com.jcca.congxing.data.CongxingData;
import com.jcca.tois.common.ItsmQueueReq;
import com.jcca.tois.common.redis.RedisService;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.socket.DatagramPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.nio.charset.Charset;
import java.util.Objects;

/**
 * @author HanHW
 * @description 通信质量监督消息处理类
 * @className CongxingUDPHandler
 * @date 2023/7/12 16:44
 * @since 2.0.5.0
 */
public class CongxingUDPHandler extends SimpleChannelInboundHandler<DatagramPacket> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    private RedisService redisService = SpringUtil.getBean(RedisService.class);

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket msg) throws Exception {
        BrokerConfig brokerConfig = SpringUtil.getBean(BrokerConfig.class);
        String content = msg.content().toString(Charset.forName(brokerConfig.getCongDecode()));
        this.handlBiz(content);
    }

    // 业务处理
    private void handlBiz(String content) {

        CongxingData congxingData = JSON.toJavaObject(JSON.parseObject(content), CongxingData.class);
        String cxAlarmId = congxingData.getId();
        String recoverTime = congxingData.getRecoverTime();
        String occurTime = congxingData.getOccurTime();

        Object o = redisService.get(cxAlarmId);
        if (StringUtils.isEmpty(recoverTime) && Objects.nonNull(o)) {
            logger.warn("未恢复告警不再重复推送", "通信质量监督告警ID：" + cxAlarmId);
            return;
        }
        if (!StringUtils.isEmpty(recoverTime) && Objects.isNull(o)) {
            logger.warn("收到告警恢复消息却无告警信息不向ITSM推送", "通信质量监督告警ID：" + cxAlarmId);
            return;
        }

        redisService.set(cxAlarmId, occurTime);

        ItsmQueueReq req = new ItsmQueueReq();
        req.setAssetId("20230713151515123"); // 虚拟资产固定ID，用于接收告警
        req.setAlarmType(2);
        req.setCascoAlarmType(70);
        req.setCollectValue("业务告警：" + content + "-通信质量异常");// 全部原始信息
        req.setOccurTime(occurTime);
        String alarmContent = "通信质量监督：" + congxingData.getRailway() + " " + congxingData.getLineName()
                + " 于 " + occurTime + " " + congxingData.getDescr() + "，告警级别：" + congxingData.getSeverity();
        req.setAlarmContent(alarmContent);
        req.setBaseValue(congxingData.getSeverity() + ""); // 原始告警级别
        req.setIdStr(cxAlarmId);
        req.setAlarmState(0);
        if (!StringUtils.isEmpty(recoverTime)) {
            req.setAlarmState(1);
            req.setCollectValue("业务告警：" + content + "-通信质量正常");
            redisService.remove(cxAlarmId);
        }

        redisService.convertAndSend("_broker_alarm_queue", JSON.toJSONString(req));
        logger.info("向ITSM推送从兴通信质量监督告警信息：", JSON.toJSONString(req));
    }
}
