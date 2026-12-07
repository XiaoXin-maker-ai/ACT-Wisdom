package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.MovementOrderDetail;
import com.itbaizhan.farm_warehousing.mapper.MovementOrderDetailMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 移库单详情服务类
 */
@Service
@Transactional
public class MovementOrderDetailService {

  @Autowired
  private MovementOrderDetailMapper movementOrderDetailMapper;

  /**
   * 分页查询移库单详情列表
   *
   * @param pageNum        当前页码
   * @param pageSize       每页显示条数
   * @param movementOrderId 移库单ID，可选
   * @return 移库单详情分页数据
   */
  public IPage<MovementOrderDetail> selectMovementOrderDetailPage(Integer pageNum, Integer pageSize,
                                                                  Long movementOrderId) {
    Page<MovementOrderDetail> page = new Page<>(pageNum, pageSize);
    QueryWrapper<MovementOrderDetail> queryWrapper = new QueryWrapper<>();
    if (movementOrderId != null) {
      queryWrapper.eq("movement_order_id", movementOrderId);
    }
    queryWrapper.orderByAsc("id");
    return movementOrderDetailMapper.selectPage(page, queryWrapper);
  }

  /**
   * 根据ID查询移库单详情
   *
   * @param id 移库单详情ID
   * @return 移库单详情信息
   */
  public MovementOrderDetail getMovementOrderDetailById(Long id) {
    return movementOrderDetailMapper.selectById(id);
  }

  /**
   * 新增移库单详情
   *
   * @param movementOrderDetail 移库单详情信息
   * @return true表示新增成功，false表示新增失败
   */
  public boolean addMovementOrderDetail(MovementOrderDetail movementOrderDetail) {
    String userName = SecurityUtil.getUserName();
    LocalDateTime now = LocalDateTime.now();
    movementOrderDetail.setCreateBy(userName);
    movementOrderDetail.setUpdateBy(userName);
    movementOrderDetail.setCreateTime(now);
    movementOrderDetail.setUpdateTime(now);
    return movementOrderDetailMapper.insert(movementOrderDetail) > 0;
  }

  /**
   * 修改移库单详情
   *
   * @param movementOrderDetail 移库单详情信息
   * @return true表示修改成功，false表示修改失败
   */
  public boolean updateMovementOrderDetail(MovementOrderDetail movementOrderDetail) {
    movementOrderDetail.setUpdateBy(SecurityUtil.getUserName());
    movementOrderDetail.setUpdateTime(LocalDateTime.now());
    return movementOrderDetailMapper.updateById(movementOrderDetail) > 0;
  }

  /**
   * 批量删除移库单详情
   *
   * @param ids 移库单详情ID列表
   * @return true表示删除成功，false表示删除失败
   */
  public boolean deleteMovementOrderDetail(List<Long> ids) {
    return movementOrderDetailMapper.deleteBatchIds(ids) > 0;
  }
}
