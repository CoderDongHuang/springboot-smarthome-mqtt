package com.smarthome.config;

import com.smarthome.handler.MqttMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

/**
 * MQTT配置类
 * 配置MQTT连接参数和消息处理器
 */
@Slf4j
@Configuration
public class MqttConfig {
    
    @Value("${mqtt.broker.url}")
    private String brokerUrl;
    
    @Value("${mqtt.client.id}")
    private String clientId;
    
    @Value("${mqtt.username}")
    private String username;
    
    @Value("${mqtt.password}")
    private String password;
    
    @Value("${mqtt.topics.subscribe.temp-tip}")
    private String subTempTip;
    
    @Value("${mqtt.topics.subscribe.history}")
    private String subHistory;
    
    @Value("${mqtt.topics.subscribe.lighting}")
    private String subLighting;

    /**
     * 创建MQTT客户端工厂
     */
    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        
        options.setServerURIs(new String[] { brokerUrl });
        options.setUserName(username);
        options.setPassword(password.toCharArray());
        options.setCleanSession(true);
        options.setKeepAliveInterval(60);
        options.setAutomaticReconnect(true);
        options.setWill("smart-home/status", "offline".getBytes(), 1, true);
        
        factory.setConnectionOptions(options);
        log.info("MQTT连接配置完成 - Broker: {}, 用户名: {}, 客户端ID: {}", brokerUrl, username, clientId);
        return factory;
    }

    /**
     * 创建MQTT消息通道
     */
    @Bean
    public MessageChannel mqttInputChannel() {
        log.info("创建MQTT输入通道");
        return new DirectChannel();
    }

    /**
     * 创建MQTT消息发送通道
     */
    @Bean
    public MessageChannel mqttOutboundChannel() {
        log.info("创建MQTT输出通道");
        return new DirectChannel();
    }

    /**
     * 配置MQTT消息发送处理器
     */
    @Bean
    public MqttPahoMessageHandler mqttHandler() {
        log.info("配置MQTT消息发送处理器");
        MqttPahoMessageHandler messageHandler = new MqttPahoMessageHandler(clientId + "-outbound", mqttClientFactory());
        messageHandler.setAsync(true);
        messageHandler.setDefaultQos(1);
        return messageHandler;
    }
    
    /**
     * 配置MQTT消息订阅
     */
    @Bean
    public MessageProducer mqttInbound() {
        log.info("开始配置MQTT订阅 - 主题列表:");
        log.info("1. 火灾报警主题: {}", subTempTip);
        log.info("2. 历史记录查询主题: {}", subHistory);
        log.info("3. 灯光控制主题: {}", subLighting);
        
        String inboundClientId = clientId + "-inbound";
        log.info("创建MQTT订阅适配器 - 客户端ID: {}", inboundClientId);
        
        MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
                inboundClientId,
                mqttClientFactory(),
                subTempTip, subHistory, subLighting);
        
        adapter.setCompletionTimeout(5000);
        adapter.setConverter(new DefaultPahoMessageConverter());
        adapter.setQos(1);
        adapter.setOutputChannel(mqttInputChannel());
        
        log.info("MQTT订阅配置完成 - 已订阅所有主题");
        return adapter;
    }
    
    /**
     * 配置MQTT消息处理
     */
    @Bean
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public MessageHandler mqttMessageProcessor(MqttMessageHandler handler) {
        log.info("配置MQTT消息处理器");
        return message -> {
            String topic = message.getHeaders().get("mqtt_receivedTopic", String.class);
            String payload = message.getPayload().toString();
            log.info("收到MQTT消息 - 主题: {}, 内容: {}", topic, payload);
            try {
                handler.handleMessage(topic, payload);
            } catch (Exception e) {
                log.error("处理MQTT消息失败 - 主题: {}, 错误: {}", topic, e.getMessage());
            }
        };
    }
} 