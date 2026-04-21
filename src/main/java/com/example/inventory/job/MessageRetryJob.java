package com.example.inventory.job;

import com.example.inventory.dto.OrderMessageDTO;
import com.example.inventory.entity.LocalMessage;
import com.example.inventory.mapper.LocalMessageMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
public class MessageRetryJob {

  @Autowired
  private LocalMessageMapper localMessageMapper;

  @Autowired
  private KafkaTemplate<String, String> kafkaTemplate;

  @Autowired
  private ObjectMapper objectMapper;

  private static final String TOPIC_ORDER_CREATE = "order-create";
  private static final int MAX_RETRY_COUNT = 10;

  // Run every minute to scan and retry failed messages
  @Scheduled(cron = "0 * * * * ?")
  public void retryFailedMessages() {
    List<LocalMessage> pendingMessages = localMessageMapper.selectPendingMessages();

    for (LocalMessage message : pendingMessages) {
      // Mark as failed if exceeds max retry count
      if (message.getRetryCount() >= MAX_RETRY_COUNT) {
        message.setStatus("FAILED");
        message.setErrorMsg("Max retry count exceeded");
        localMessageMapper.updateStatus(message);
        System.out.println("Message exceeded max retries: " + message.getMessageId());
        continue;
      }

      try {
        // Build and resend message
        OrderMessageDTO msg = new OrderMessageDTO();
        msg.setMessageId(message.getMessageId());
        msg.setOrderNo(message.getOrderNo());
        msg.setUserId(message.getUserId());
        msg.setProductId(message.getProductId());
        msg.setQuantity(message.getQuantity());
        msg.setTimestamp(System.currentTimeMillis());

        String jsonMessage = objectMapper.writeValueAsString(msg);
        kafkaTemplate.send(TOPIC_ORDER_CREATE, jsonMessage);

        // Update retry info
        message.setStatus("PROCESSING");
        long delaySeconds = 30L * (message.getRetryCount() + 1);
        message.setNextRetryTime(LocalDateTime.now().plusSeconds(delaySeconds));
        localMessageMapper.updateStatus(message);

        System.out
            .println("Retry message: " + message.getMessageId() + ", retry count: " + (message.getRetryCount() + 1));

      } catch (Exception e) {
        System.err.println("Retry failed for message: " + message.getMessageId() + ", error: " + e.getMessage());
      }
    }
  }
}