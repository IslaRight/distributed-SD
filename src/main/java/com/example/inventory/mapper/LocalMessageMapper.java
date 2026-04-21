package com.example.inventory.mapper;

import com.example.inventory.entity.LocalMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LocalMessageMapper {

  @Insert("INSERT INTO local_message(message_id, order_no, user_id, product_id, quantity, status, retry_count, next_retry_time) "
      +
      "VALUES(#{messageId}, #{orderNo}, #{userId}, #{productId}, #{quantity}, #{status}, #{retryCount}, #{nextRetryTime})")
  int insert(LocalMessage message);

  @Update("UPDATE local_message SET status = #{status}, error_msg = #{errorMsg}, retry_count = retry_count + 1, " +
      "next_retry_time = #{nextRetryTime} WHERE message_id = #{messageId}")
  int updateStatus(LocalMessage message);

  @Select("SELECT * FROM local_message WHERE status = 'PENDING' AND next_retry_time <= NOW() LIMIT 10")
  List<LocalMessage> selectPendingMessages();

  @Select("SELECT * FROM local_message WHERE order_no = #{orderNo}")
  LocalMessage selectByOrderNo(@Param("orderNo") Long orderNo);
}