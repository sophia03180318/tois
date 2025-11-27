package com.jcca.tois.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcca.tois.entity.CongxingLog;
import com.jcca.tois.service.CongxingLogService;
import com.jcca.tois.util.ResultVo;
import com.jcca.tois.util.ResultVoUtil;
import com.jcca.tois.util.AES;
import com.jcca.tois.util.UUIDUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


/**
 * @description: 注册实时告警推送
 * @author: sophia
 * @create: 2025/10/17 11:48
 **/

@Slf4j
@Service
public class CallbackRegisterService {

    //@Value("${asekey}")
    private String asekey="123456ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    @Value("${plantID}")
    private String plantID="zhonghang";

    @Value("${plantSecret}")
    private String plantSecret="zhonghang123456!@#$%^";

    @Value("${congxingUrl}")
    private String url;

    @Value("${callbackUrl}")
    private String callbackUrl;

   // private String callbackUrlRegister = url + "/real_alarm_callback";
    @Resource
    private AuthService authService;
    @Resource
    private CongxingLogService logService;

    /**
     * 注册实时告警回调地址
     */
    public ResultVo registerCallbackUrl() {
        log.info("注册回调地址:"+ url + "/real_alarm_callback");
        CongxingLog congxingLog = new CongxingLog();
        congxingLog.setId(UUIDUtil.generate());
        congxingLog.setType("1");
        Date date = new Date();
        congxingLog.setOccurTime(date);
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            // 获取当前 Token（会自动调用认证接口）
            String token = authService.getToken();
            if (token == null || token.isEmpty()) {
                log.error("获取Token失败，无法调用 real_alarm_callback 接口");
                return ResultVoUtil.error("获取Token失败，无法调用 real_alarm_callback 接口");
            }


            Map<String, String> dataMap = new HashMap<>();
            dataMap.put("CallbackUrl", callbackUrl);
            dataMap.put("PlantID", plantID);
            String dataJson = objectMapper.writeValueAsString(dataMap);
            congxingLog.setOurContent(dataJson);
            String aesData = AES.encryptStr(dataJson, asekey);

            // 获取签名
            String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(date);
            String sig = AES.generateSignature(plantID, aesData, timestamp);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json;charset=UTF-8");
            headers.set("Authorization", token);

            // 构建请求体
            Map<String, Object> requestMap = new HashMap<>();
            requestMap.put("PlantID", plantID);
            requestMap.put("Data", aesData);
            requestMap.put("TimeStamp", timestamp);
            requestMap.put("Sig", sig);

            String requestBody = objectMapper.writeValueAsString(requestMap);

            // 发送POST请求
            RestTemplate restTemplate = AuthService.createUnsafeRestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(
                    UriComponentsBuilder.fromHttpUrl( url + "/real_alarm_callback").toUriString(),
                    HttpMethod.POST,
                    new org.springframework.http.HttpEntity<>(requestBody, headers),
                    String.class
            );

            // 解析响应
            String responseBody = response.getBody();
            // String responseBody="{\"Ret\":0,\"Msg\":\"请求成功\",\"Data\":\"2587376080edf54abd365d468b27556d8d3d8f8699adb49e1d35c0d3f48257dd2855ac3cf453421b63e1c62375c825511cd99e4aa31d6ee6c8366ef71a9669b77cde9e1468e8b6ae3b11eef08f6c8d345a41ce46bcc04fd0133248a7d90fdcd2f28894161359f9cd7eb926b861875420adca8484dce0a9abfa307f2faef7158ece02a52018216a7ea59b45a96e7585a9\",\"Sig\":\"240b485d0bd5d97ab96d7282412dbf72\"}";
            JsonNode rootNode = objectMapper.readTree(responseBody);

            int retCode = rootNode.path("Ret").asInt(318);
            if (retCode != 0) {
                String errorMsg = rootNode.path("Msg").asText("未携带错误信息");
                log.error("注册实时告警错误! 错误码：" + retCode + "，错误信息：" + errorMsg);
                return ResultVoUtil.error(retCode, "注册实时告警错误! 错误码：" + retCode + "，错误信息：" + errorMsg);
            }
            String encryptedData = rootNode.get("Data").asText();
            String decryptedJson = AES.decryptStr(encryptedData, asekey);
            congxingLog.setOtherContent(decryptedJson);
            JsonNode dataNode = objectMapper.readTree(decryptedJson);
            int succStat = dataNode.get("SuccStat").asInt(-1);
            if (succStat != 0) {
                String failReason = dataNode.get("FailReason").asText();
                log.error("注册实时告警2号! 错误码：" + succStat + "，错误信息：" + failReason);
                return ResultVoUtil.error("注册实时告警2号! 错误码：" + succStat + "，错误信息：" + failReason);
            }
            log.info("成功注册实时告警回调地址：" + callbackUrl);
            return ResultVoUtil.success("成功注册实时告警回调地址", callbackUrl);

        } catch (ResourceAccessException e) {
            log.error("注册实时告警回调地址连接超时: 请检查网络");
            congxingLog.setOtherContent("注册实时告警回调地址连接超时: 请检查网络");
            return ResultVoUtil.error("注册实时告警回调地址连接超时: 请检查网络");
        }catch (Exception e) {
            log.error("注册实时告警回调地址异常：", e);
            return ResultVoUtil.error("注册实时告警回调地址异常");
        } finally {
            logService.save(congxingLog);
        }
    }

}
