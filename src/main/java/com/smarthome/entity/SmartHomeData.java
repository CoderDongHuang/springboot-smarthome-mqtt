package com.smarthome.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * 智能家居数据实体类
 * 统一管理所有数据模型
 */
@Slf4j
public class SmartHomeData {
    
    /**
     * 火灾报警记录
     */
    @Data
    @TableName("fire_alert")
    public static class FireAlert {
        @TableId(type = IdType.AUTO)
        private Long id;
        private String time;     // 时间
        private Integer tip;     // 状态：0火灾警告，1正常
        
        public void log() {
            log.info("火灾报警信息 - 时间: {}, 状态: {}", time, tip == 0 ? "火灾警告" : "正常");
        }
    }
    
    /**
     * 灯光控制记录
     */
    @Data
    @TableName("light_control")
    public static class LightControl {
        @TableId(type = IdType.AUTO)
        private Long id;
        private String time;     // 时间
        private Integer light;   // 状态：0关灯，1开灯
        
        public void log() {
            log.info("灯光控制信息 - 时间: {}, 状态: {}", time, light == 0 ? "关灯" : "开灯");
        }
    }
} 