package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_warehousing.entity.InventoryHistory;
import com.itbaizhan.farm_warehousing.mapper.InventoryHistoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 库存历史服务
 */
@Service
@Transactional
public class InventoryHistoryService {

    @Autowired
    private InventoryHistoryMapper inventoryHistoryMapper;

    /**
     * 分页查询库存历史
     *
     * @param pageNo      当前页码
     * @param pageSize    每页显示条数
     * @param warehouseId 仓库ID，可选
     * @param areaId      库区ID，可选
     * @param itemName    物料名称，可选
     * @param itemNo      物料编码，可选
     * @param skuName     规格名称，可选
     * @param skuNo       规格编码，可选
     * @param orderType   操作类型，可选
     * @param orderNo     操作单号，可选
     * @return 库存历史分页数据
     */
    public IPage<InventoryHistory> selectPage(Integer pageNo, Integer pageSize, Long warehouseId, Long areaId,
                                              String itemName, String itemNo, String skuName, String skuNo,
                                              Integer orderType, String orderNo) {
        Page<InventoryHistory> page = new Page<>(pageNo, pageSize);
        return inventoryHistoryMapper.selectInventoryHistoryPage(
                page, warehouseId, areaId, itemName, itemNo, skuName, skuNo, orderType, orderNo
        );
    }
}
