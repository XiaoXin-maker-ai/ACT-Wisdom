package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.exception.BusException;
import com.itbaizhan.farm_common.result.CodeEnum;
import com.itbaizhan.farm_common.util.OrderNumberUtil;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.*;
import com.itbaizhan.farm_warehousing.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 盘库单服务类
 */
@Service
@Transactional
public class CheckOrderService {

  @Autowired
  private CheckOrderMapper checkOrderMapper;
  @Autowired
  private CheckOrderDetailMapper checkOrderDetailMapper;
  @Autowired
  private OrderNumberUtil orderNumberUtil;
  @Autowired
  private ReceiptOrderMapper receiptOrderMapper;
  @Autowired
  private ReceiptOrderDetailMapper receiptOrderDetailMapper;
  @Autowired
  private ShipmentOrderMapper shipmentOrderMapper;
  @Autowired
  private InventoryMapper inventoryMapper;
  @Autowired
  private ShipmentOrderDetailMapper shipmentOrderDetailMapper;
  @Autowired
  private InventoryDetailMapper inventoryDetailMapper;
  @Autowired
  private InventoryHistoryMapper inventoryHistoryMapper;

  /**
   * 分页查询盘库单列表
   *
   * @param pageNo           当前页码
   * @param pageSize         每页显示条数
   * @param checkOrderNo     盘库单号，可选
   * @param checkOrderStatus 盘库单状态，可选
   * @return 盘库单分页数据
   */
  public IPage<CheckOrder> selectCheckOrderPage(Integer pageNo, Integer pageSize,
                                                String checkOrderNo, Integer checkOrderStatus) {
    Page<CheckOrder> page = new Page<>(pageNo, pageSize);
    QueryWrapper<CheckOrder> queryWrapper = new QueryWrapper<>();
    if (StringUtils.hasText(checkOrderNo)) {
      queryWrapper.like("check_order_no", checkOrderNo);
    }
    if (checkOrderStatus != null) {
      queryWrapper.eq("check_order_status", checkOrderStatus);
    }
    queryWrapper.orderByDesc("create_time");
    return checkOrderMapper.selectPage(page, queryWrapper);
  }

  /**
   * 根据ID查询盘库单详细信息
   *
   * @param id 盘库单ID
   * @return 盘库单详细信息，包含盘库单详情列表
   */
  public CheckOrder getCheckOrderById(Long id) {
    CheckOrder checkOrder = checkOrderMapper.selectById(id);
    if (checkOrder != null) {
      QueryWrapper<CheckOrderDetail> queryWrapper = new QueryWrapper<>();
      queryWrapper.eq("check_order_id", id);
      checkOrder.setDetailList(checkOrderDetailMapper.selectList(queryWrapper));
    }
    return checkOrder;
  }

  /**
   * 新增盘库单
   *
   * @param checkOrder 盘库单信息
   * @return 盘库单号
   */
  public String addCheckOrder(CheckOrder checkOrder) {
    String userName = SecurityUtil.getUserName();
    LocalDateTime now = LocalDateTime.now();
    checkOrder.setCreateBy(userName);
    checkOrder.setUpdateBy(userName);
    checkOrder.setCreateTime(now);
    checkOrder.setUpdateTime(now);
    checkOrder.setCheckOrderStatus(0);
    String checkOrderNo = "PK" + orderNumberUtil.generateOrderNumber();
    checkOrder.setCheckOrderNo(checkOrderNo);
    checkOrderMapper.insert(checkOrder);
    return checkOrderNo;
  }

  /**
   * 修改盘库单
   *
   * @param checkOrder 盘库单信息
   * @return true表示修改成功，false表示修改失败
   */
  public boolean updateCheckOrder(CheckOrder checkOrder) {
    if (checkOrder.getCheckOrderStatus() != null && checkOrder.getCheckOrderStatus() == 1) {
      throw new BusException(CodeEnum.WAREHOUSING_ORDER_ALL_READY);
    }
    checkOrder.setUpdateBy(SecurityUtil.getUserName());
    checkOrder.setUpdateTime(LocalDateTime.now());
    return checkOrderMapper.updateById(checkOrder) > 0;
  }

