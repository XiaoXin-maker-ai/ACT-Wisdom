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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 出库单服务类
 */
@Service
@Transactional
public class ShipmentOrderService {

  @Autowired
  private ShipmentOrderMapper shipmentOrderMapper;
  @Autowired
  private ShipmentOrderDetailMapper shipmentOrderDetailMapper;
  @Autowired
  private OrderNumberUtil orderNumberUtil;
  @Autowired
  private InventoryMapper inventoryMapper;
  @Autowired
  private InventoryHistoryMapper inventoryHistoryMapper;
  @Autowired
  private InventoryDetailMapper inventoryDetailMapper;

  /**
   * 分页查询出库单列表
   *
   * @param pageNum            当前页码
   * @param pageSize           每页显示条数
   * @param shipmentOrderNo    出库单号，可选
   * @param shipmentOrderStatus 出库单状态，可选
   * @return 出库单分页数据
   */
  public IPage<ShipmentOrder> selectShipmentOrderPage(Integer pageNum, Integer pageSize,
                                                      String shipmentOrderNo, Integer shipmentOrderStatus) {
    Page<ShipmentOrder> page = new Page<>(pageNum, pageSize);
    QueryWrapper<ShipmentOrder> queryWrapper = new QueryWrapper<>();
    if (StringUtils.hasText(shipmentOrderNo)) {
      queryWrapper.like("shipment_order_no", shipmentOrderNo);
    }
    if (shipmentOrderStatus != null) {
      queryWrapper.eq("shipment_order_status", shipmentOrderStatus);
    }
    queryWrapper.orderByDesc("create_time");
    return shipmentOrderMapper.selectPage(page, queryWrapper);
  }

  /**
   * 根据ID查询出库单详细信息
   *
   * @param id 出库单ID
   * @return 出库单详细信息，包含出库单详情列表
   */
  public ShipmentOrder getShipmentOrderById(Long id) {
    ShipmentOrder shipmentOrder = shipmentOrderMapper.selectById(id);
    if (shipmentOrder != null) {
      QueryWrapper<ShipmentOrderDetail> queryWrapper = new QueryWrapper<>();
      queryWrapper.eq("shipment_order_id", id);
      shipmentOrder.setDetailList(shipmentOrderDetailMapper.selectList(queryWrapper));
    }
    return shipmentOrder;
  }

  /**
   * 新增出库单
   *
   * @param shipmentOrder 出库单信息
   * @return 出库单号
   */
  public String addShipmentOrder(ShipmentOrder shipmentOrder) {
    String userName = SecurityUtil.getUserName();
    LocalDateTime now = LocalDateTime.now();
    shipmentOrder.setCreateBy(userName);
    shipmentOrder.setUpdateBy(userName);
    shipmentOrder.setCreateTime(now);
    shipmentOrder.setUpdateTime(now);
    shipmentOrder.setShipmentOrderStatus(0);
    shipmentOrder.setShipmentOrderType(1);
    String shipmentOrderNo = "CK" + orderNumberUtil.generateOrderNumber();
    shipmentOrder.setShipmentOrderNo(shipmentOrderNo);
    shipmentOrderMapper.insert(shipmentOrder);
    return shipmentOrderNo;
  }

  /**
   * 修改出库单
   *
   * @param shipmentOrder 出库单信息
   * @return true表示修改成功，false表示修改失败
   */
  public boolean updateShipmentOrder(ShipmentOrder shipmentOrder) {
    if (shipmentOrder.getShipmentOrderStatus() != null && shipmentOrder.getShipmentOrderStatus() == 1) {
      throw new BusException(CodeEnum.WAREHOUSING_ORDER_ALL_READY);
    }
    shipmentOrder.setUpdateBy(SecurityUtil.getUserName());
    shipmentOrder.setUpdateTime(LocalDateTime.now());
    return shipmentOrderMapper.updateById(shipmentOrder) > 0;
  }

