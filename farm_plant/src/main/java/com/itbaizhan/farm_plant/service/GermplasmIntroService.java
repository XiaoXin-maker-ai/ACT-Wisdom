package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_plant.entity.GermplasmIntro;
import com.itbaizhan.farm_plant.mapper.GermplasmIntroMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 种质介绍服务类
 */
@Service
@Transactional
public class GermplasmIntroService {

    @Autowired
    private GermplasmIntroMapper germplasmIntroMapper;

    /**
     * 分页查询种质介绍
     *
     * @param page        当前页码
     * @param size        每页显示条数
     * @param germplasmId 种质ID，可选
     * @param introName   介绍名称，可选，模糊查询
     * @return 种质介绍分页数据
     */
    public IPage<GermplasmIntro> findGermplasmIntroPage(int page, int size, Long germplasmId,
                                                        String introName) {
        Page<GermplasmIntro> pageObj = new Page<>(page, size);
        QueryWrapper<GermplasmIntro> queryWrapper = new QueryWrapper<>();
        if (germplasmId != null) {
            queryWrapper.eq("germplasm_id", germplasmId);
        }
        if (StringUtils.isNotBlank(introName)) {
            queryWrapper.like("intro_name", introName);
        }
        queryWrapper.orderByAsc("intro_id");
        return germplasmIntroMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询种质介绍详情
     *
     * @param id 种质介绍ID
     * @return 种质介绍信息，不存在返回null
     */
    public GermplasmIntro findById(Long id) {
        return germplasmIntroMapper.selectById(id);
    }

    /**
     * 新增种质介绍
     *
     * @param germplasmIntro 种质介绍信息
     * @return true成功，false失败
     */
    public boolean addGermplasmIntro(GermplasmIntro germplasmIntro) {
        LocalDateTime now = LocalDateTime.now();
        germplasmIntro.setCreateTime(now);
        germplasmIntro.setUpdateTime(now);
        return germplasmIntroMapper.insert(germplasmIntro) > 0;
    }

    /**
     * 修改种质介绍
     *
     * @param germplasmIntro 种质介绍信息
     * @return true成功，false失败
     */
    public boolean updateGermplasmIntro(GermplasmIntro germplasmIntro) {
        germplasmIntro.setUpdateTime(LocalDateTime.now());
        return germplasmIntroMapper.updateById(germplasmIntro) > 0;
    }

    /**
     * 批量删除种质介绍
     *
     * @param ids 种质介绍ID列表
     * @return true成功，false失败
     */
    public boolean deleteGermplasmIntro(List<Long> ids) {
        return germplasmIntroMapper.deleteBatchIds(ids) > 0;
    }
}
