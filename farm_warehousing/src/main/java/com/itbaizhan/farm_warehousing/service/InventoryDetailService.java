package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_warehousing.entity.InventoryDetail;
import com.itbaizhan.farm_warehousing.mapper.InventoryDetailMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 库存详情服务
 */
@Service
@Transactional
public class InventoryDetailService {
    @Autowired
    private InventoryDetailMapper inventoryDetailMapper;

    /**
     * 分页查询库存详情
     *
     * @param pageNo   页码
     * @param pageSize 每页数量
     * @param warehouseId 仓库ID
     * @param areaId   库区ID
     * @param orderNo 入库单号，模糊查询
     * @return 查询结果
     */
    public IPage<InventoryDetail> selectPage(Integer pageNo, Integer pageSize, Long warehouseId, Long areaId, String orderNo){
        Page<InventoryDetail> page = new Page<>(pageNo,pageSize);
        QueryWrapper<InventoryDetail> queryWrapper = new QueryWrapper<>();
        if(warehouseId!=null){
            queryWrapper.eq("warehouse_id",warehouseId);
        }
        if(areaId!=null){
            queryWrapper.eq("area_id",areaId);
        }
        if(StringUtils.isNotBlank(orderNo)){
            queryWrapper.like("order_no",orderNo);
        }
        queryWrapper.orderByDesc("create_time");
        return inventoryDetailMapper.selectPage(page,queryWrapper);
    }

    /**
     * 分页查询库存详情
     *
     * @param pageNo      当前页码
     * @param pageSize    每页显示条数
     * @param warehouseId 仓库ID，可选
     * @param areaId      库区ID，可选
     * @param orderNo     入库单号，可选
     * @param itemName    物料名称，可选
     * @param itemNo      物料编码，可选
     * @param skuName     规格名称，可选
     * @param skuNo       规格编码，可选
     * @param receiptDate 入库日期，可选，格式为yyyy-MM-dd
     * @return 库存详情分页数据
     */
    public IPage<InventoryDetail> selectPage(Integer pageNo, Integer pageSize, Long warehouseId, Long areaId,
                                             String orderNo, String itemName, String itemNo,
                                             String skuName, String skuNo, String receiptDate) {
        Page<InventoryDetail> page = new Page<>(pageNo, pageSize);
        return inventoryDetailMapper.selectInventoryDetailPage(
                page, warehouseId, areaId, orderNo, itemName, itemNo, skuName, skuNo, receiptDate
        );
    }

    /**
     * 根据ID查询库存详情
     * @param id 库存详情ID
     * @return 查询结果
     */
    public InventoryDetail getInventoryDetailById(Long id){
        return inventoryDetailMapper.selectById(id);
    }
}
