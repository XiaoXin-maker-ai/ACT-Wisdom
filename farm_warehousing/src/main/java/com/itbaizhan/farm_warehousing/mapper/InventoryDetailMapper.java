package com.itbaizhan.farm_warehousing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_warehousing.entity.InventoryDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 库存详情Mapper
 */
public interface InventoryDetailMapper extends BaseMapper<InventoryDetail> {

    /**
     * 分页查询库存详情，并关联仓库、库区、物料和规格信息
     *
     * @param page        分页参数
     * @param warehouseId 仓库ID，可选
     * @param areaId      库区ID，可选
     * @param orderNo     入库单号，可选，模糊查询
     * @param itemName    物料名称，可选，模糊查询
     * @param itemNo      物料编码，可选，模糊查询
     * @param skuName     规格名称，可选，模糊查询
     * @param skuNo       规格编码，可选，模糊查询
     * @param receiptDate 入库日期，可选，格式为yyyy-MM-dd
     * @return 库存详情分页数据
     */
    @Select({
            "<script>",
            "SELECT d.*, item.id AS item_id, warehouse.warehouse_name, area.area_name,",
            "item.item_name, item.item_code AS item_no, sku.sku_name, sku.sku_code AS sku_no,",
            "d.create_time AS receipt_date",
            "FROM wh_inventory_detail d",
            "LEFT JOIN wh_warehouse warehouse ON warehouse.id = d.warehouse_id",
            "LEFT JOIN wh_area area ON area.id = d.area_id",
            "LEFT JOIN wh_item_sku sku ON sku.id = d.sku_id",
            "LEFT JOIN wh_item item ON item.id = sku.item_id",
            "<where>",
            "<if test='warehouseId != null'> AND d.warehouse_id = #{warehouseId}</if>",
            "<if test='areaId != null'> AND d.area_id = #{areaId}</if>",
            "<if test='orderNo != null and orderNo != \"\"'>",
            "AND d.order_no LIKE CONCAT('%', #{orderNo}, '%')",
            "</if>",
            "<if test='itemName != null and itemName != \"\"'>",
            "AND item.item_name LIKE CONCAT('%', #{itemName}, '%')",
            "</if>",
            "<if test='itemNo != null and itemNo != \"\"'>",
            "AND item.item_code LIKE CONCAT('%', #{itemNo}, '%')",
            "</if>",
            "<if test='skuName != null and skuName != \"\"'>",
            "AND sku.sku_name LIKE CONCAT('%', #{skuName}, '%')",
            "</if>",
            "<if test='skuNo != null and skuNo != \"\"'>",
            "AND sku.sku_code LIKE CONCAT('%', #{skuNo}, '%')",
            "</if>",
            "<if test='receiptDate != null and receiptDate != \"\"'>",
            "AND DATE(d.create_time) = #{receiptDate}",
            "</if>",
            "</where>",
            "ORDER BY d.create_time DESC, d.id DESC",
            "</script>"
    })
    IPage<InventoryDetail> selectInventoryDetailPage(
            Page<InventoryDetail> page,
            @Param("warehouseId") Long warehouseId,
            @Param("areaId") Long areaId,
            @Param("orderNo") String orderNo,
            @Param("itemName") String itemName,
            @Param("itemNo") String itemNo,
            @Param("skuName") String skuName,
            @Param("skuNo") String skuNo,
            @Param("receiptDate") String receiptDate
    );
}
