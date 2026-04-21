package com.example.inventory.entity;

import java.time.LocalDateTime;

public class LocalMessage {
  private Long id;
  private String messageId;
  private Long orderNo;
  private Long userId;
  private Long productId;
  private Integer quantity;
  private String status;
  private Integer retryCount;
  private LocalDateTime nextRetryTime;
  private String errorMsg;
  private LocalDateTime createTime;
  private LocalDateTime updateTime;

  // Getters
  public Long getId() {
    return id;
  }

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

  public String getStatus() {
    return status;
  }

  public Integer getRetryCount() {
    return retryCount;
  }

  public LocalDateTime getNextRetryTime() {
    return nextRetryTime;
  }

  public String getErrorMsg() {
    return errorMsg;
  }

  public LocalDateTime getCreateTime() {
    return createTime;
  }

  public LocalDateTime getUpdateTime() {
    return updateTime;
  }

  // Setters
  public void setId(Long id) {
    this.id = id;
  }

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

  public void setStatus(String status) {
    this.status = status;
  }

  public void setRetryCount(Integer retryCount) {
    this.retryCount = retryCount;
  }

  public void setNextRetryTime(LocalDateTime nextRetryTime) {
    this.nextRetryTime = nextRetryTime;
  }

  public void setErrorMsg(String errorMsg) {
    this.errorMsg = errorMsg;
  }

  public void setCreateTime(LocalDateTime createTime) {
    this.createTime = createTime;
  }

  public void setUpdateTime(LocalDateTime updateTime) {
    this.updateTime = updateTime;
  }
}