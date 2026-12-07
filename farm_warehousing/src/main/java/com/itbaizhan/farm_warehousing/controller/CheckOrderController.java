package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.CheckOrder;
import com.itbaizhan.farm_warehousing.service.CheckOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 盘库单控制器
 */
@RestController
@RequestMapping("/checkOrder")
public class CheckOrderController {

  @Autowired
  private CheckOrderService checkOrderService;

  /**
   * 分页查询盘库单列表
   *
   * @param pageNo           当前页码，默认1
   * @param pageSize         每页显示条数，默认10
   * @param checkOrderNo     盘库单号，可选
   * @param checkOrderStatus 盘库单状态，可选
   * @return 盘库单分页数据
   */
  @GetMapping("/list")
  public BaseResult<IPage<CheckOrder>> list(
      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
      @RequestParam(value = "checkOrderNo", required = false) String checkOrderNo,
      @RequestParam(value = "checkOrderStatus", required = false) Integer checkOrderStatus) {
    IPage<CheckOrder> page = checkOrderService.selectCheckOrderPage(
        pageNo, pageSize, checkOrderNo, checkOrderStatus);
    return BaseResult.ok(page);
  }

  /**
   * 根据ID查询盘库单详细信息
   *
   * @param id 盘库单ID
   * @return 盘库单详细信息
   */
  @GetMapping("/getCheckOrderById")
  public BaseResult<CheckOrder> getCheckOrderById(@RequestParam Long id) {
    return BaseResult.ok(checkOrderService.getCheckOrderById(id));
  }

  /**
   * 新增盘库单
   *
   * @param checkOrder 盘库单信息
   * @return 盘库单号
   */
  @PostMapping("/addCheckOrder")
  public BaseResult<String> addCheckOrder(@RequestBody CheckOrder checkOrder) {
    return BaseResult.ok(checkOrderService.addCheckOrder(checkOrder));
  }

  /**
   * 修改盘库单
   *
   * @param checkOrder 盘库单信息
   * @return 操作结果
   */
  @PutMapping("/updateCheckOrder")
  public BaseResult<?> updateCheckOrder(@RequestBody CheckOrder checkOrder) {
    checkOrderService.updateCheckOrder(checkOrder);
    return BaseResult.ok();
  }

  /**
   * 删除盘库单
   *
   * @param id 盘库单ID
   * @return 操作结果
   */
  @DeleteMapping("/deleteCheckOrder")
  public BaseResult<?> deleteCheckOrder(@RequestParam Long id) {
    checkOrderService.deleteCheckOrder(List.of(id));
    return BaseResult.ok();
  }
  /**
   * 完成盘库
   * @param id 盘库单ID
   * @return 操作结果
   */
  @PostMapping("/completeCheck")
  public BaseResult<String> completeCheckOrder(@RequestBody Long id) {
    checkOrderService.completeCheck(id);
    return BaseResult.ok();
  }
}
