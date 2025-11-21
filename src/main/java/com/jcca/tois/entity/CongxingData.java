package com.jcca.tois.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.Date;

/**
 * @author SOPHIA
 * @description 通信质量监督数据
 * @className CongxingData
 * @date 2025/10/16 10:26
 * @since 2.0.5.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("CONGXING_DATA")
@JsonIgnoreProperties(ignoreUnknown = true)
public class CongxingData extends Model<CongxingData> implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 全局唯一事件ID
     */
    @TableId("EVENT_ID")
    private String eventId;

    /**
     * 告警类型编码
     */
    @TableField("ALARM_CODE")
    private Integer alarmCode;

    /**
     * 告警标题
     */
    @TableField("ALARM_TITLE")
    private String alarmTitle;

    /**
     * 告警级别
     * <p>表示告警的严重程度。</p>
     */
    @TableField("ALARM_LEVEL")
    private Integer alarmLevel;

    /**
     * 告警源系统标识
     * <p>表示产生告警的来源系统。</p>
     */
    @TableField("SOURCE_SYSTEM")
    private String sourceSystem;


    /**
     * 告警源对象名称
     */
    @TableField("SOURCE_OBJECT")
    private String sourceObject;

    /**
     * 告警源对象IP
     */
    @TableField("SOURCE_IP")
    private String sourceIp;

    /**
     * 告警触发时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("OCCUR_TIME")
    private Date occurTime;

    /**
     * 告警恢复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("RECOVER_TIME")
    private Date recoverTime;

    /**
     * 告警描述
     */
    @TableField("ALARM_DESCRIPTION")
    private String alarmDescription;

    /**
     * 告警详情（扩展字段）
     */
    @TableField("ALARM_DETAILS")
    private String alarmDetails;


    /**
     * 告警状态 0=告警 1=恢复
     */
    @TableField("ALARM_STATUS")
    private Integer alarmStatus;

    /**
     * confirmUser
     */
    @TableField(exist = false)
    private String confirmUser;

    /**
     * sourceObjectId
     * */
    @TableField(exist = false)
    private String sourceObjectId;


    /**
     * phyName
     * */
    @TableField(exist = false)
    private String phyName;


    /**
     * phyName
     * */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(exist = false)
    private Date confirmTime;


    public String validateNotNullFields() throws IllegalAccessException {
            Field[] fields = this.getClass().getDeclaredFields();
            for (Field field : fields) {
                // 排除序列化ID等不需要检查的字段
                if ("serialVersionUID".equals(field.getName())) {
                    continue;
                }
                if ("alarmStatus".equals(field.getName())) {
                    continue;
                }
                if ("recoverTime".equals(field.getName())){
                    continue;
                }
                field.setAccessible(true);
                Object value = field.get(this);
                if (value == null) {
                    return field.getName() + " 不可为空";
                }
            }

        return null; // 说明全部非空
    }
}