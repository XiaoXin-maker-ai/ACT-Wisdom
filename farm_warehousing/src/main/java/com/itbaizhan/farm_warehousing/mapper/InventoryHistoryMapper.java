package com.itbaizhan.farm_warehousing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_warehousing.entity.InventoryHistory;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 库存历史记录Mapper
 */
public interface InventoryHistoryMapper extends BaseMapper<InventoryHistory> {

    /**
     * 分页查询库存历史，并关联仓库、库区、物料和规格信息
     *
     * @param page        分页参数
     * @param warehouseId 仓库ID，可选
     * @param areaId      库区ID，可选
     * @param itemName    物料名称，可选，模糊查询
     * @param itemNo      物料编码，可选，模糊查询
     * @param skuName     规格名称，可选，模糊查询
     * @param skuNo       规格编码，可选，模糊查询
     * @param orderType   操作类型，可选
     * @param orderNo     操作单号，可选，模糊查询
     * @return 库存历史分页数据
     */
    @Select({
            "<script>",
            "SELECT h.*, item.id AS item_id, warehouse.warehouse_name, area.area_name,",
            "item.item_name, item.item_code AS item_no, sku.sku_name, sku.sku_code AS sku_no",
            "FROM wh_inventory_history h",
            "LEFT JOIN wh_warehouse warehouse ON warehouse.id = h.warehouse_id",
            "LEFT JOIN wh_area area ON area.id = h.area_id",
            "LEFT JOIN wh_item_sku sku ON sku.id = h.sku_id",
            "LEFT JOIN wh_item item ON item.id = sku.item_id",
            "<where>",
            "<if test='warehouseId != null'> AND h.warehouse_id = #{warehouseId}</if>",
            "<if test='areaId != null'> AND h.area_id = #{areaId}</if>",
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
            "<if test='orderType != null'> AND h.order_type = #{orderType}</if>",
            "<if test='orderNo != null and orderNo != \"\"'>",
            "AND h.order_no LIKE CONCAT('%', #{orderNo}, '%')",
            "</if>",
            "</where>",
            "ORDER BY h.create_time DESC, h.id DESC",
            "</script>"
    })
    IPage<InventoryHistory> selectInventoryHistoryPage(
            Page<InventoryHistory> page,
            @Param("warehouseId") Long warehouseId,
            @Param("areaId") Long areaId,
            @Param("itemName") String itemName,
            @Param("itemNo") String itemNo,
            @Param("skuName") String skuName,
            @Param("skuNo") String skuNo,
            @Param("orderType") Integer orderType,
            @Param("orderNo") String orderNo
    );
}
