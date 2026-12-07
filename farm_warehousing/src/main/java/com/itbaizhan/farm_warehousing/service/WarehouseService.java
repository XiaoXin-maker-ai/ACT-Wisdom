package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.Warehouse;
import com.itbaizhan.farm_warehousing.mapper.WarehouseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 仓库服务类
 */
@Service
@Transactional
public class WarehouseService {
    @Autowired
    private WarehouseMapper warehouseMapper;

    /**
     * 分页查询仓库
     *
     * @param page          当前页码
     * @param size          每页显示条数
     * @param warehouseName 仓库名称，可选
     * @param warehouseCode 仓库编号，可选
     * @return 仓库分页数据
     */
    public IPage<Warehouse> findWarehousePage(int page, int size, String warehouseName, String warehouseCode) {
        Page<Warehouse> pageObj = new Page<>(page, size);
        QueryWrapper<Warehouse> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(warehouseName)) {
            queryWrapper.like("warehouse_name", warehouseName);
        }
        if (StringUtils.isNotBlank(warehouseCode)) {
            queryWrapper.like("warehouse_code", warehouseCode);
        }
        queryWrapper.orderByAsc("order_num").orderByAsc("id");
        return warehouseMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询仓库详情
     *
     * @param id 仓库ID
     * @return 仓库信息，不存在返回null
     */
    public Warehouse findById(Long id) {
        return warehouseMapper.selectById(id);
    }

    /**
     * 新增仓库
     *
     * @param warehouse 仓库信息
     * @return true成功，false失败
     */
    public boolean addWarehouse(Warehouse warehouse) {
        if (warehouse.getOrderNum() == null) {
            warehouse.setOrderNum(0L);
        }
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        warehouse.setCreateBy(userName);
        warehouse.setUpdateBy(userName);
        warehouse.setCreateTime(now);
        warehouse.setUpdateTime(now);
        return warehouseMapper.insert(warehouse) > 0;
    }

    /**
     * 修改仓库
     *
     * @param warehouse 仓库信息
     * @return true成功，false失败
     */
    public boolean updateWarehouse(Warehouse warehouse) {
        warehouse.setUpdateBy(SecurityUtil.getUserName());
        warehouse.setUpdateTime(LocalDateTime.now());
        return warehouseMapper.updateById(warehouse) > 0;
    }

    /**
     * 删除仓库
     *
     * @param ids 仓库ID列表
     * @return true成功，false失败
     */
    public boolean deleteWarehouse(List<Long> ids) {
        return warehouseMapper.deleteBatchIds(ids) > 0;
    }
}
