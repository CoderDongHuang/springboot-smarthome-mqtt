package com.smarthome.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smarthome.entity.SmartHomeData.FireAlert;
import com.smarthome.entity.SmartHomeData.LightControl;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 智能家居数据访问接口
 */
@Mapper
public interface SmartHomeMapper extends BaseMapper<FireAlert> {
    
    /**
     * 插入火灾报警记录
     */
    @Insert("INSERT INTO fire_alert (time, tip) VALUES (#{time}, #{tip})")
    void insertFireAlert(FireAlert fireAlert);
    
    /**
     * 插入灯光控制记录
     */
    @Insert("INSERT INTO light_control (time, light) VALUES (#{time}, #{light})")
    void insertLightControl(LightControl lightControl);
    
    /**
     * 查询火灾报警历史记录
     */
    @Select("SELECT * FROM fire_alert ORDER BY time DESC")
    List<FireAlert> selectFireAlerts();
    
    /**
     * 查询灯光控制历史记录
     */
    @Select("SELECT * FROM light_control ORDER BY time DESC")
    List<LightControl> selectLightControls();
} 