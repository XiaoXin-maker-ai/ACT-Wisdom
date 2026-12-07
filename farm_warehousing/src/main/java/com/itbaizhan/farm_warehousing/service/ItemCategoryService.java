package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.exception.BusException;
import com.itbaizhan.farm_common.result.CodeEnum;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.Item;
import com.itbaizhan.farm_warehousing.entity.ItemCategory;
import com.itbaizhan.farm_warehousing.mapper.ItemCategoryMapper;
import com.itbaizhan.farm_warehousing.mapper.ItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物料类型服务类
 */
@Service
@Transactional
public class ItemCategoryService {
    @Autowired
    private ItemCategoryMapper itemCategoryMapper;
    @Autowired
    private ItemMapper itemMapper;

    /**
     * 分页查询物料类型
     *
     * @param page         当前页码
     * @param size         每页显示条数
     * @param categoryName 类型名称，可选
     * @param parentId     父类型ID，可选
     * @return 物料类型分页数据
     */
    public IPage<ItemCategory> findItemCategoryPage(int page, int size, String categoryName,
                                                     Long parentId) {
        Page<ItemCategory> pageObj = new Page<>(page, size);
        QueryWrapper<ItemCategory> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(categoryName)) {
            queryWrapper.like("category_name", categoryName);
        }

        if (parentId != null) {
            if (parentId == 0) {
                queryWrapper.and(wrapper -> wrapper.eq("parent_id", 0L).or().isNull("parent_id"));
            } else {
                queryWrapper.eq("parent_id", parentId);
            }
        }
        queryWrapper.orderByAsc("order_num");
        return itemCategoryMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询物料类型详情
     *
     * @param id 物料类型ID
     * @return 物料类型信息，不存在返回null
     */
    public ItemCategory findById(Long id) {

        return itemCategoryMapper.selectById(id);
    }

    /**
     * 新增物料类型
     *
     * @param itemCategory 物料类型信息
     * @return true成功，false失败
     */
    public boolean addItemCategory(ItemCategory itemCategory) {
        if (itemCategory.getParentId() == null) {
            itemCategory.setParentId(0L);
        }
        if (itemCategory.getOrderNum() == null) {
            itemCategory.setOrderNum(0);
        }
        // 如果没有父类型，则设置夫类型为0
        if(itemCategory.getParentId()==null){
            itemCategory.setParentId(0L);
        }

        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        itemCategory.setCreateBy(userName);
        itemCategory.setUpdateBy(userName);
        itemCategory.setCreateTime(now);
        itemCategory.setUpdateTime(now);
        return itemCategoryMapper.insert(itemCategory) > 0;
    }


    /**
     * 修改物料类型
     *
     * @param itemCategory 物料类型信息
     * @return true成功，false失败
     */
    public boolean updateItemCategory(ItemCategory itemCategory) {
        // 如果没有父类型，则设置夫类型为0
        if(itemCategory.getParentId()==null){
            itemCategory.setParentId(0L);
        }
        itemCategory.setUpdateBy(SecurityUtil.getUserName());
        itemCategory.setUpdateTime(LocalDateTime.now());
        return itemCategoryMapper.updateById(itemCategory) > 0;
    }

    /**
     * 删除物料类型,删除物料时，要递归删除其所有的子类型
     * 并且每次删除时都要检查该类型下是否有物料，如果有，则不允许删除
     * @param ids 物料类型ID列表
     * @return true成功，false失败
     */
    public boolean deleteItemCategory(List<Long> ids) {
        for(Long id : ids){
            deleteItemCategory(id);
        }
        return true;
    }

    /**
     * 递归删除该物料类型及其子物料类型
     * @param id
     */
    private void deleteItemCategory(Long id){
        //检查该类型下是否有物料
        QueryWrapper<Item>  queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_id", id);
        Long itemCount = itemMapper.selectCount(queryWrapper);
        if(itemCount>0){
            throw new BusException(CodeEnum.WAREHOUSING_CATEGORY_HAS_ITEM);
        }else{
            itemCategoryMapper.deleteById(id);
        }
        //查询该类型的子物料
        List<ItemCategory> childCategories= findByParentId(id);
        if(childCategories==null&&childCategories.isEmpty()){
            return;
        }
        //递归删除子类型
        for(ItemCategory itemCategory:childCategories){
            deleteItemCategory(itemCategory.getId());
        }
    }

    /**
     * 根据父类型ID查询物料类型
     *
     * @param parentId 父类型ID，0表示根类型
     * @return 物料类型列表
     */
    public List<ItemCategory> findByParentId(Long parentId) {
        QueryWrapper<ItemCategory> queryWrapper = new QueryWrapper<>();
        if (parentId == null || parentId == 0) {
            queryWrapper.and(wrapper -> wrapper.eq("parent_id", 0L).or().isNull("parent_id"));
        } else {
            queryWrapper.eq("parent_id", parentId);
        }
        queryWrapper.orderByAsc("order_num");
        return itemCategoryMapper.selectList(queryWrapper);
    }
}
