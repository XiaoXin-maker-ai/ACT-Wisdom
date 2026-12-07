package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_plant.entity.Machine;
import com.itbaizhan.farm_plant.mapper.MachineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 农机信息服务类
 */
@Service
@Transactional
public class MachineService {

    @Autowired
    private MachineMapper machineMapper;

    /**
     * 分页查询农机信息
     *
     * @param page          当前页码
     * @param size          每页显示条数
     * @param machineTypeId 农机类别ID，可选
     * @param machineCode   农机编码，可选，模糊查询
     * @param machineName   农机名称，可选，模糊查询
     * @return 农机信息分页数据
     */
    public IPage<Machine> findMachinePage(int page, int size, Long machineTypeId,
                                          String machineCode, String machineName) {
        Page<Machine> pageObj = new Page<>(page, size);
        QueryWrapper<Machine> queryWrapper = new QueryWrapper<>();
        if (machineTypeId != null) {
            queryWrapper.eq("machine_type_id", machineTypeId);
        }
        if (StringUtils.isNotBlank(machineCode)) {
            queryWrapper.like("machine_code", machineCode);
        }
        if (StringUtils.isNotBlank(machineName)) {
            queryWrapper.like("machine_name", machineName);
        }
        queryWrapper.orderByAsc("machine_id");
        return machineMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询农机信息详情
     *
     * @param id 农机ID
     * @return 农机信息，不存在返回null
     */
    public Machine findById(Long id) {
        return machineMapper.selectById(id);
    }

    /**
     * 新增农机信息
     *
     * @param machine 农机信息
     * @return true成功，false失败
     */
    public boolean addMachine(Machine machine) {
        LocalDateTime now = LocalDateTime.now();
        machine.setCreateTime(now);
        machine.setUpdateTime(now);
        return machineMapper.insert(machine) > 0;
    }

    /**
     * 修改农机信息
     *
     * @param machine 农机信息
     * @return true成功，false失败
     */
    public boolean updateMachine(Machine machine) {
        machine.setUpdateTime(LocalDateTime.now());
        return machineMapper.updateById(machine) > 0;
    }

    /**
     * 批量删除农机信息
     *
     * @param ids 农机ID列表
     * @return true成功，false失败
     */
    public boolean deleteMachine(List<Long> ids) {
        return machineMapper.deleteBatchIds(ids) > 0;
    }
}
