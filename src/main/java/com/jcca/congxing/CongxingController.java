package com.jcca.congxing;

import cn.hutool.extra.spring.SpringUtil;
import com.jcca.congxing.udp.CongxingUDPServer;
import com.jcca.tois.controller.ToisController;
import com.jcca.tois.util.ResultVo;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import java.util.concurrent.Executor;

/**
 * @author HanHW
 * @description 通道质量监督业务
 * @className CongxingController
 * @date 2023/7/12 16:30
 * @since 2.0.5.0
 */
@Slf4j
@RestController
@Api("通信质量监督2.0接口")
@RequestMapping("/congxing")
public class CongxingController {

    @Value("${congxing.port}")
    private int congPort;

    @Value("${congxing.open}")
    private String open;

    // 自动启动通信质量监督UDP业务监听
    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void initAsync() {
        if ("1".equals(open)) {
            new Thread(() -> {
                try {
                    new CongxingUDPServer(congPort);
                } catch (Exception e) {
                    log.error("UDP 服务启动失败", e);
                }
            }).start();

        }
    }
}