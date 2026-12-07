package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.MovementOrder;
import com.itbaizhan.farm_warehousing.service.MovementOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 移库单控制器
 */
@RestController
@RequestMapping("/movementOrder")
public class MovementOrderController {

  @Autowired
  private MovementOrderService movementOrderService;

  /**
   * 分页查询移库单列表
   *
   * @param pageNum            当前页码，默认1
   * @param pageSize           每页显示条数，默认10
   * @param movementOrderNo    移库单号，可选
   * @param movementOrderStatus 移库单状态，可选
   * @return 移库单分页数据
   */
  @GetMapping("/list")
  public BaseResult<IPage<MovementOrder>> list(
      @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
      @RequestParam(value = "movementOrderNo", required = false) String movementOrderNo,
      @RequestParam(value = "movementOrderStatus", required = false) Integer movementOrderStatus) {
    IPage<MovementOrder> page = movementOrderService.selectMovementOrderPage(
        pageNum, pageSize, movementOrderNo, movementOrderStatus);
    return BaseResult.ok(page);
  }

  /**
   * 根据ID查询移库单详细信息
   *
   * @param id 移库单ID
   * @return 移库单详细信息
   */
  @GetMapping("/getMovementOrderById")
  public BaseResult<MovementOrder> getMovementOrderById(@RequestParam Long id) {
    return BaseResult.ok(movementOrderService.getMovementOrderById(id));
  }

  /**
   * 新增移库单
   *
   * @param movementOrder 移库单信息
   * @return 移库单号
   */
  @PostMapping("/addMovementOrder")
  public BaseResult<String> addMovementOrder(@RequestBody MovementOrder movementOrder) {
    return BaseResult.ok(movementOrderService.addMovementOrder(movementOrder));
  }

  /**
   * 修改移库单
   *
   * @param movementOrder 移库单信息
   * @return 操作结果
   */
  @PutMapping("/updateMovementOrder")
  public BaseResult<?> updateMovementOrder(@RequestBody MovementOrder movementOrder) {
    movementOrderService.updateMovementOrder(movementOrder);
    return BaseResult.ok();
  }

  /**
   * 删除移库单
   * @param id 移库单ID
   * @return 操作结果
   */
  @DeleteMapping("/deleteMovementOrder")
  public BaseResult<?> deleteMovementOrder(@RequestParam Long id) {
    movementOrderService.deleteMovementOrder(List.of(id));
    return BaseResult.ok();
  }

  /**
   * 完成移库单
   * @param id 移库单ID
   * @return 操作结果
   */
  @PostMapping("/completeMovement")
  public BaseResult<?> completeMovement(@RequestParam Long id) {
    movementOrderService.completeMovement(id);
    return BaseResult.ok();
  }
}
