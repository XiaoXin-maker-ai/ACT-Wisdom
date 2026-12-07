package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_plant.entity.Germplasm;
import com.itbaizhan.farm_plant.mapper.GermplasmMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 种质服务类
 */
@Service
@Transactional
public class GermplasmService {

    @Autowired
    private GermplasmMapper germplasmMapper;

    /**
     * 分页查询种质
     *
     * @param page           当前页码
     * @param size           每页显示条数
     * @param cropName       作物名称，可选，模糊查询
     * @param germplasmName  种质名称，可选，模糊查询
     * @return 种质分页数据
     */
    public IPage<Germplasm> findGermplasmPage(int page, int size, String cropName,
                                              String germplasmName) {
        Page<Germplasm> pageObj = new Page<>(page, size);
        QueryWrapper<Germplasm> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(cropName)) {
            queryWrapper.like("crop_name", cropName);
        }
        if (StringUtils.isNotBlank(germplasmName)) {
            queryWrapper.like("germplasm_name", germplasmName);
        }
        queryWrapper.orderByAsc("germplasm_id");
        return germplasmMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询种质详情
     *
     * @param id 种质ID
     * @return 种质信息，不存在返回null
     */
    public Germplasm findById(Long id) {
        return germplasmMapper.selectById(id);
    }

    /**
     * 新增种质
     *
     * @param germplasm 种质信息
     * @return true成功，false失败
     */
    public boolean addGermplasm(Germplasm germplasm) {
        LocalDateTime now = LocalDateTime.now();
        germplasm.setCreateTime(now);
        germplasm.setUpdateTime(now);
        return germplasmMapper.insert(germplasm) > 0;
    }

    /**
     * 修改种质
     *
     * @param germplasm 种质信息
     * @return true成功，false失败
     */
    public boolean updateGermplasm(Germplasm germplasm) {
        germplasm.setUpdateTime(LocalDateTime.now());
        return germplasmMapper.updateById(germplasm) > 0;
    }

    /**
     * 批量删除种质
     *
     * @param ids 种质ID列表
     * @return true成功，false失败
     */
    public boolean deleteGermplasm(List<Long> ids) {
        return germplasmMapper.deleteBatchIds(ids) > 0;
    }
}
