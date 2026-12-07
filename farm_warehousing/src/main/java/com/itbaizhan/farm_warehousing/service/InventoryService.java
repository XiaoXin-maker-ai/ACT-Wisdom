package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_warehousing.entity.Inventory;
import com.itbaizhan.farm_warehousing.mapper.InventoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 库存服务
 */
@Service
@Transactional
public class InventoryService {

    @Autowired
    private InventoryMapper inventoryMapper;

    /**
     * 分页查询库存
     *
     * @param pageNo      当前页码
     * @param pageSize    每页显示条数
     * @param warehouseId 仓库ID，可选
     * @param areaId      库区ID，可选
     * @param itemName    物料名称，可选
     * @param itemNo      物料编码，可选
     * @param skuName     规格名称，可选
     * @param skuNo       规格编码，可选
     * @return 库存分页数据
     */
    public IPage<Inventory> selectPage(Integer pageNo, Integer pageSize, Long warehouseId, Long areaId,
                                       String itemName, String itemNo, String skuName, String skuNo) {
        Page<Inventory> page = new Page<>(pageNo, pageSize);
        return inventoryMapper.selectInventoryPage(
                page, warehouseId, areaId, itemName, itemNo, skuName, skuNo
        );
    }
}
