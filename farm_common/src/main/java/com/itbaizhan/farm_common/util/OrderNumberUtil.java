package com.itbaizhan.farm_common.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 订单号生成工具类
 * 格式：日期 + 编号（每天的编号从1开始）
 */
@Component
public class OrderNumberUtil {
  @Autowired
  private RedisTemplate<String, String> redisTemplate;

  // 日期格式
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

  // Redis key前缀
  private static final String REDIS_KEY_PREFIX = "order:counter:";

  /**
   * 生成订单号
   * @return 格式为"日期+编号"的订单号，例如：20231015-00001
   */
  public String generateOrderNumber() {
    LocalDate today = LocalDate.now();
    String dateString = today.format(DATE_FORMATTER);

    // Redis key：order:counter:20231015
    String redisKey = REDIS_KEY_PREFIX + dateString;

    // 增加计数器，如果key不存在，会自动创建并初始化为0，然后自增为1
    Long number = redisTemplate.opsForValue().increment(redisKey);

    // 生成订单号
    return dateString + "-" + String.format("%05d", number);
   }
}
