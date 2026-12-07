package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.Area;
import com.itbaizhan.farm_warehousing.mapper.AreaMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 库区服务类
 */
@Service
@Transactional
public class AreaService {
    @Autowired
    private AreaMapper areaMapper;

    /**
     * 分页查询库区
     *
     * @param page        当前页码
     * @param size        每页显示条数
     * @param areaName    库区名称，可选
     * @param areaCode    库区编码，可选
     * @param warehouseId 仓库ID，可选
     * @return 库区分页数据
     */
    public IPage<Area> findAreaPage(int page, int size, String areaName, String areaCode, Long warehouseId) {
        Page<Area> pageObj = new Page<>(page, size);
        QueryWrapper<Area> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(areaName)) {
            queryWrapper.like("area_name", areaName);
        }
        if (StringUtils.isNotBlank(areaCode)) {
            queryWrapper.like("area_code", areaCode);
        }
        if (warehouseId != null) {
            queryWrapper.eq("warehouse_id", warehouseId);
        }
        queryWrapper.orderByAsc("id");
        return areaMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询库区详情
     *
     * @param id 库区ID
     * @return 库区信息，不存在返回null
     */
    public Area findById(Long id) {
        return areaMapper.selectById(id);
    }

    /**
     * 新增库区
     *
     * @param area 库区信息
     * @return true成功，false失败
     */
    public boolean addArea(Area area) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        area.setCreateBy(userName);
        area.setUpdateBy(userName);
        area.setCreateTime(now);
        area.setUpdateTime(now);
        return areaMapper.insert(area) > 0;
    }

    /**
     * 修改库区
     *
     * @param area 库区信息
     * @return true成功，false失败
     */
    public boolean updateArea(Area area) {
        area.setUpdateBy(SecurityUtil.getUserName());
        area.setUpdateTime(LocalDateTime.now());
        return areaMapper.updateById(area) > 0;
    }

    /**
     * 删除库区
     *
     * @param ids 库区ID列表
     * @return true成功，false失败
     */
    public boolean deleteArea(List<Long> ids) {
        return areaMapper.deleteBatchIds(ids) > 0;
    }
}