  /**
   * 批量删除出库单
   *
   * @param ids 出库单ID列表
   * @return true表示删除成功，false表示删除失败
   */
  public boolean deleteShipmentOrder(List<Long> ids) {
    for (Long id : ids) {
      ShipmentOrder shipmentOrder = shipmentOrderMapper.selectById(id);
      if (shipmentOrder != null && shipmentOrder.getShipmentOrderStatus() != null
          && shipmentOrder.getShipmentOrderStatus() == 1) {
        throw new BusException(CodeEnum.WAREHOUSING_ORDER_ALL_READY);
      }
      QueryWrapper<ShipmentOrderDetail> queryWrapper = new QueryWrapper<>();
      queryWrapper.eq("shipment_order_id", id);
      shipmentOrderDetailMapper.delete(queryWrapper);
      shipmentOrderMapper.deleteById(id);
    }
    return true;
  }
  /**
   * 完成出库操作
   * 复杂的出库流程：校验库存、更新库存、记录流水等
   * @param id 出库单id
   * @return 操作结果
   */
  public boolean completeShipment(Long id){
    // 检验出库单
    ShipmentOrder shipmentOrder = this.getShipmentOrderById(id);
    if (shipmentOrder == null){
      throw new BusException(CodeEnum.WAREHOUSING_ORDER_NOT_EXIST);
    }
    if (shipmentOrder.getShipmentOrderStatus() == 1){
      throw new BusException(CodeEnum.WAREHOUSING_ORDER_ALL_READY);
    }
    // 合并出库单详情
    mergeShipmentOrderDetail(shipmentOrder);
    // 校验出库单详情
    validateShipmentOrderDetails(shipmentOrder);
    // 更新库存数据
    updateInventory(shipmentOrder);
    // 更新库存详情
    updateInventoryDetail(shipmentOrder);
    // 保存库存历史记录
    saveInventoryHistory(shipmentOrder);
    // 更新出库单状态
    shipmentOrder.setShipmentOrderStatus(1); // 已出库
    String userName = SecurityUtil.getUserName();
    shipmentOrder.setUpdateBy(userName);
    shipmentOrder.setUpdateTime(LocalDateTime.now());
    return shipmentOrderMapper.updateById(shipmentOrder) > 0;
  }

  /**
   * 合并出库单详情，按仓库+库区+SKU+库存详情ID
   * @param shipmentOrder 出库单
   */
  private void mergeShipmentOrderDetail(ShipmentOrder shipmentOrder){
    // 创建一个Map， key为仓库+库区+SKU+库存详情ID,value为出库单详情
    Map<String,ShipmentOrderDetail> detailMap = new HashMap<>();
    for (ShipmentOrderDetail orderDetail : shipmentOrder.getDetailList()) {
      String key = orderDetail.getWarehouseId() + "_" + orderDetail.getAreaId() + "_"
              + orderDetail.getSkuId() + "_" + orderDetail.getInventoryDetailId();
      if (detailMap.containsKey(key)){
        // 如果已存在相同物料，则累加数量
        detailMap.get(key).setQuantity(detailMap.get(key).getQuantity().add(orderDetail.getQuantity()));
      }else {
        // 如果不存在相同物料，则创建新的物料
        detailMap.put(key,orderDetail);
      }
    }
    shipmentOrder.setDetailList(new ArrayList<>(detailMap.values()));
  }

  /**
   * 校验出库单详情，检查库存是否充足
   * @param shipmentOrder 出库单
   */
  private void validateShipmentOrderDetails(ShipmentOrder shipmentOrder){
    // 是否有详情
    List<ShipmentOrderDetail> detailList = shipmentOrder.getDetailList();
    if (detailList == null || detailList.isEmpty()){
      throw new BusException(CodeEnum.WAREHOUSING_ORDER_DETAIL_ISNULL);
    }

    // 遍历详情，检查库存是否充足
    for (ShipmentOrderDetail orderDetail : detailList) {
      // 检查库存是否充足
      QueryWrapper<Inventory> inventoryQueryWrapper = new QueryWrapper<>();
      inventoryQueryWrapper.eq("warehouse_id",orderDetail.getWarehouseId())
              .eq("area_id",orderDetail.getAreaId())
              .eq("sku_id",orderDetail.getSkuId());
      Inventory inventory = inventoryMapper.selectOne(inventoryQueryWrapper);
      if (inventory == null || inventory.getQuantity().compareTo(orderDetail.getQuantity()) < 0){
        throw new BusException(CodeEnum.WAREHOUSING_INSUFFICIENT);
      }
      // 检查库存详情是否充足，出库时会选择出库哪个库存详情的库存，所以要检查库存详情是否充足
      InventoryDetail inventoryDetail = inventoryDetailMapper.selectById(orderDetail.getInventoryDetailId());
      if (inventoryDetail == null || inventoryDetail.getRemainQuantity().compareTo(orderDetail.getQuantity()) < 0){
        throw new BusException(CodeEnum.WAREHOUSING_INSUFFICIENT);
      }
    }
  }

