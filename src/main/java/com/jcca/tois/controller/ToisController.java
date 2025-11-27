package com.jcca.tois.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcca.tois.common.RetryScheduler;
import com.jcca.tois.entity.CongxingLog;
import com.jcca.tois.service.CongxingLogService;
import com.jcca.tois.util.ResultVo;
import com.jcca.tois.entity.CongxingData;
import com.jcca.tois.service.CongxingDataService;
import com.jcca.tois.service.impl.CallbackRegisterService;
import com.jcca.tois.service.impl.FullAlarmService;
import com.jcca.tois.util.AES;
import com.jcca.tois.util.ResultVoUtil;
import com.jcca.tois.util.UUIDUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 从兴相关接口
 * @author: sophia
 * @create: 2025/10/16 10:00
 **/
@Slf4j
@RestController
@Api("通信质量监督接口")
@RequestMapping("/tois")
public class ToisController {

    @Value("${open}")
    private String open;

    //@Value("${asekey}")
    private String asekey = "123456ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    @Resource
    private FullAlarmService fullAlarmService;
    @Resource
    private CallbackRegisterService callbackRegisterService;
    @Resource
    private RetryScheduler retryScheduler;
    @Resource
    private CongxingDataService congxingDataService;
    @Resource
    private CongxingLogService congxingLogService;


    @ApiOperation(value = "获取表格数据")
    @PostMapping("/getRunLog")
    public IPage<CongxingLog> getRunLog(@RequestBody Map<String, Object> params) {

        Integer pageNum = params.get("pageNum") == null ? 1 : (Integer) params.get("pageNum");
        Integer pageSize = params.get("pageSize") == null ? 10 : (Integer) params.get("pageSize");
        String type = params.get("type") == null ? "" : params.get("type").toString();

        Page<CongxingLog> page = new Page<>(pageNum, pageSize);

        QueryWrapper<CongxingLog> qw = new QueryWrapper<>();
        if (!type.isEmpty()) {
            qw.eq("TYPE", type);
        }
        qw.orderByDesc("OCCUR_TIME");

        return congxingLogService.page(page, qw);
    }


    // 定时任务，每五分钟执行一次
    @Scheduled(fixedRate = 300000)
    public void registerRealTimeAlarm() {
        if ("1".equals(open)) {
            callbackRegisterService.registerCallbackUrl();
            fullAlarmService.getAllAlarms();
        }
    }


    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void initAsync() {
        if ("1".equals(open)) {
            retryWithIncreasingDelay("注册实时告警", new RetryAction() {
                @Override
                public ResultVo execute() {
                    return callbackRegisterService.registerCallbackUrl();
                }
            });
            retryWithIncreasingDelay("同步告警信息", new RetryAction() {
                @Override
                public ResultVo execute() {
                    return fullAlarmService.getAllAlarms();
                }
            });
        }
    }

    /**
     * 每次失败后间隔递增，最大间隔10分钟，之后重置。
     */
    private void retryWithIncreasingDelay(String taskName, RetryAction action) {
        long initialDelay = 5000L; // 初始5秒
        long maxDelay = 10 * 60 * 1000L; // 最大10分钟
        executeRetry(taskName, action, initialDelay, maxDelay);
    }

    private void executeRetry(String taskName, RetryAction action, long delay, long maxDelay) {
        retryScheduler.schedule(() -> {
            ResultVo resultVo = action.execute();
            if (resultVo.getCode() == 200) {
                log.info("[{}] 任务成功", taskName);
                return;  // 结束递归
            }
            log.warn("[{}] 任务失败，将在 {} 秒后重试...", taskName, delay / 1000);
            long nextDelay = delay * 2;
            if (nextDelay > maxDelay) {
                log.info("[{}] 达到最大延迟 {} 秒，重置为初始延迟", taskName, maxDelay / 1000);
                nextDelay = 5000L;
            }
            // 递归调用，再次调度重试任务
            executeRetry(taskName, action, nextDelay, maxDelay);
        }, delay);
    }

    /**
     *
     */
    private interface RetryAction {
        ResultVo execute();
    }


    /**
     * 通督平台同步所有告警
     */
    @ApiOperation(value = "同步所有告警")
    @PostMapping("/getAllAlarms")
    public ResultVo getAllAlarms() {
        ResultVo allAlarms = fullAlarmService.getAllAlarms();
        return allAlarms;
    }


    /**
     * 通督平台注册新增告警
     */
    @ApiOperation(value = "注册新增告警")
    @PostMapping("/callbackRegisterService")
    public ResultVo registerCallbackUrl() {
        ResultVo resultVo = callbackRegisterService.registerCallbackUrl();
        return resultVo;
    }


    /**
     * 接收实时告警
     */
    @PostMapping("/receiveAlarm")
    public Map<String, Object> receiveAlarm(@RequestBody Map<String, Object> raw) {
        CongxingLog congxingLog = new CongxingLog();
        congxingLog.setId(UUIDUtil.generate());
        congxingLog.setType("3");
        String msg = "请求成功";
        int ret = 0;
        try {
            // String plantID = (String) raw.get("PlantID");
            String timeStamp = (String) raw.get("TimeStamp");
            String encryptedData = (String) raw.get("Data");
            // String sig = (String) raw.get("Sig");

            // 解密 Data
            String decrypted = AES.decryptStr(encryptedData, asekey);
            String sub = decrypted.length() > 3000 ? decrypted.substring(0, 3000) : decrypted;
            congxingLog.setOtherContent(sub);
            ObjectMapper mapper = new ObjectMapper();
            JsonNode alarms = mapper.readTree(decrypted);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            congxingLog.setOccurTime(sdf.parse(timeStamp));
            //Data格式不正确
            if (!alarms.isArray()) {
                log.error("[" + timeStamp + "] 通讯质量监督格式错误");
                msg = "格式错误";
                ret = 4003;
            } else {
                for (JsonNode alarm : alarms) {
                    CongxingData data = mapper.convertValue(alarm, CongxingData.class);
                    congxingDataService.addAlarm(data);
                }
            }

        } catch (Exception e) {
            log.error(raw + "实时告警接收异常", e);
            msg = "接收异常";
            ret = 500;
        } finally {
            Map<String, Object> reqMap = new HashMap<>();
            reqMap.put("Ret", ret);
            reqMap.put("Msg", msg);
            try {
                String aesData = AES.encryptStr(msg, asekey);
                reqMap.put("Data", aesData);
                String sig = AES.generateSignature(ret + "", "请求成功", aesData);
                reqMap.put("Sig", sig);
            } catch (Exception e) {
            }
            congxingLog.setOurContent(msg);
            congxingLogService.save(congxingLog);
            return reqMap;
        }
    }



    @PostMapping("/sendTest")
    public ResultVo sendTestData(@RequestBody CongxingData alarmData) {
        try {
            alarmData.setEventId(alarmData.getSourceIp()+"_"+alarmData.getAlarmCode());
            String sourceObject = alarmData.getSourceObject();
            sourceObject="[测试发送:]"+sourceObject;
            alarmData.setSourceObject(sourceObject);
            if (alarmData.getAlarmStatus()==1){
                alarmData.setRecoverTime(alarmData.getOccurTime());
            }
            congxingDataService.addAlarm(alarmData);
            return ResultVoUtil.success("发送成功");
        } catch (Exception e) {
            log.error("测试数据发送失败",e);
            return ResultVoUtil.error("发送失败");
        }
    }

}