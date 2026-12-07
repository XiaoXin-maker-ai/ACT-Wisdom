package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_plant.entity.MachineType;
import com.itbaizhan.farm_plant.mapper.MachineTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 农机类别服务类
 */
@Service
@Transactional
public class MachineTypeService {

    @Autowired
    private MachineTypeMapper machineTypeMapper;

    /**
     * 分页查询农机类别
     *
     * @param page            当前页码
     * @param size            每页显示条数
     * @param machineTypeName 农机类别名称，可选，模糊查询
     * @return 农机类别分页数据
     */
    public IPage<MachineType> findMachineTypePage(int page, int size, String machineTypeName) {
        Page<MachineType> pageObj = new Page<>(page, size);
        QueryWrapper<MachineType> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(machineTypeName)) {
            queryWrapper.like("machine_type_name", machineTypeName);
        }
        queryWrapper.orderByAsc("machine_type_id");
        return machineTypeMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询农机类别详情
     *
     * @param id 农机类别ID
     * @return 农机类别信息，不存在返回null
     */
    public MachineType findById(Long id) {
        return machineTypeMapper.selectById(id);
    }

    /**
     * 新增农机类别
     *
     * @param machineType 农机类别信息
     * @return true成功，false失败
     */
    public boolean addMachineType(MachineType machineType) {
        LocalDateTime now = LocalDateTime.now();
        machineType.setCreateTime(now);
        machineType.setUpdateTime(now);
        return machineTypeMapper.insert(machineType) > 0;
    }

    /**
     * 修改农机类别
     *
     * @param machineType 农机类别信息
     * @return true成功，false失败
     */
    public boolean updateMachineType(MachineType machineType) {
        machineType.setUpdateTime(LocalDateTime.now());
        return machineTypeMapper.updateById(machineType) > 0;
    }

    /**
     * 批量删除农机类别
     *
     * @param ids 农机类别ID列表
     * @return true成功，false失败
     */
    public boolean deleteMachineType(List<Long> ids) {
        return machineTypeMapper.deleteBatchIds(ids) > 0;
    }
}
