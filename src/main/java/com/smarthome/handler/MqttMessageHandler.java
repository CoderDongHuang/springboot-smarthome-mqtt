package com.smarthome.handler;

import com.smarthome.entity.SmartHomeData;
import com.smarthome.service.SmartHomeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MQTT消息处理器
 */
@Slf4j
@Component
public class MqttMessageHandler {
    
    @Autowired
    private SmartHomeService smartHomeService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private MqttPahoMessageHandler mqttHandler;
    
    @Value("${mqtt.topics.subscribe.temp-tip}")
    private String subTempTip;
    
    @Value("${mqtt.topics.subscribe.history}")
    private String subHistory;
    
    @Value("${mqtt.topics.subscribe.lighting}")
    private String subLighting;
    
    @Value("${mqtt.topics.publish.history-temp}")
    private String pubHistoryTemp;
    
    @Value("${mqtt.topics.publish.history-control}")
    private String pubHistoryControl;
    
    /**
     * 处理接收到的消息
     */
    public void handleMessage(String topic, String payload) {
        log.info("收到MQTT消息 - 主题: {}, 内容: {}", topic, payload);
        try {
            if (topic.equals(subTempTip)) {
                handleFireAlert(payload);
            } else if (topic.equals(subHistory)) {
                handleHistoryQuery(payload);
            } else if (topic.equals(subLighting)) {
                handleLightingControl(payload);
            } else {
                log.warn("未知的主题: {}", topic);
            }
        } catch (Exception e) {
            log.error("处理MQTT消息失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 处理火灾报警信息
     */
    private void handleFireAlert(String payload) {
        try {
            log.info("开始处理火灾报警信息");
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(payload);
            
            String time = rootNode.get("time").asText();
            int tip = rootNode.get("tip").asInt();
            
            log.info("解析火灾报警信息成功 - 状态: {}, 时间: {}", 
                    tip == 0 ? "火灾警告" : "火灾解除", time);
            
            // 创建火灾报警记录
            SmartHomeData.FireAlert fireAlert = new SmartHomeData.FireAlert();
            fireAlert.setTime(time);
            fireAlert.setTip(tip);
            
            // 保存到数据库
            smartHomeService.saveFireAlert(fireAlert);
            log.info("火灾报警信息保存成功");
            
            // 只有当tip为0时才返回消息
            if (tip == 0) {
                String response = String.format("火灾警告！时间：%s", time);
                Message<String> message = MessageBuilder
                    .withPayload(response)
                    .setHeader(MqttHeaders.TOPIC, pubHistoryTemp)
                    .build();
                mqttHandler.handleMessage(message);
                log.info("已发送火灾警告消息到主题: {}", pubHistoryTemp);
            } else {
                log.info("火灾解除，不发送返回消息");
            }
            
        } catch (Exception e) {
            log.error("处理火灾报警信息失败: {}", e.getMessage());
            String errorMsg = String.format("处理火灾报警信息失败: %s", e.getMessage());
            Message<String> message = MessageBuilder
                .withPayload(errorMsg)
                .setHeader(MqttHeaders.TOPIC, pubHistoryTemp)
                .build();
            mqttHandler.handleMessage(message);
        }
    }

    /**
     * 处理历史记录查询
     */
    private void handleHistoryQuery(String payload) {
        try {
            log.debug("开始处理历史记录查询: {}", payload);
            Map<String, Integer> query = objectMapper.readValue(payload, Map.class);
            int searchType = query.get("search");
            
            if (searchType == 0) {
                var fireAlerts = smartHomeService.getFireAlertHistory();
                // 只返回tip为0的记录，并移除id字段
                var formattedAlerts = fireAlerts.stream()
                    .filter(alert -> alert.getTip() == 0)  // 只保留tip为0的记录
                    .map(alert -> Map.of(
                        "time", alert.getTime(),
                        "tip", alert.getTip()
                    ))
                    .collect(Collectors.toList());
                String response = objectMapper.writeValueAsString(formattedAlerts);
                sendMessage(pubHistoryTemp, response);
                log.info("火灾历史记录查询成功 - 返回{}条记录", formattedAlerts.size());
            } else if (searchType == 1) {
                var lightControls = smartHomeService.getLightControlHistory();
                // 转换格式，移除id字段
                var formattedControls = lightControls.stream()
                    .map(control -> Map.of(
                        "time", control.getTime(),
                        "light", control.getLight()
                    ))
                    .collect(Collectors.toList());
                String response = objectMapper.writeValueAsString(formattedControls);
                sendMessage(pubHistoryControl, response);
                log.info("灯光控制历史记录查询成功");
            } else {
                log.warn("无效的历史记录查询类型: {}", searchType);
            }
        } catch (Exception e) {
            log.error("处理历史记录查询失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理灯光控制命令
     */
    private void handleLightingControl(String payload) {
        try {
            log.debug("开始处理灯光控制命令: {}", payload);
            SmartHomeData.LightControl control = objectMapper.readValue(payload, SmartHomeData.LightControl.class);
            log.info("解析灯光控制命令成功 - 状态: {}, 时间: {}", 
                    control.getLight() == 1 ? "开灯" : "关灯", control.getTime());
            smartHomeService.saveLightControl(control);
            log.info("灯光控制命令执行成功");
        } catch (Exception e) {
            log.error("处理灯光控制命令失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 发送MQTT消息
     */
    private void sendMessage(String topic, String payload) {
        Message<?> message = MessageBuilder
                .withPayload(payload)
                .setHeader(MqttHeaders.TOPIC, topic)
                .build();
        mqttHandler.handleMessage(message);
    }
} 