  /**
   * 批量删除盘库单
   *
   * @param ids 盘库单ID列表
   * @return true表示删除成功，false表示删除失败
   */
  public boolean deleteCheckOrder(List<Long> ids) {
    for (Long id : ids) {
      CheckOrder checkOrder = checkOrderMapper.selectById(id);
      if (checkOrder != null && checkOrder.getCheckOrderStatus() != null
          && checkOrder.getCheckOrderStatus() == 1) {
        throw new BusException(CodeEnum.WAREHOUSING_ORDER_ALL_READY);
      }
      QueryWrapper<CheckOrderDetail> queryWrapper = new QueryWrapper<>();
      queryWrapper.eq("check_order_id", id);
      checkOrderDetailMapper.delete(queryWrapper);
      checkOrderMapper.deleteById(id);
    }
    return true;
  }
  /**
   * 完成盘库
   * 盘库时，输入实际数量和账面数量进行比较。
   * 实际数量比账面数量多，称之为盘盈。
   * 实际数量比账面数量少，称之为盘亏。
   * 盘盈时需要将多出来的数量作为盘盈入库数量
   * 盘亏时需要将缺少的数量作为盘亏出库数量
   * @param id 盘库单ID
   * @return 是否完成盘库成功
   */
  public boolean completeCheck(Long id) {
    // 检查盘库及盘库详情单
    CheckOrder checkOrder = this.getCheckOrderById(id);
    if (checkOrder == null) {
      throw new BusException(CodeEnum.WAREHOUSING_ORDER_NOT_EXIST);
    }

    if (checkOrder.getCheckOrderStatus() == 1) {
      throw new BusException(CodeEnum.WAREHOUSING_ORDER_ALL_READY);
    }
    List<CheckOrderDetail> detailList = checkOrder.getDetailList();
    if (detailList == null || detailList.isEmpty()) {
      throw new BusException(CodeEnum.WAREHOUSING_ORDER_DETAIL_ISNULL);
    }

    // 拆分出 盘盈入库 和 盘亏出库 的盘库单详情
    List<CheckOrderDetail> profitList = new ArrayList<>(); // 盘盈列表
    List<CheckOrderDetail> lossListList = new ArrayList<>(); // 盘亏列表
    for (CheckOrderDetail detail : detailList) {
      // 盘点数量（实际数量） - 库存数量（系统数量） = 变化数量
      BigDecimal diff = detail.getCheckQuantity().subtract(detail.getQuantity());
      if (diff.compareTo(BigDecimal.ZERO) > 0) {
        // 盘盈：变化数量 > 0
        profitList.add(detail);
      } else if (diff.compareTo(BigDecimal.ZERO) < 0) {
        // 盘亏：变化数量 < 0
        lossListList.add(detail);
      }
      // 相等的不处理
    }

    // 生成盘盈入库单
    profitInbound(checkOrder, profitList);

    // 生成盘亏出库单
    lossOutbound(checkOrder, lossListList);

    // 更新库存
    updateInventory(checkOrder);

    // 更新库存详情
    updateInventoryDetail(checkOrder);

    // 保存库存操作历史记录
    saveInventoryHistory(checkOrder);

    // 更新盘库单状态
    checkOrder.setCheckOrderStatus(1); // 1:已盘库
    checkOrder.setUpdateTime(LocalDateTime.now());
    checkOrder.setUpdateBy(SecurityUtil.getUserName());
    return checkOrderMapper.updateById(checkOrder) > 0;
  }

