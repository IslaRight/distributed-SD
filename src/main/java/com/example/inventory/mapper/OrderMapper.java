package com.example.inventory.mapper;

import com.example.inventory.entity.Order;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderMapper {
    
    @Insert("INSERT INTO `order`(order_no, user_id, product_id, quantity, total_price, status, create_time, update_time) " +
            "VALUES(#{orderNo}, #{userId}, #{productId}, #{quantity}, #{totalPrice}, #{status}, NOW(), NOW())")
    int insert(Order order);
    
    @Select("SELECT * FROM `order` WHERE id = #{id}")
    Order selectById(@Param("id") Long id);
    
    @Select("SELECT * FROM `order` WHERE order_no = #{orderNo}")
    Order selectByOrderNo(@Param("orderNo") Long orderNo);
    
    @Select("SELECT * FROM `order` WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Order> selectByUserId(@Param("userId") Long userId);
}