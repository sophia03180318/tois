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
@TableName("CONGXING_LOG")
public class CongxingLog extends Model<CongxingLog> implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 全局唯一事件ID
     */
    @TableId(value = "ID")
    private String Id;
    /**
     * 类型  token获取=0  注册回调=1 全部告警=2 增量告警=3
     */
    @TableField("TYPE")
    private String type;

    /**
     * 触发时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("OCCUR_TIME")
    private Date occurTime;

    /**
     * 我方内容
     */
    @TableField("OUR_CONTEN")
    private String ourContent;

    /**
     * 对方内容
     */
    @TableField("OTHER_CONTEN")
    private String otherContent;

}