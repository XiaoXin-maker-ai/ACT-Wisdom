package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.ShipmentOrderDetail;
import com.itbaizhan.farm_warehousing.service.ShipmentOrderDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 出库单详情控制器
 */
@RestController
@RequestMapping("/shipmentOrderDetail")
public class ShipmentOrderDetailController {

  @Autowired
  private ShipmentOrderDetailService shipmentOrderDetailService;

  /**
   * 分页查询出库单详情列表
   *
   * @param pageNum         当前页码，默认1
   * @param pageSize        每页显示条数，默认10
   * @param shipmentOrderId 出库单ID，可选
   * @return 出库单详情分页数据
   */
  @GetMapping("/list")
  public BaseResult<IPage<ShipmentOrderDetail>> list(
      @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
      @RequestParam(value = "shipmentOrderId", required = false) Long shipmentOrderId) {
    IPage<ShipmentOrderDetail> page = shipmentOrderDetailService.selectShipmentOrderDetailPage(
        pageNum, pageSize, shipmentOrderId);
    return BaseResult.ok(page);
  }

  /**
   * 根据ID查询出库单详情
   *
   * @param id 出库单详情ID
   * @return 出库单详情信息
   */
  @GetMapping("/getShipmentOrderDetailById")
  public BaseResult<ShipmentOrderDetail> getShipmentOrderDetailById(@RequestParam Long id) {
    return BaseResult.ok(shipmentOrderDetailService.getShipmentOrderDetailById(id));
  }

  /**
   * 新增出库单详情
   *
   * @param shipmentOrderDetail 出库单详情信息
   * @return 操作结果
   */
  @PostMapping("/addShipmentOrderDetail")
  public BaseResult<?> addShipmentOrderDetail(@RequestBody ShipmentOrderDetail shipmentOrderDetail) {
    shipmentOrderDetailService.addShipmentOrderDetail(shipmentOrderDetail);
    return BaseResult.ok();
  }

  /**
   * 修改出库单详情
   *
   * @param shipmentOrderDetail 出库单详情信息
   * @return 操作结果
   */
  @PutMapping("/updateShipmentOrderDetail")
  public BaseResult<?> updateShipmentOrderDetail(@RequestBody ShipmentOrderDetail shipmentOrderDetail) {
    shipmentOrderDetailService.updateShipmentOrderDetail(shipmentOrderDetail);
    return BaseResult.ok();
  }

  /**
   * 删除出库单详情
   *
   * @param ids 出库单详情ID字符串，多个ID以逗号分隔
   * @return 操作结果
   */
  @DeleteMapping("/deleteShipmentOrderDetail")
  public BaseResult<?> deleteShipmentOrderDetail(@RequestParam String ids) {
    List<Long> idList = Arrays.stream(ids.split(","))
        .map(Long::parseLong)
        .collect(Collectors.toList());
    shipmentOrderDetailService.deleteShipmentOrderDetail(idList);
    return BaseResult.ok();
  }
}
