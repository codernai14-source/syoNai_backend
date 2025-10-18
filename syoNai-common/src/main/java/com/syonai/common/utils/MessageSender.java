package com.syonai.common.utils;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

/**
 * 消息发送工具类
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Slf4j
public class MessageSender {
    private static RocketMQTemplate rocketMQTemplate;

    /**
     * 设置RocketMQ模板
     */
    public static void setRocketMQTemplate(RocketMQTemplate rocketMQTemplate) {
        MessageSender.rocketMQTemplate = rocketMQTemplate;
    }

    /**
     * 发送订单状态变更消息
     *
     * @param orderNo 订单号
     * @param status  订单状态
     */
    public static void sendOrderMessage(String orderNo, String status) {
        try {
            // 构建消息内容
            java.util.Map<String, Object> messageBody = new java.util.HashMap<>();
            messageBody.put("orderNo", orderNo);
            messageBody.put("status", status);
            messageBody.put("timestamp", System.currentTimeMillis());

            // 发送消息
            Message<String> message = MessageBuilder.withPayload(JSONUtil.toJsonStr(messageBody)).build();
            SendResult sendResult = rocketMQTemplate.syncSend("ORDER_TOPIC", message);

            if (sendResult.getSendStatus() == SendStatus.SEND_OK) {
                log.info("发送订单消息成功，订单号：{}，状态：{}", orderNo, status);
            } else {
                log.error("发送订单消息失败，订单号：{}，状态：{}，结果：{}", orderNo, status, sendResult);
            }
        } catch (Exception e) {
            log.error("发送订单消息异常，订单号：{}，状态：{}", orderNo, status, e);
        }
    }

    /**
     * 发送库存预警消息
     *
     * @param productId 产品ID
     * @param productName 产品名称
     * @param currentStock 当前库存
     * @param threshold 预警阈值
     */
    public static void sendInventoryAlert(String productId, String productName, Integer currentStock, Integer threshold) {
        try {
            // 构建消息内容
            java.util.Map<String, Object> messageBody = new java.util.HashMap<>();
            messageBody.put("productId", productId);
            messageBody.put("productName", productName);
            messageBody.put("currentStock", currentStock);
            messageBody.put("threshold", threshold);
            messageBody.put("timestamp", System.currentTimeMillis());

            // 发送消息
            Message<String> message = MessageBuilder.withPayload(JSONUtil.toJsonStr(messageBody)).build();
            SendResult sendResult = rocketMQTemplate.syncSend("INVENTORY_TOPIC", message);

            if (sendResult.getSendStatus() == SendStatus.SEND_OK) {
                log.info("发送库存预警消息成功，产品ID：{}，当前库存：{}", productId, currentStock);
            } else {
                log.error("发送库存预警消息失败，产品ID：{}，当前库存：{}，结果：{}", productId, currentStock, sendResult);
            }
        } catch (Exception e) {
            log.error("发送库存预警消息异常，产品ID：{}，当前库存：{}", productId, currentStock, e);
        }
    }

    /**
     * 发送设备状态消息
     *
     * @param equipmentId 设备ID
     * @param equipmentName 设备名称
     * @param status 设备状态
     */
    public static void sendEquipmentStatus(String equipmentId, String equipmentName, String status) {
        try {
            // 构建消息内容
            java.util.Map<String, Object> messageBody = new java.util.HashMap<>();
            messageBody.put("equipmentId", equipmentId);
            messageBody.put("equipmentName", equipmentName);
            messageBody.put("status", status);
            messageBody.put("timestamp", System.currentTimeMillis());

            // 发送消息
            Message<String> message = MessageBuilder.withPayload(JSONUtil.toJsonStr(messageBody)).build();
            SendResult sendResult = rocketMQTemplate.syncSend("EQUIPMENT_TOPIC", message);

            if (sendResult.getSendStatus() == SendStatus.SEND_OK) {
                log.info("发送设备状态消息成功，设备ID：{}，状态：{}", equipmentId, status);
            } else {
                log.error("发送设备状态消息失败，设备ID：{}，状态：{}，结果：{}", equipmentId, status, sendResult);
            }
        } catch (Exception e) {
            log.error("发送设备状态消息异常，设备ID：{}，状态：{}", equipmentId, status, e);
        }
    }

    /**
     * 发送通用消息
     *
     * @param topic 主题
     * @param messageBody 消息内容
     */
    public static void sendMessage(String topic, Object messageBody) {
        try {
            // 发送消息
            Message<String> message = MessageBuilder.withPayload(JSONUtil.toJsonStr(messageBody)).build();
            SendResult sendResult = rocketMQTemplate.syncSend(topic, message);

            if (sendResult.getSendStatus() == SendStatus.SEND_OK) {
                log.info("发送消息成功，主题：{}", topic);
            } else {
                log.error("发送消息失败，主题：{}，结果：{}", topic, sendResult);
            }
        } catch (Exception e) {
            log.error("发送消息异常，主题：{}", topic, e);
        }
    }
}