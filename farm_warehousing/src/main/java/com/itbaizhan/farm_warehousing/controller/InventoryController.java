package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.Inventory;
import com.itbaizhan.farm_warehousing.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存控制层
 */
@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    /**
     * 分页查询库存
     *
     * @param pageNo      当前页码，兼容pageNum参数
     * @param pageNum     当前页码，兼容前端常用参数名
     * @param pageSize    每页显示条数，默认10
     * @param warehouseId 仓库ID，可选
     * @param areaId      库区ID，可选
     * @param itemName    物料名称，可选
     * @param itemNo      物料编码，可选
     * @param skuName     规格名称，可选
     * @param skuNo       规格编码，可选
     * @return 库存分页数据
     */
    @GetMapping("/list")
    public BaseResult<IPage<Inventory>> selectPage(
            @RequestParam(value = "pageNo", required = false) Integer pageNo,
            @RequestParam(value = "pageNum", required = false) Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "warehouseId", required = false) Long warehouseId,
            @RequestParam(value = "areaId", required = false) Long areaId,
            @RequestParam(value = "itemName", required = false) String itemName,
            @RequestParam(value = "itemNo", required = false) String itemNo,
            @RequestParam(value = "skuName", required = false) String skuName,
            @RequestParam(value = "skuNo", required = false) String skuNo
    ) {
        Integer currentPage = pageNo != null ? pageNo : (pageNum != null ? pageNum : 1);
        IPage<Inventory> inventoryIPage = inventoryService.selectPage(
                currentPage, pageSize, warehouseId, areaId, itemName, itemNo, skuName, skuNo
        );
        return BaseResult.ok(inventoryIPage);
    }
}
