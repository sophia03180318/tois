package com.jcca.tois.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcca.tois.entity.CongxingLog;
import com.jcca.tois.service.CongxingLogService;
import com.jcca.tois.util.ResultVo;
import com.jcca.tois.util.ResultVoUtil;
import com.jcca.tois.entity.CongxingData;
import com.jcca.tois.service.CongxingDataService;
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
 * @description: 同步所有实时告警
 * @author: sophia
 * @create: 2025/10/17 14:36
 **/

@Slf4j
@Service
public class FullAlarmService {
    //@Value("${asekey}")
    private String asekey = "123456ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    @Value("${plantID}")
    private String plantID = "zhonghang";

    @Value("${plantSecret}")
    private String plantSecret = "zhonghang123456!@#$%^";

    @Value("${congxingUrl}")
    private String url;

    @Resource
    private AuthService authService;
    @Resource
    private CongxingDataService congxingDataService;
    @Resource
    private CongxingLogService logService;

    //private String fullAlarm = url + "/full_alarm";

    /**
     * 调用通督平台接口，获取全部实时告警
     */
    public ResultVo getAllAlarms() {
        log.info("同步全量告警:" + url + "/full_alarm");
        CongxingLog congxingLog = new CongxingLog();
        congxingLog.setId(UUIDUtil.generate());
        congxingLog.setType("2");
        Date date = new Date();
        congxingLog.setOccurTime(date);
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(date);
        try {
            ObjectMapper mapper = new ObjectMapper();
            // 获取Token
            String token = authService.getToken();
            if (token == null || token.isEmpty()) {
                return ResultVoUtil.error("[" + timestamp + "] 获取Token失败，无法调用 full_alarm 接口");
            }

            // 获取签名
            String aesData = AES.encryptStr("", asekey);
            String sig = AES.generateSignature(plantID, aesData, timestamp);


            Map<String, Object> reqMap = new HashMap<>();
            reqMap.put("PlantID", plantID);
            reqMap.put("Data", aesData);
            reqMap.put("TimeStamp", timestamp);
            reqMap.put("Sig", sig);

            String body = mapper.writeValueAsString(reqMap);

            // 5. 构造请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json;charset=UTF-8");
            headers.set("Authorization", token);

            // 6. 发送请求
            RestTemplate restTemplate = AuthService.createUnsafeRestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(
                    UriComponentsBuilder.fromHttpUrl(url + "/full_alarm").toUriString(),
                    HttpMethod.POST,
                    new org.springframework.http.HttpEntity<>(body, headers),
                    String.class
            );

            String responseBody = response.getBody();

            //String responseBody = "{\"Ret\":0,\"Msg\":\"请求成功\",\"Data\":\"8b035bee60d6da426c3ff458cd48567eb681c1878bd23fb2962d8a888ffd236c102cb7dc76fc1543069b46f545324f0c5bf781a3114a2a9884d83f98175f3b185cbfc4e8469e1392e9df3f99d5ad4174b80bada095bc43c05db9447b4a3e2e863a4fe50f768f9a765b3e642f1d884cb03b7a187be2322b589f63dc2e407e7c92160932ee99740049b6f4503d553c89ff1510c8caaf0aed612b47a2fc5ab92cbbfea79e6b4d8453fa5fad0c7b2fb40386c16be58707a2c40b78f21eacd46f484985b9d2185d8bc72c27adbb017b6c505aeda872c76c92c48bcbb4a0cf818c4654853e3c5d9a552b9646ebb5d4219989c7739e0b78f4065063ad4db746cff65cb94be1e9ea48e016ffbbee25649ba672189e57d11c90bd10b421f3fa041152e8f436a04031772712197e32c9913d48b321110a60cf22f6fe68c19ecfe1ac7f3d5e073c2614690e4143a25e2a7b24bd3629bd94e1fd6ed85980dcddb03c99dbfd36b991639d029a3d5d8997794915cd5668e00aa13f6b64dfc0b69c1edd4ebae53e3e4fb62d3e132601ade03af94eadede49ead8259cdbce0fe077470f81be176bafeec0c7f3afc63f8c6a8d993c9c246b27094f606dc11e0d48337c8c253b4b069dc42a381270d200d2dfd12723e818771fbe185ab60c57be6ef1a1f16078af794890fb92ccb3c66e884230887a8368bd23b2b2adc97c6821e508106360eb90bba5810a469eeb1a835a0e91ad7b9f966021af7e4b603bbe09f5401fa8893aa4c10e1dcada182e2f64d750722443caa439f42951edebf0b7583f0fade7a5cad2d996e277d72823dd7cb2533e1d9379ce98706b3136d9373896dd111da309871bf427ac87a60af3ffb610a75a6e8faac650004bc5401222f377e28787b5b59beceeebdba7f542a0249fd1dda2a6eb5828eb86fdf5abd237355d358a63f252d7372900ca1c0fa3ed84e7bd7ac6148b1658f8239619a614387724e31daeb90deffe7eff3fe2e8e4d131195239846b2f27d1d71e8b4dc3017216c820d8cc3b2e5867159cdaed718bb63350bba1ba23e4d8d17d61670e61c9b0d0d5198d376412fafd3c1078f547acad35ca7233923cc452177073e9e5735385f06da189f53687468c294a62d6513210ed88e12bfac108efe6d63a0471f3937a8d6d7107e82a7c93772dcf9b93cc1784332be91dc2b4527922b22c856e32d72086c8bafd64db0af43f17cf893cb39e248cb7253c5592f2de6f11a9faffd0ad59753c8369ff7fb254e849c10a14e5df4143439d9c309ef7219004a\",\"Sig\":\"ccc5bbdba2b6764d525f3f10be3d076b\"}";
            JsonNode rootNode = mapper.readTree(responseBody);

            int retCode = rootNode.path("Ret").asInt(318);
            if (retCode != 0) {
                String errorMsg = rootNode.path("Msg").asText("未携带错误信息");
                log.error("[" + timestamp + "] 同步告警错误! 错误码：" + retCode + "，错误信息：" + errorMsg);
                return ResultVoUtil.error("[" + timestamp + "] 同步告警错误! 错误码：" + retCode + "，错误信息：" + errorMsg);
            }

            String dataNode = rootNode.get("Data").asText();
            String dataAes = AES.decryptStr(dataNode, asekey);
            String sub = dataAes.length() > 3000 ? dataAes.substring(0, 3000) : dataAes;
            congxingLog.setOtherContent(sub);
            JsonNode alarms = mapper.readTree(dataAes);
            if (!alarms.isArray()) {
                log.warn("[" + timestamp + "] 同步告警错误!返回Data不是数组，结构异常");
                return ResultVoUtil.error("[" + timestamp + "] 同步告警错误!返回Data不是数组，结构异常");
            }
            //批量推送告警
            for (JsonNode alarm : alarms) {
                CongxingData alarmData = mapper.convertValue(alarm, CongxingData.class);
                congxingDataService.addAlarm(alarmData);
            }
            return ResultVoUtil.success("[" + timestamp + "] 成功同步" + alarms.size() + "条告警");

        } catch (ResourceAccessException e) {
            log.error("同步告警连接超时: 请检查网络");
            congxingLog.setOtherContent("同步告警连接超时: 请检查网络");
            return ResultVoUtil.error("同步告警连接超时: 请检查网络");
        } catch (Exception e) {
            log.error("[" + timestamp + "] 同步告警异常: ", e);
            return ResultVoUtil.error("同步告警异常!");
        } finally {
            logService.save(congxingLog);
        }
    }

}