  /**
   * 盘盈入库操作，生成盘盈入库单
   * @param checkOrder 盘库单
   * @param profitList 盘盈详情列表
   */
  private void profitInbound(CheckOrder checkOrder, List<CheckOrderDetail> profitList) {
    // 生成入库单
    ReceiptOrder receiptOrder = new ReceiptOrder();
    receiptOrder.setReceiptOrderNo("RK"+orderNumberUtil.generateOrderNumber());
    receiptOrder.setReceiptOrderType(2);
    receiptOrder.setReceiptOrderStatus(1);
    receiptOrder.setWarehouseId(checkOrder.getWarehouseId());
    receiptOrder.setAreaId(checkOrder.getAreaId());
    receiptOrder.setRemark(checkOrder.getCheckOrderNo()); // 入库单备注盘库单号
    String userName = SecurityUtil.getUserName();
    receiptOrder.setCreateBy(userName);
    receiptOrder.setUpdateBy(userName);
    receiptOrder.setCreateTime(LocalDateTime.now());
    receiptOrder.setUpdateTime(LocalDateTime.now());
    receiptOrder.setReceiptOrderStatus(1); // 已入库
    // 计算总入库数量
    BigDecimal quantitySum = BigDecimal.ZERO;
    for (CheckOrderDetail detail : profitList){
      BigDecimal quantity = detail.getCheckQuantity().subtract(detail.getQuantity());
      quantitySum = quantitySum.add(quantity);
    }
    receiptOrder.setTotalQuantity(quantitySum);
    receiptOrderMapper.insert(receiptOrder);

    // 生成入库单详情
    for (CheckOrderDetail detail : profitList) {
      ReceiptOrderDetail receiptOrderDetail = new ReceiptOrderDetail();
      receiptOrderDetail.setReceiptOrderId(receiptOrder.getId());
      receiptOrderDetail.setQuantity(detail.getCheckQuantity().subtract(detail.getQuantity()));
      receiptOrderDetail.setSkuId(detail.getSkuId());
      receiptOrderDetail.setWarehouseId(detail.getWarehouseId());
      receiptOrderDetail.setAreaId(detail.getAreaId());
      receiptOrderDetail.setProductionDate(detail.getProductionDate());
      receiptOrderDetail.setExpirationDate(detail.getExpirationDate());

      receiptOrderDetail.setCreateBy(userName);
      receiptOrderDetail.setUpdateBy(userName);
      receiptOrderDetail.setCreateTime(LocalDateTime.now());
      receiptOrderDetail.setUpdateTime(LocalDateTime.now());
      receiptOrderDetailMapper.insert(receiptOrderDetail);
    }
  }

  /**
   * 盘亏出库操作，生成盘亏出库单
   * @param checkOrder 盘库单信息
   * @param lossList 盘亏详情列表
   */
  private void lossOutbound(CheckOrder checkOrder, List<CheckOrderDetail> lossList) {
    // 生成出库单
    ShipmentOrder shipmentOrder = new ShipmentOrder();
    shipmentOrder.setShipmentOrderNo("CK"+orderNumberUtil.generateOrderNumber());
    shipmentOrder.setShipmentOrderType(2);
    shipmentOrder.setWarehouseId(checkOrder.getWarehouseId());
    shipmentOrder.setAreaId(checkOrder.getAreaId());
    shipmentOrder.setRemark(checkOrder.getCheckOrderNo()); // 出库单备注盘库单号
    String userName = SecurityUtil.getUserName();
    shipmentOrder.setCreateBy(userName);
    shipmentOrder.setUpdateBy(userName);
    shipmentOrder.setCreateTime(LocalDateTime.now());
    shipmentOrder.setUpdateTime(LocalDateTime.now());
    shipmentOrder.setShipmentOrderStatus(1); // 已出库
    // 计算总出库数量
    BigDecimal quantitySum = BigDecimal.ZERO;
    for (CheckOrderDetail detail : lossList){
      BigDecimal quantity = detail.getCheckQuantity().subtract(detail.getQuantity()).negate();
      quantitySum = quantitySum.add(quantity);
    }
    shipmentOrder.setTotalQuantity(quantitySum);

    shipmentOrderMapper.insert(shipmentOrder);

    // 生成出库单详情
    for (CheckOrderDetail detail : lossList) {
      ShipmentOrderDetail shipmentOrderDetail = new ShipmentOrderDetail();
      shipmentOrderDetail.setShipmentOrderId(shipmentOrder.getId());
      shipmentOrderDetail.setInventoryDetailId(detail.getInventoryDetailId());
      shipmentOrderDetail.setQuantity(detail.getCheckQuantity().subtract(detail.getQuantity()).negate());
      shipmentOrderDetail.setSkuId(detail.getSkuId());
      shipmentOrderDetail.setWarehouseId(detail.getWarehouseId());
      shipmentOrderDetail.setAreaId(detail.getAreaId());
      shipmentOrderDetail.setProductionDate(detail.getProductionDate());
      shipmentOrderDetail.setExpirationDate(detail.getExpirationDate());

      shipmentOrderDetail.setCreateBy(userName);
      shipmentOrderDetail.setUpdateBy(userName);
      shipmentOrderDetail.setCreateTime(LocalDateTime.now());
      shipmentOrderDetail.setUpdateTime(LocalDateTime.now());
      shipmentOrderDetailMapper.insert(shipmentOrderDetail);
    }
  }

