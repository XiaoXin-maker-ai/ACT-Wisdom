package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_plant.entity.MaterialType;
import com.itbaizhan.farm_plant.mapper.MaterialTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 农资类别服务类
 */
@Service
@Transactional
public class MaterialTypeService {

    @Autowired
    private MaterialTypeMapper materialTypeMapper;

    /**
     * 分页查询农资类别
     *
     * @param page             当前页码
     * @param size             每页显示条数
     * @param materialTypeName 农资类别名称，可选，模糊查询
     * @param status           状态，可选
     * @return 农资类别分页数据
     */
    public IPage<MaterialType> findMaterialTypePage(int page, int size,
                                                    String materialTypeName, String status) {
        Page<MaterialType> pageObj = new Page<>(page, size);
        QueryWrapper<MaterialType> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(materialTypeName)) {
            queryWrapper.like("material_type_name", materialTypeName);
        }
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByAsc("order_num", "material_type_id");
        return materialTypeMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询农资类别详情
     *
     * @param id 农资类别ID
     * @return 农资类别信息，不存在返回null
     */
    public MaterialType findById(Long id) {
        return materialTypeMapper.selectById(id);
    }

    /**
     * 新增农资类别
     *
     * @param materialType 农资类别信息
     * @return true成功，false失败
     */
    public boolean addMaterialType(MaterialType materialType) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        materialType.setCreateBy(userName);
        materialType.setUpdateBy(userName);
        materialType.setCreateTime(now);
        materialType.setUpdateTime(now);
        return materialTypeMapper.insert(materialType) > 0;
    }

    /**
     * 修改农资类别
     *
     * @param materialType 农资类别信息
     * @return true成功，false失败
     */
    public boolean updateMaterialType(MaterialType materialType) {
        materialType.setUpdateBy(SecurityUtil.getUserName());
        materialType.setUpdateTime(LocalDateTime.now());
        return materialTypeMapper.updateById(materialType) > 0;
    }

    /**
     * 批量删除农资类别
     *
     * @param ids 农资类别ID列表
     * @return true成功，false失败
     */
    public boolean deleteMaterialType(List<Long> ids) {
        return materialTypeMapper.deleteBatchIds(ids) > 0;
    }
}
