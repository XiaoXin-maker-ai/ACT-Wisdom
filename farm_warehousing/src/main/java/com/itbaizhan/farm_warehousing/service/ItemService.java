package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.Item;
import com.itbaizhan.farm_warehousing.mapper.ItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物料服务类
 */
@Service
@Transactional
public class ItemService {
    @Autowired
    private ItemMapper itemMapper;

    /**
     * 分页查询物料
     *
     * @param page         当前页码
     * @param size         每页显示条数
     * @param itemName     物料名称，可选
     * @param itemCode     物料编码，可选
     * @param categoryId   物料类型ID，可选
     * @param itemCategory 物料类型ID，兼容前端参数名
     * @param brandId      品牌ID，可选
     * @param itemBrand    品牌ID，兼容前端参数名
     * @return 物料分页数据
     */
    public IPage<Item> findItemPage(int page, int size, String itemName, String itemCode,
                                    Long categoryId, Long itemCategory, Long brandId, Long itemBrand) {
        Page<Item> pageObj = new Page<>(page, size);
        QueryWrapper<Item> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(itemName)) {
            queryWrapper.like("item_name", itemName);
        }
        if (StringUtils.isNotBlank(itemCode)) {
            queryWrapper.like("item_code", itemCode);
        }
        Long categoryFilter = categoryId != null ? categoryId : itemCategory;
        if (categoryFilter != null) {
            queryWrapper.eq("category_id", categoryFilter);
        }
        Long brandFilter = brandId != null ? brandId : itemBrand;
        if (brandFilter != null) {
            queryWrapper.eq("item_brand", brandFilter);
        }
        queryWrapper.orderByAsc("id");
        return itemMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询物料详情
     *
     * @param id 物料ID
     * @return 物料信息，不存在返回null
     */
    public Item findById(Long id) {
        return itemMapper.selectById(id);
    }

    /**
     * 新增物料
     *
     * @param item 物料信息
     * @return true成功，false失败
     */
    public boolean addItem(Item item) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        item.setCreateBy(userName);
        item.setUpdateBy(userName);
        item.setCreateTime(now);
        item.setUpdateTime(now);
        return itemMapper.insert(item) > 0;
    }

    /**
     * 修改物料
     *
     * @param item 物料信息
     * @return true成功，false失败
     */
    public boolean updateItem(Item item) {
        item.setUpdateBy(SecurityUtil.getUserName());
        item.setUpdateTime(LocalDateTime.now());
        return itemMapper.updateById(item) > 0;
    }

    /**
     * 删除物料
     *
     * @param ids 物料ID列表
     * @return true成功，false失败
     */
    public boolean deleteItem(List<Long> ids) {
        //删除物料规格
        for(Long id : ids){
            QueryWrapper<Item> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("item_id", id);
            itemMapper.delete(queryWrapper);
        }
        return itemMapper.deleteBatchIds(ids) > 0;
    }
}