  /**
   * 更新库存
   */
  private void updateInventory(CheckOrder checkOrder){
    List<CheckOrderDetail> detailList = checkOrder.getDetailList();

    for (CheckOrderDetail detail : detailList) {
      // 查询现有库存
      QueryWrapper<Inventory> queryWrapper = new QueryWrapper<>();
      queryWrapper.eq("warehouse_id",detail.getWarehouseId());
      queryWrapper.eq("area_id",detail.getAreaId());
      queryWrapper.eq("sku_id",detail.getSkuId());
      Inventory inventory = inventoryMapper.selectOne(queryWrapper);

      // 更新库存数量
      inventory.setQuantity(detail.getCheckQuantity());
      inventory.setUpdateBy(SecurityUtil.getUserName());
      inventory.setUpdateTime(LocalDateTime.now());
      inventoryMapper.updateById(inventory);
    }
  }

  /**
   * 更新库存详情
   * @param checkOrder 盘库单信息
   */
  private void updateInventoryDetail(CheckOrder checkOrder) {
    List<CheckOrderDetail> detailList = checkOrder.getDetailList();
    for (CheckOrderDetail detail : detailList) {
      // 更新库存详情
      InventoryDetail inventoryDetail = inventoryDetailMapper.selectById(detail.getInventoryDetailId());
      inventoryDetail.setRemainQuantity(detail.getCheckQuantity());
      inventoryDetail.setUpdateBy(SecurityUtil.getUserName());
      inventoryDetail.setUpdateTime(LocalDateTime.now());
      inventoryDetailMapper.updateById(inventoryDetail);
    }
  }

  /**
   * 记录库存历史记录流水
   * @param checkOrder 盘库单信息
   */
  private void saveInventoryHistory(CheckOrder checkOrder) {
    List<CheckOrderDetail> detailList = checkOrder.getDetailList();
    for (CheckOrderDetail detail : detailList) {
      InventoryHistory inventoryHistory = new InventoryHistory();
      inventoryHistory.setOrderType(4); // 4:盘库
      inventoryHistory.setWarehouseId(detail.getWarehouseId());
      inventoryHistory.setAreaId(detail.getAreaId());
      inventoryHistory.setSkuId(detail.getSkuId());
      // 盘点数量（实际数量） - 库存数量（系统数量） = 变化数量
      inventoryHistory.setQuantity(detail.getCheckQuantity().subtract(detail.getQuantity()));
      inventoryHistory.setProductionDate(detail.getProductionDate());
      inventoryHistory.setExpirationDate(detail.getExpirationDate());
      inventoryHistory.setOrderId(checkOrder.getId());
      inventoryHistory.setOrderNo(checkOrder.getCheckOrderNo());

      String userName = SecurityUtil.getUserName();
      inventoryHistory.setCreateBy(userName);
      inventoryHistory.setUpdateBy(userName);
      inventoryHistory.setCreateTime(LocalDateTime.now());
      inventoryHistory.setUpdateTime(LocalDateTime.now());
      inventoryHistoryMapper.insert(inventoryHistory);
    }
  }

}
