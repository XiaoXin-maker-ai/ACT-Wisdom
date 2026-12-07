package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_plant.entity.Material;
import com.itbaizhan.farm_plant.mapper.MaterialMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 农资信息服务类
 */
@Service
@Transactional
public class MaterialService {

    @Autowired
    private MaterialMapper materialMapper;

    /**
     * 分页查询农资信息
     *
     * @param page           当前页码
     * @param size           每页显示条数
     * @param materialTypeId 农资类别ID，可选
     * @param materialCode   农资编码，可选，模糊查询
     * @param materialName   农资名称，可选，模糊查询
     * @return 农资信息分页数据
     */
    public IPage<Material> findMaterialPage(int page, int size, Long materialTypeId,
                                            String materialCode, String materialName) {
        Page<Material> pageObj = new Page<>(page, size);
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        if (materialTypeId != null) {
            queryWrapper.eq("material_type_id", materialTypeId);
        }
        if (StringUtils.isNotBlank(materialCode)) {
            queryWrapper.like("material_code", materialCode);
        }
        if (StringUtils.isNotBlank(materialName)) {
            queryWrapper.like("material_name", materialName);
        }
        queryWrapper.orderByAsc("material_id");
        return materialMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询农资信息详情
     *
     * @param id 农资ID
     * @return 农资信息，不存在返回null
     */
    public Material findById(Long id) {
        return materialMapper.selectById(id);
    }

    /**
     * 新增农资信息
     *
     * @param material 农资信息
     * @return true成功，false失败
     */
    public boolean addMaterial(Material material) {
        LocalDateTime now = LocalDateTime.now();
        material.setCreateTime(now);
        material.setUpdateTime(now);
        return materialMapper.insert(material) > 0;
    }

    /**
     * 修改农资信息
     *
     * @param material 农资信息
     * @return true成功，false失败
     */
    public boolean updateMaterial(Material material) {
        material.setUpdateTime(LocalDateTime.now());
        return materialMapper.updateById(material) > 0;
    }

    /**
     * 批量删除农资信息
     *
     * @param ids 农资ID列表
     * @return true成功，false失败
     */
    public boolean deleteMaterial(List<Long> ids) {
        return materialMapper.deleteBatchIds(ids) > 0;
    }
}
