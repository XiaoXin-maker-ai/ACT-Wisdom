package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.CheckOrderDetail;
import com.itbaizhan.farm_warehousing.service.CheckOrderDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 盘库单详情控制器
 */
@RestController
@RequestMapping("/checkOrderDetail")
public class CheckOrderDetailController {

  @Autowired
  private CheckOrderDetailService checkOrderDetailService;

  /**
   * 分页查询盘库单详情列表
   *
   * @param pageNum      当前页码，默认1
   * @param pageSize     每页显示条数，默认10
   * @param checkOrderId 盘库单ID，可选
   * @return 盘库单详情分页数据
   */
  @GetMapping("/list")
  public BaseResult<IPage<CheckOrderDetail>> list(
      @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
      @RequestParam(value = "checkOrderId", required = false) Long checkOrderId) {
    IPage<CheckOrderDetail> page = checkOrderDetailService.selectCheckOrderDetailPage(
        pageNum, pageSize, checkOrderId);
    return BaseResult.ok(page);
  }

  /**
   * 根据ID查询盘库单详情
   *
   * @param id 盘库单详情ID
   * @return 盘库单详情信息
   */
  @GetMapping("/getCheckOrderDetailById")
  public BaseResult<CheckOrderDetail> getCheckOrderDetailById(@RequestParam Long id) {
    return BaseResult.ok(checkOrderDetailService.getCheckOrderDetailById(id));
  }

  /**
   * 新增盘库单详情
   *
   * @param checkOrderDetail 盘库单详情信息
   * @return 操作结果
   */
  @PostMapping("/addCheckOrderDetail")
  public BaseResult<?> addCheckOrderDetail(@RequestBody CheckOrderDetail checkOrderDetail) {
    checkOrderDetailService.addCheckOrderDetail(checkOrderDetail);
    return BaseResult.ok();
  }

  /**
   * 修改盘库单详情
   *
   * @param checkOrderDetail 盘库单详情信息
   * @return 操作结果
   */
  @PutMapping("/updateCheckOrderDetail")
  public BaseResult<?> updateCheckOrderDetail(@RequestBody CheckOrderDetail checkOrderDetail) {
    checkOrderDetailService.updateCheckOrderDetail(checkOrderDetail);
    return BaseResult.ok();
  }

  /**
   * 删除盘库单详情
   *
   * @param ids 盘库单详情ID字符串，多个ID以逗号分隔
   * @return 操作结果
   */
  @DeleteMapping("/deleteCheckOrderDetail")
  public BaseResult<?> deleteCheckOrderDetail(@RequestParam String ids) {
    List<Long> idList = Arrays.stream(ids.split(","))
        .map(Long::parseLong)
        .collect(Collectors.toList());
    checkOrderDetailService.deleteCheckOrderDetail(idList);
    return BaseResult.ok();
  }
}
