package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_plant.entity.TaskMaterialTime;
import com.itbaizhan.farm_plant.mapper.TaskMaterialTimeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 农资用量服务类。
 */
@Service
@Transactional
public class TaskMaterialTimeService {

    @Autowired
    private TaskMaterialTimeMapper mapper;

    public IPage<TaskMaterialTime> findPage(int page, int size, Long taskId, Long materialId) {
        QueryWrapper<TaskMaterialTime> wrapper = new QueryWrapper<>();
        if (taskId != null) {
            wrapper.eq("task_id", taskId);
        }
        if (materialId != null) {
            wrapper.eq("material_id", materialId);
        }
        wrapper.orderByDesc("working_start").orderByDesc("cost_id");
        return mapper.selectPage(new Page<>(page, size), wrapper);
    }

    public TaskMaterialTime findById(Long id) {
        return mapper.selectById(id);
    }

    public boolean add(TaskMaterialTime record) {
        applyCreateAudit(record);
        return mapper.insert(record) > 0;
    }

    public boolean update(TaskMaterialTime record) {
        record.setUpdateBy(SecurityUtil.getUserName());
        record.setUpdateTime(LocalDateTime.now());
        return mapper.updateById(record) > 0;
    }

    public boolean delete(List<Long> ids) {
        return mapper.deleteBatchIds(ids) > 0;
    }

    private void applyCreateAudit(TaskMaterialTime record) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        record.setCreateBy(userName);
        record.setUpdateBy(userName);
        record.setCreateTime(now);
        record.setUpdateTime(now);
    }
}
