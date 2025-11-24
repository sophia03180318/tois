package com.jcca.congxing;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @description: application.yml配置文件中的配置项
 * @classname: BrokerConfig
 * @date: 2022/4/14 9:04
 * @author: hanwone
 * @since: 2.0.0.1
 */
@Data
@Component
public class BrokerConfig {


    // 从兴相关配置
    @Value("${congxing.port}")
    private int congPort;
    @Value("${congxing.open}")
    private int congOpen;
    @Value("${congxing.decode}")
    private String congDecode;

}
