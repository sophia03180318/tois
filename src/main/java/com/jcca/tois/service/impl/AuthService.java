package com.jcca.tois.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcca.tois.common.redis.RedisService;
import com.jcca.tois.entity.CongxingLog;
import com.jcca.tois.service.CongxingLogService;
import com.jcca.tois.util.AES;
import com.jcca.tois.util.UUIDUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Resource;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 获取Token地址
 * @author: sophia
 * @create: 2025/10/17 11:48
 **/

@Slf4j
@Component
public class AuthService {
    //@Value("${asekey}")
    private String asekey = "123456ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    @Value("${plantID}")
    private String plantID = "zhonghang";

    @Value("${plantSecret}")
    private String plantSecret = "zhonghang123456!@#$%^";

    @Value("${congxingUrl}")
    private String url;

    @Resource
    private RedisService redisService;
    @Resource
    private CongxingLogService logService;

    private String redisKey = "CONGXING_AccessToken";
   // private String authUrl = url + ;

    public String getToken() {
        log.info("获取Token地址:"+url+"/query_token");
        Object o = redisService.get(redisKey);
        if (ObjectUtil.isNotNull(o)) {
            return o.toString();
        }
        CongxingLog congxingLog = new CongxingLog();
        congxingLog.setId(UUIDUtil.generate());
        congxingLog.setType("0");
        Date date = new Date();
        congxingLog.setOccurTime(date);
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(date);
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json;charset=UTF-8");

            Map<String, Object> requestMap = new HashMap<>();
            requestMap.put("PlantID", plantID);  // 根 PlantID
            requestMap.put("TimeStamp", timestamp);


            Map<String, String> dataMap = new HashMap<>();
            dataMap.put("PlantID", plantID);  // Data 里的 PlantID（运维平台组织机构代码）
            dataMap.put("PlantSecret", plantSecret);  // Data 里的 PlantSecret（运维平台的唯一识别密钥）
            //获取Data字符串
            String dataJson = objectMapper.writeValueAsString(dataMap);
            congxingLog.setOurContent(dataJson);
            String aesData = AES.encryptStr(dataJson, asekey);
            requestMap.put("Data", aesData);
            // 生成签名
            String sig = AES.generateSignature(plantID, aesData, timestamp);
            requestMap.put("Sig", sig);
            String requestBody = objectMapper.writeValueAsString(requestMap);

            // 发送POST请求
            RestTemplate restTemplate = createUnsafeRestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(
                    UriComponentsBuilder.fromHttpUrl(url+"/query_token").toUriString(),
                    HttpMethod.POST,
                    new org.springframework.http.HttpEntity<>(requestBody, headers),
                    String.class
            );

            // 解析返回的JSON，获取Token
            String responseBody = response.getBody();

            //String responseBody = "{\"Ret\":0,\"Msg\":\"请求成功\",\"Data\":\"2587376080edf54abd365d468b27556d8d3d8f8699adb49e1d35c0d3f48257dd042a583dc8e83df655dafca111dd66cda0d6f19942110e437086172c7793a6de1cb1cb69100370683d9b78eb73def35878e63f97d8e2cfa41007d2cafe572fc9c6cfc2c28fe6ce967882d9651ea87197236f2b1cf799702d12d49f390f16bc88\",\"Sig\":\"a593e99897a44e2aeb30c8ce183d45da\"}";
            JsonNode rootNode = objectMapper.readTree(responseBody);
            // 检查返回状态码（Ret=0 表示成功）
            int retCode = rootNode.path("Ret").asInt(318);
            if (retCode != 0) {
                String errorMsg = rootNode.path("Msg").asText("未携带错误信息");
                log.error("[" + timestamp + "] Token获取错误! 错误码：" + retCode + "，错误信息：" + errorMsg);
                return "";
            }
            //检查数据
            String encryptedData = rootNode.get("Data").asText();
            String decryptedJson = AES.decryptStr(encryptedData, asekey);
            congxingLog.setOtherContent(decryptedJson);
            JsonNode dataNode = objectMapper.readTree(decryptedJson);
            int succStat = dataNode.get("SuccStat").asInt(-1);
            if (succStat != 0) {
                String failReason = dataNode.get("FailReason").asText();
                log.error("[" + timestamp + "] Token获取错误2号! 错误码：" + succStat + "，错误信息：" + failReason);
                return "";
            }
            String accessToken = dataNode.get("AccessToken").asText();
            /* long tokenAvailableTime = dataNode.get("TokenAvailableTime").asLong();
           if (tokenAvailableTime <= 10) {
                tokenAvailableTime =3600;
            }*/
            redisService.set(redisKey, accessToken);
            return accessToken;
        }catch (ResourceAccessException e){
            log.error("获取Token连接超时，请检查网络");
            congxingLog.setOtherContent("获取Token连接超时，请检查网络");
            return "";
        }catch (Exception e) {
            log.error("[" + timestamp + "] 获取Token异常!", e);
            congxingLog.setOtherContent("获取Token异常!");
            return "";
        } finally {
            logService.save(congxingLog);
        }
    }


    public static RestTemplate createUnsafeRestTemplate() throws Exception {
        TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                        return new java.security.cert.X509Certificate[0];
                    }

                    public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
                    }

                    public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
                    }
                }
        };

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

        CloseableHttpClient httpClient = HttpClients.custom()
                .setSSLContext(sslContext)
                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                .build();

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        return new RestTemplate(factory);
    }
}