  /**
   * 更新库存
   * @param shipmentOrder 出库单
   */
  private void updateInventory(ShipmentOrder shipmentOrder){
    List<ShipmentOrderDetail> detailList = shipmentOrder.getDetailList();
    for (ShipmentOrderDetail detail : detailList) {
      // 查询现有库存
      QueryWrapper<Inventory> inventoryQueryWrapper = new QueryWrapper<>();
      inventoryQueryWrapper.eq("warehouse_id",detail.getWarehouseId())
              .eq("area_id",detail.getAreaId())
              .eq("sku_id",detail.getSkuId());
      Inventory inventory = inventoryMapper.selectOne(inventoryQueryWrapper);
      // 更新库存数量
      if (inventory != null){
        inventory.setQuantity(inventory.getQuantity().subtract(detail.getQuantity()));
        String username = SecurityUtil.getUserName();
        inventory.setUpdateBy(username);
        inventory.setUpdateTime(LocalDateTime.now());
        inventoryMapper.updateById(inventory);
      }else {
        throw new BusException(CodeEnum.WAREHOUSING_INSUFFICIENT);
      }
    }
  }

  /**
   * 更新库存详情
   * @param shipmentOrder 出库单
   */
  private void updateInventoryDetail(ShipmentOrder shipmentOrder){
    List<ShipmentOrderDetail> detailList = shipmentOrder.getDetailList();
    for (ShipmentOrderDetail detail : detailList) {
      // 获取库存详情
      InventoryDetail inventoryDetail = inventoryDetailMapper.selectById(detail.getInventoryDetailId());
      // 更新库存详情数量
      inventoryDetail.setRemainQuantity(inventoryDetail.getRemainQuantity().subtract(detail.getQuantity()));
      String username = SecurityUtil.getUserName();
      inventoryDetail.setUpdateBy(username);
      inventoryDetail.setUpdateTime(LocalDateTime.now());
      inventoryDetailMapper.updateById(inventoryDetail);
    }
  }

  /**
   * 保存库存历史记录
   * @param shipmentOrder 出库单
   */
  private void saveInventoryHistory(ShipmentOrder shipmentOrder){
    List<ShipmentOrderDetail> detailList = shipmentOrder.getDetailList();
    for (ShipmentOrderDetail detail : detailList) {
      InventoryHistory inventoryHistory = new InventoryHistory();
      inventoryHistory.setOrderId(shipmentOrder.getId());
      inventoryHistory.setOrderType(2);
      inventoryHistory.setOrderNo(shipmentOrder.getShipmentOrderNo());
      inventoryHistory.setSkuId(detail.getSkuId());
      inventoryHistory.setWarehouseId(detail.getWarehouseId());
      inventoryHistory.setAreaId(detail.getAreaId());
      inventoryHistory.setQuantity(detail.getQuantity().negate());
      inventoryHistory.setAmount(detail.getAmount().negate());
      inventoryHistory.setProductionDate(detail.getProductionDate());
      inventoryHistory.setExpirationDate(detail.getExpirationDate());

      String username = SecurityUtil.getUserName();
      inventoryHistory.setCreateBy(username);
      inventoryHistory.setUpdateBy(username);
      inventoryHistory.setCreateTime(LocalDateTime.now());
      inventoryHistory.setUpdateTime(LocalDateTime.now());

      inventoryHistoryMapper.insert(inventoryHistory);
    }
  }

}
