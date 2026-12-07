package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.ItemSku;
import com.itbaizhan.farm_warehousing.mapper.ItemSkuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物料规格服务类
 */
@Service
@Transactional
public class ItemSkuService {
    @Autowired
    private ItemSkuMapper itemSkuMapper;

    /**
     * 分页查询物料规格
     *
     * @param page       当前页码
     * @param size       每页显示条数
     * @param itemId     物料ID，可选
     * @param categoryId 物料类型ID，可选
     * @param itemName   物料名称，可选
     * @param skuName    规格名称，可选
     * @param skuCode    规格编码，可选
     * @return 物料规格分页数据
     */
    public IPage<ItemSku> findItemSkuPage(int page, int size, Long itemId, Long categoryId,
                                          String itemName, String skuName, String skuCode) {
        Page<ItemSku> pageObj = new Page<>(page, size);
        QueryWrapper<ItemSku> queryWrapper = new QueryWrapper<>();
        if (itemId != null) {
            queryWrapper.eq("item_id", itemId);
        }
        if (categoryId != null) {
            queryWrapper.apply("item_id IN (SELECT id FROM wh_item WHERE category_id = {0})", categoryId);
        }
        if (StringUtils.isNotBlank(itemName)) {
            queryWrapper.apply(
                    "item_id IN (SELECT id FROM wh_item WHERE item_name LIKE CONCAT('%', {0}, '%'))",
                    itemName
            );
        }
        if (StringUtils.isNotBlank(skuName)) {
            queryWrapper.like("sku_name", skuName);
        }
        if (StringUtils.isNotBlank(skuCode)) {
            queryWrapper.like("sku_code", skuCode);
        }
        queryWrapper.orderByDesc("id");
        return itemSkuMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询物料规格详情
     *
     * @param id 物料规格ID
     * @return 物料规格信息，不存在返回null
     */
    public ItemSku findById(Long id) {
        return itemSkuMapper.selectById(id);
    }

    /**
     * 新增物料规格
     *
     * @param itemSku 物料规格信息
     * @return true成功，false失败
     */
    public boolean addItemSku(ItemSku itemSku) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        itemSku.setCreateBy(userName);
        itemSku.setUpdateBy(userName);
        itemSku.setCreateTime(now);
        itemSku.setUpdateTime(now);
        return itemSkuMapper.insert(itemSku) > 0;
    }

    /**
     * 修改物料规格
     *
     * @param itemSku 物料规格信息
     * @return true成功，false失败
     */
    public boolean updateItemSku(ItemSku itemSku) {
        itemSku.setUpdateBy(SecurityUtil.getUserName());
        itemSku.setUpdateTime(LocalDateTime.now());
        return itemSkuMapper.updateById(itemSku) > 0;
    }

    /**
     * 删除物料规格
     *
     * @param ids 物料规格ID列表
     * @return true成功，false失败
     */
    public boolean deleteItemSku(List<Long> ids) {
        return itemSkuMapper.deleteBatchIds(ids) > 0;
    }
}
