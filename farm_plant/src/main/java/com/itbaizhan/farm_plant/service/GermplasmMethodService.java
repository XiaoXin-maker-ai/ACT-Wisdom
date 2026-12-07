package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_plant.entity.GermplasmMethod;
import com.itbaizhan.farm_plant.mapper.GermplasmMethodMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 种植方法服务类
 */
@Service
@Transactional
public class GermplasmMethodService {

    @Autowired
    private GermplasmMethodMapper germplasmMethodMapper;

    /**
     * 分页查询种植方法
     *
     * @param page        当前页码
     * @param size        每页显示条数
     * @param germplasmId 种质ID，可选
     * @param methodName  种植方法名称，可选，模糊查询
     * @return 种植方法分页数据
     */
    public IPage<GermplasmMethod> findGermplasmMethodPage(int page, int size, Long germplasmId,
                                                          String methodName) {
        Page<GermplasmMethod> pageObj = new Page<>(page, size);
        QueryWrapper<GermplasmMethod> queryWrapper = new QueryWrapper<>();
        if (germplasmId != null) {
            queryWrapper.eq("germplasm_id", germplasmId);
        }
        if (StringUtils.isNotBlank(methodName)) {
            queryWrapper.like("method_name", methodName);
        }
        queryWrapper.orderByAsc("method_id");
        return germplasmMethodMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询种植方法详情
     *
     * @param id 种植方法ID
     * @return 种植方法信息，不存在返回null
     */
    public GermplasmMethod findById(Long id) {
        return germplasmMethodMapper.selectById(id);
    }

    /**
     * 新增种植方法
     *
     * @param germplasmMethod 种植方法信息
     * @return true成功，false失败
     */
    public boolean addGermplasmMethod(GermplasmMethod germplasmMethod) {
        LocalDateTime now = LocalDateTime.now();
        germplasmMethod.setCreateTime(now);
        germplasmMethod.setUpdateTime(now);
        return germplasmMethodMapper.insert(germplasmMethod) > 0;
    }

    /**
     * 修改种植方法
     *
     * @param germplasmMethod 种植方法信息
     * @return true成功，false失败
     */
    public boolean updateGermplasmMethod(GermplasmMethod germplasmMethod) {
        germplasmMethod.setUpdateTime(LocalDateTime.now());
        return germplasmMethodMapper.updateById(germplasmMethod) > 0;
    }

    /**
     * 批量删除种植方法
     *
     * @param ids 种植方法ID列表
     * @return true成功，false失败
     */
    public boolean deleteGermplasmMethod(List<Long> ids) {
        return germplasmMethodMapper.deleteBatchIds(ids) > 0;
    }
}
