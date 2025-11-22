package com.smarthome.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smarthome.entity.SmartHomeData;
import com.smarthome.entity.SmartHomeData.FireAlert;
import com.smarthome.entity.SmartHomeData.LightControl;
import com.smarthome.mapper.SmartHomeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 智能家居服务类
 */
@Slf4j
@Service
public class SmartHomeService extends ServiceImpl<SmartHomeMapper, FireAlert> {
    
    /**
     * 保存火灾报警记录
     */
    public void saveFireAlert(FireAlert fireAlert) {
        log.info("保存火灾报警记录 - 时间: {}, 状态: {}", 
                fireAlert.getTime(), 
                fireAlert.getTip() == 0 ? "火灾警告" : "正常");
        baseMapper.insertFireAlert(fireAlert);
    }
    
    /**
     * 保存灯光控制记录
     */
    public void saveLightControl(LightControl lightControl) {
        log.info("保存灯光控制记录 - 时间: {}, 状态: {}", 
                lightControl.getTime(), 
                lightControl.getLight() == 1 ? "开灯" : "关灯");
        baseMapper.insertLightControl(lightControl);
    }
    
    /**
     * 获取火灾报警历史记录
     */
    public List<FireAlert> getFireAlertHistory() {
        log.info("查询火灾报警历史记录");
        return baseMapper.selectFireAlerts();
    }
    
    /**
     * 获取灯光控制历史记录
     */
    public List<LightControl> getLightControlHistory() {
        log.info("查询灯光控制历史记录");
        return baseMapper.selectLightControls();
    }
} 