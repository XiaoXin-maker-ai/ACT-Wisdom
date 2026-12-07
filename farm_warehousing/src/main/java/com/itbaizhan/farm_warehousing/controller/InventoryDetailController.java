package com.itbaizhan.farm_warehousing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.InventoryDetail;
import com.itbaizhan.farm_warehousing.service.InventoryDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存详情控制层
 */
@RestController
@RequestMapping("/inventoryDetail")
public class InventoryDetailController {
    @Autowired
    private InventoryDetailService inventoryDetailService;

    /**
     * 分页查询库存详情
     * @param pageNum 当前页码
     * @param pageSize 每页数量
     * @param warehouseId 仓库ID
     * @param areaId 库区ID
     * @param orderNo 入库单号，模糊查询
     * @param itemName 商品名称，模糊查询
     * @param itemNo 商品编号，模糊查询
     * @param skuName 规格名称，模糊查询
     * @param skuNo 规格编号，模糊查询
     * @param receiptDate 入库日期，格式为yyyy-MM-dd
     * @return 查询结果
     */
    @GetMapping("/list")
    public BaseResult<IPage<InventoryDetail>> selectPage(
            @RequestParam(value = "pageNum",defaultValue = "1")Integer pageNum,
            @RequestParam(value = "pageSize",defaultValue = "10")Integer pageSize,
            @RequestParam(value = "warehouseId",required = false) Long warehouseId,
            @RequestParam(value = "areaId",required = false)Long areaId,
            @RequestParam(value = "orderNo",required = false)String orderNo,
            @RequestParam(value = "itemName",required = false)String itemName,
            @RequestParam(value = "itemNo",required = false)String itemNo,
            @RequestParam(value = "skuName",required = false)String skuName,
            @RequestParam(value = "skuNo",required = false)String skuNo,
            @RequestParam(value = "receiptDate",required = false)String receiptDate
    ){
       IPage<InventoryDetail>inventoryDetailIPage= inventoryDetailService.selectPage(
               pageNum, pageSize, warehouseId, areaId, orderNo,
               itemName, itemNo, skuName, skuNo, receiptDate
       );
       return BaseResult.ok(inventoryDetailIPage);
    }

    /**
     * 根据ID查询库存详情
     * @param id 库存详情ID
     * @return 查询结果
     */
    @GetMapping("/getInventoryDetailById")
    public BaseResult<InventoryDetail> getInventoryDetailById(Long id){
        InventoryDetail inventoryDetail=inventoryDetailService.getInventoryDetailById(id);
        return BaseResult.ok(inventoryDetail);
    }
}
