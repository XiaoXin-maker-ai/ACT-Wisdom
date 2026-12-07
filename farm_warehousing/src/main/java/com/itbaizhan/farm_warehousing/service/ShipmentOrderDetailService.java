package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.ShipmentOrderDetail;
import com.itbaizhan.farm_warehousing.mapper.ShipmentOrderDetailMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 出库单详情服务类
 */
@Service
@Transactional
public class ShipmentOrderDetailService {

  @Autowired
  private ShipmentOrderDetailMapper shipmentOrderDetailMapper;

  /**
   * 分页查询出库单详情列表
   *
   * @param pageNum         当前页码
   * @param pageSize        每页显示条数
   * @param shipmentOrderId 出库单ID，可选
   * @return 出库单详情分页数据
   */
  public IPage<ShipmentOrderDetail> selectShipmentOrderDetailPage(Integer pageNum, Integer pageSize,
                                                                  Long shipmentOrderId) {
    Page<ShipmentOrderDetail> page = new Page<>(pageNum, pageSize);
    QueryWrapper<ShipmentOrderDetail> queryWrapper = new QueryWrapper<>();
    if (shipmentOrderId != null) {
      queryWrapper.eq("shipment_order_id", shipmentOrderId);
    }
    queryWrapper.orderByAsc("id");
    return shipmentOrderDetailMapper.selectPage(page, queryWrapper);
  }

  /**
   * 根据ID查询出库单详情
   *
   * @param id 出库单详情ID
   * @return 出库单详情信息
   */
  public ShipmentOrderDetail getShipmentOrderDetailById(Long id) {
    return shipmentOrderDetailMapper.selectById(id);
  }

  /**
   * 新增出库单详情
   *
   * @param shipmentOrderDetail 出库单详情信息
   * @return true表示新增成功，false表示新增失败
   */
  public boolean addShipmentOrderDetail(ShipmentOrderDetail shipmentOrderDetail) {
    String userName = SecurityUtil.getUserName();
    LocalDateTime now = LocalDateTime.now();
    shipmentOrderDetail.setCreateBy(userName);
    shipmentOrderDetail.setUpdateBy(userName);
    shipmentOrderDetail.setCreateTime(now);
    shipmentOrderDetail.setUpdateTime(now);
    return shipmentOrderDetailMapper.insert(shipmentOrderDetail) > 0;
  }

  /**
   * 修改出库单详情
   *
   * @param shipmentOrderDetail 出库单详情信息
   * @return true表示修改成功，false表示修改失败
   */
  public boolean updateShipmentOrderDetail(ShipmentOrderDetail shipmentOrderDetail) {
    shipmentOrderDetail.setUpdateBy(SecurityUtil.getUserName());
    shipmentOrderDetail.setUpdateTime(LocalDateTime.now());
    return shipmentOrderDetailMapper.updateById(shipmentOrderDetail) > 0;
  }

  /**
   * 批量删除出库单详情
   *
   * @param ids 出库单详情ID列表
   * @return true表示删除成功，false表示删除失败
   */
  public boolean deleteShipmentOrderDetail(List<Long> ids) {
    return shipmentOrderDetailMapper.deleteBatchIds(ids) > 0;
  }
}
