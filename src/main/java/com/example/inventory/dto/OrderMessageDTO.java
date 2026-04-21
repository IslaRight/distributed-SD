package com.example.inventory.dto;

import java.io.Serializable;

public class OrderMessageDTO implements Serializable {
  private static final long serialVersionUID = 1L;

  private String messageId;
  private Long orderNo;
  private Long userId;
  private Long productId;
  private Integer quantity;
  private Long timestamp;

  // Getters
  public String getMessageId() {
    return messageId;
  }

  public Long getOrderNo() {
    return orderNo;
  }

  public Long getUserId() {
    return userId;
  }

  public Long getProductId() {
    return productId;
  }

  public Integer getQuantity() {
    return quantity;
  }

  public Long getTimestamp() {
    return timestamp;
  }

  // Setters
  public void setMessageId(String messageId) {
    this.messageId = messageId;
  }

  public void setOrderNo(Long orderNo) {
    this.orderNo = orderNo;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public void setProductId(Long productId) {
    this.productId = productId;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  public void setTimestamp(Long timestamp) {
    this.timestamp = timestamp;
  }
}