package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.CheckOrderDetail;
import com.itbaizhan.farm_warehousing.mapper.CheckOrderDetailMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 盘库单详情服务类
 */
@Service
@Transactional
public class CheckOrderDetailService {

  @Autowired
  private CheckOrderDetailMapper checkOrderDetailMapper;

  /**
   * 分页查询盘库单详情列表
   *
   * @param pageNum      当前页码
   * @param pageSize     每页显示条数
   * @param checkOrderId 盘库单ID，可选
   * @return 盘库单详情分页数据
   */
  public IPage<CheckOrderDetail> selectCheckOrderDetailPage(Integer pageNum, Integer pageSize,
                                                            Long checkOrderId) {
    Page<CheckOrderDetail> page = new Page<>(pageNum, pageSize);
    QueryWrapper<CheckOrderDetail> queryWrapper = new QueryWrapper<>();
    if (checkOrderId != null) {
      queryWrapper.eq("check_order_id", checkOrderId);
    }
    queryWrapper.orderByAsc("id");
    return checkOrderDetailMapper.selectPage(page, queryWrapper);
  }

  /**
   * 根据ID查询盘库单详情
   *
   * @param id 盘库单详情ID
   * @return 盘库单详情信息
   */
  public CheckOrderDetail getCheckOrderDetailById(Long id) {
    return checkOrderDetailMapper.selectById(id);
  }

  /**
   * 新增盘库单详情
   *
   * @param checkOrderDetail 盘库单详情信息
   * @return true表示新增成功，false表示新增失败
   */
  public boolean addCheckOrderDetail(CheckOrderDetail checkOrderDetail) {
    String userName = SecurityUtil.getUserName();
    LocalDateTime now = LocalDateTime.now();
    checkOrderDetail.setCreateBy(userName);
    checkOrderDetail.setUpdateBy(userName);
    checkOrderDetail.setCreateTime(now);
    checkOrderDetail.setUpdateTime(now);
    return checkOrderDetailMapper.insert(checkOrderDetail) > 0;
  }

  /**
   * 修改盘库单详情
   *
   * @param checkOrderDetail 盘库单详情信息
   * @return true表示修改成功，false表示修改失败
   */
  public boolean updateCheckOrderDetail(CheckOrderDetail checkOrderDetail) {
    checkOrderDetail.setUpdateBy(SecurityUtil.getUserName());
    checkOrderDetail.setUpdateTime(LocalDateTime.now());
    return checkOrderDetailMapper.updateById(checkOrderDetail) > 0;
  }

  /**
   * 批量删除盘库单详情
   *
   * @param ids 盘库单详情ID列表
   * @return true表示删除成功，false表示删除失败
   */
  public boolean deleteCheckOrderDetail(List<Long> ids) {
    return checkOrderDetailMapper.deleteBatchIds(ids) > 0;
  }
}
