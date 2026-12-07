package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.ItemBrand;
import com.itbaizhan.farm_warehousing.mapper.ItemBrandMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物料品牌服务类
 */
@Service
@Transactional
public class ItemBrandService {
    @Autowired
    private ItemBrandMapper itemBrandMapper;

    /**
     * 分页查询物料品牌
     *
     * @param page      当前页码
     * @param size      每页显示条数
     * @param brandName 品牌名称，可选
     * @return 物料品牌分页数据
     */
    public IPage<ItemBrand> findItemBrandPage(int page, int size, String brandName) {
        Page<ItemBrand> pageObj = new Page<>(page, size);
        QueryWrapper<ItemBrand> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(brandName)) {
            queryWrapper.like("brand_name", brandName);
        }
        queryWrapper.orderByDesc("id");
        return itemBrandMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询物料品牌详情
     *
     * @param id 物料品牌ID
     * @return 物料品牌信息，不存在返回null
     */
    public ItemBrand findById(Long id) {
        return itemBrandMapper.selectById(id);
    }

    /**
     * 新增物料品牌
     *
     * @param itemBrand 物料品牌信息
     * @return true成功，false失败
     */
    public boolean addItemBrand(ItemBrand itemBrand) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        itemBrand.setCreateBy(userName);
        itemBrand.setUpdateBy(userName);
        itemBrand.setCreateTime(now);
        itemBrand.setUpdateTime(now);
        return itemBrandMapper.insert(itemBrand) > 0;
    }

    /**
     * 修改物料品牌
     *
     * @param itemBrand 物料品牌信息
     * @return true成功，false失败
     */
    public boolean updateItemBrand(ItemBrand itemBrand) {
        itemBrand.setUpdateBy(SecurityUtil.getUserName());
        itemBrand.setUpdateTime(LocalDateTime.now());
        return itemBrandMapper.updateById(itemBrand) > 0;
    }

    /**
     * 删除物料品牌
     *
     * @param ids 物料品牌ID列表
     * @return true成功，false失败
     */
    public boolean deleteItemBrand(List<Long> ids) {
        return itemBrandMapper.deleteBatchIds(ids) > 0;
    }
}
