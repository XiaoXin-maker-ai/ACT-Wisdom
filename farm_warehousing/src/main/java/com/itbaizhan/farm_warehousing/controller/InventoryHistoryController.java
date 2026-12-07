package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.InventoryHistory;
import com.itbaizhan.farm_warehousing.service.InventoryHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存历史控制层
 */
@RestController
@RequestMapping("/inventoryHistory")
public class InventoryHistoryController {

    @Autowired
    private InventoryHistoryService inventoryHistoryService;

    /**
     * 分页查询库存历史
     *
     * @param pageNum     当前页码，默认1
     * @param pageSize    每页显示条数，默认10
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
    @GetMapping("/list")
    public BaseResult<IPage<InventoryHistory>> selectPage(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "warehouseId", required = false) Long warehouseId,
            @RequestParam(value = "areaId", required = false) Long areaId,
            @RequestParam(value = "itemName", required = false) String itemName,
            @RequestParam(value = "itemNo", required = false) String itemNo,
            @RequestParam(value = "skuName", required = false) String skuName,
            @RequestParam(value = "skuNo", required = false) String skuNo,
            @RequestParam(value = "orderType", required = false) Integer orderType,
            @RequestParam(value = "orderNo", required = false) String orderNo
    ) {
        IPage<InventoryHistory> inventoryHistoryIPage = inventoryHistoryService.selectPage(
                pageNum, pageSize, warehouseId, areaId, itemName, itemNo, skuName, skuNo, orderType, orderNo
        );
        return BaseResult.ok(inventoryHistoryIPage);
    }
}
