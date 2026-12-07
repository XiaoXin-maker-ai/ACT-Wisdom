package com.itbaizhan.farm_warehousing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存详情实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("wh_inventory_detail")
public class InventoryDetail {

  /**
   * 主键ID
   */
  @TableId(value = "id", type = IdType.AUTO)
  private Long id;

  /**
   * 入库单ID
   */
  private Long receiptOrderId;

  /**
   * 入库单类型
   */
  @TableField(exist = false)
  private String receiptOrderType;

  /**
   * 单号
   */
  private String orderNo;

  /**
   * 类型 1：入库 2：移库 3：盘库
   */
  @TableField(exist = false)
  private Integer type;

  /**
   * SKU的ID
   */
  private Long skuId;

  /**
   * 所属仓库
   */
  private Long warehouseId;

  /**
   * 所属库区
   */
  private Long areaId;

  /**
   * 入库数量
   */
  private BigDecimal quantity;

  /**
   * 生产日期
   */
  private LocalDateTime productionDate;

  /**
   * 过期时间
   */
  private LocalDateTime expirationDate;

  /**
   * 金额
   */
  private BigDecimal amount;

  /**
   * 剩余数量
   */
  private BigDecimal remainQuantity;

  /**
   * 备注
   */
  private String remark;

  /**
   * 创建人
   */
  private String createBy;

  /**
   * 创建时间
   */
  private LocalDateTime createTime;

  /**
   * 修改人
   */
  private String updateBy;

  /**
   * 更新时间
   */
  private LocalDateTime updateTime;

  /**
   * 物料ID
   */
  @TableField(exist = false)
  private Long itemId;

  /**
   * 仓库名称
   */
  @TableField(exist = false)
  private String warehouseName;

  /**
   * 库区名称
   */
  @TableField(exist = false)
  private String areaName;

  /**
   * 物料名称
   */
  @TableField(exist = false)
  private String itemName;

  /**
   * 物料编码
   */
  @TableField(exist = false)
  private String itemNo;

  /**
   * 规格名称
   */
  @TableField(exist = false)
  private String skuName;

  /**
   * 规格编码
   */
  @TableField(exist = false)
  private String skuNo;

  /**
   * 入库日期
   */
  @TableField(exist = false)
  private LocalDateTime receiptDate;
}
