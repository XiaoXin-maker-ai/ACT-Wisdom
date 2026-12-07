package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.ShipmentOrder;
import com.itbaizhan.farm_warehousing.service.ShipmentOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 * 出库单控制器
 */
@RestController
@RequestMapping("/shipmentOrder")
public class ShipmentOrderController {

  @Autowired
  private ShipmentOrderService shipmentOrderService;

  /**
   * 分页查询出库单列表
   *
   * @param pageNum            当前页码，默认1
   * @param pageSize           每页显示条数，默认10
   * @param shipmentOrderNo    出库单号，可选
   * @param shipmentOrderStatus 出库单状态，可选
   * @return 出库单分页数据
   */
  @GetMapping("/list")
  public BaseResult<IPage<ShipmentOrder>> list(
      @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
      @RequestParam(value = "shipmentOrderNo", required = false) String shipmentOrderNo,
      @RequestParam(value = "shipmentOrderStatus", required = false) Integer shipmentOrderStatus) {
    IPage<ShipmentOrder> page = shipmentOrderService.selectShipmentOrderPage(
        pageNum, pageSize, shipmentOrderNo, shipmentOrderStatus);
    return BaseResult.ok(page);
  }

  /**
   * 根据ID查询出库单详细信息
   *
   * @param id 出库单ID
   * @return 出库单详细信息
   */
  @GetMapping("/getShipmentOrderById")
  public BaseResult<ShipmentOrder> getShipmentOrderById(@RequestParam Long id) {
    return BaseResult.ok(shipmentOrderService.getShipmentOrderById(id));
  }

  /**
   * 新增出库单
   *
   * @param shipmentOrder 出库单信息
   * @return 出库单号
   */
  @PostMapping("/addShipmentOrder")
  public BaseResult<String> addShipmentOrder(@RequestBody ShipmentOrder shipmentOrder) {
    return BaseResult.ok(shipmentOrderService.addShipmentOrder(shipmentOrder));
  }

  /**
   * 修改出库单
   *
   * @param shipmentOrder 出库单信息
   * @return 操作结果
   */
  @PutMapping("/updateShipmentOrder")
  public BaseResult<?> updateShipmentOrder(@RequestBody ShipmentOrder shipmentOrder) {
    shipmentOrderService.updateShipmentOrder(shipmentOrder);
    return BaseResult.ok();
  }

  /**
   * 删除出库单
   *
   * @param id 出库单ID
   * @return 操作结果
   */
  @DeleteMapping("/deleteShipmentOrder")
  public BaseResult<?> deleteShipmentOrder(@RequestParam Long id) {
    shipmentOrderService.deleteShipmentOrder(Collections.singletonList(id));
    return BaseResult.ok();
  }

  /**
   * 完成出库
   * @param id 出口单id
   * @return 操作结果
   */
  @PostMapping("/completeShipment")
  public BaseResult<?> completeShipment(@RequestParam Long id) {
    shipmentOrderService.completeShipment(id);
    return BaseResult.ok();
  }
}
