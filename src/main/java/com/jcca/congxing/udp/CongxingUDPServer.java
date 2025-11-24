package com.jcca.congxing.udp;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author HanHW
 * @description 通信质量监督UDP客户端
 * @className CongxingUDPServer
 * @date 2023/7/12 16:31
 * @since 2.0.5.0
 */
public class CongxingUDPServer {

    private Logger logger = LoggerFactory.getLogger(getClass());

    private int port;

    private Bootstrap bootstrap;

    public CongxingUDPServer(int port) {
        this.port = port;
        init();
        logger.info("启动通信质量监督UDP服务成功", "监听端口：" + port);
    }

    private void init() {
        EventLoopGroup boss = new NioEventLoopGroup();
        bootstrap = new Bootstrap();
        bootstrap.group(boss)
                .option(ChannelOption.SO_BROADCAST, true)
                .channel(NioDatagramChannel.class)
                .handler(new CongxingUDPHandler())
        ;

        try {
            bootstrap.bind(port).sync();
        } catch (Exception e) {
            logger.error("通信质量监督UDP服务端启动异常", "监听端口：" + port);
        }

    }
}
