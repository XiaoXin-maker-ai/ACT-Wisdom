package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.MovementOrderDetail;
import com.itbaizhan.farm_warehousing.service.MovementOrderDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 移库单详情控制器
 */
@RestController
@RequestMapping("/movementOrderDetail")
public class MovementOrderDetailController {

  @Autowired
  private MovementOrderDetailService movementOrderDetailService;

  /**
   * 分页查询移库单详情列表
   *
   * @param pageNum        当前页码，默认1
   * @param pageSize       每页显示条数，默认10
   * @param movementOrderId 移库单ID，可选
   * @return 移库单详情分页数据
   */
  @GetMapping("/list")
  public BaseResult<IPage<MovementOrderDetail>> list(
      @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
      @RequestParam(value = "movementOrderId", required = false) Long movementOrderId) {
    IPage<MovementOrderDetail> page = movementOrderDetailService.selectMovementOrderDetailPage(
        pageNum, pageSize, movementOrderId);
    return BaseResult.ok(page);
  }

  /**
   * 根据ID查询移库单详情
   *
   * @param id 移库单详情ID
   * @return 移库单详情信息
   */
  @GetMapping("/getMovementOrderDetailById")
  public BaseResult<MovementOrderDetail> getMovementOrderDetailById(@RequestParam Long id) {
    return BaseResult.ok(movementOrderDetailService.getMovementOrderDetailById(id));
  }

  /**
   * 新增移库单详情
   *
   * @param movementOrderDetail 移库单详情信息
   * @return 操作结果
   */
  @PostMapping("/addMovementOrderDetail")
  public BaseResult<?> addMovementOrderDetail(@RequestBody MovementOrderDetail movementOrderDetail) {
    movementOrderDetailService.addMovementOrderDetail(movementOrderDetail);
    return BaseResult.ok();
  }

  /**
   * 修改移库单详情
   *
   * @param movementOrderDetail 移库单详情信息
   * @return 操作结果
   */
  @PutMapping("/updateMovementOrderDetail")
  public BaseResult<?> updateMovementOrderDetail(@RequestBody MovementOrderDetail movementOrderDetail) {
    movementOrderDetailService.updateMovementOrderDetail(movementOrderDetail);
    return BaseResult.ok();
  }

  /**
   * 删除移库单详情
   *
   * @param ids 移库单详情ID字符串，多个ID以逗号分隔
   * @return 操作结果
   */
  @DeleteMapping("/deleteMovementOrderDetail")
  public BaseResult<?> deleteMovementOrderDetail(@RequestParam String ids) {
    List<Long> idList = Arrays.stream(ids.split(","))
        .map(Long::parseLong)
        .collect(Collectors.toList());
    movementOrderDetailService.deleteMovementOrderDetail(idList);
    return BaseResult.ok();
  }
}
