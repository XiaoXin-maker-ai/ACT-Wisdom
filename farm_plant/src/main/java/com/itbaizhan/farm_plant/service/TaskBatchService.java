package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_plant.entity.Task;
import com.itbaizhan.farm_plant.entity.TaskBatch;
import com.itbaizhan.farm_plant.mapper.TaskBatchMapper;
import com.itbaizhan.farm_plant.mapper.TaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 种植批次服务类。
 */
@Service
@Transactional
public class TaskBatchService {

    @Autowired
    private TaskBatchMapper taskBatchMapper;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private TaskService taskService;

    public IPage<TaskBatch> findTaskBatchPage(int page, int size, String batchName,
                                              Long germplasmId, Long landId, Long createBy) {
        Page<TaskBatch> pageObj = new Page<>(page, size);
        QueryWrapper<TaskBatch> wrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(batchName)) {
            wrapper.like("batch_name", batchName);
        }
        if (germplasmId != null) {
            wrapper.eq("germplasm_id", germplasmId);
        }
        if (landId != null) {
            wrapper.eq("land_id", landId);
        }
        if (createBy != null) {
            wrapper.eq("create_by", createBy);
        }
        wrapper.orderByDesc("create_time").orderByDesc("batch_id");
        return taskBatchMapper.selectPage(pageObj, wrapper);
    }

    public IPage<TaskBatch> findUserTaskBatchPage(int page, int size, Long batchHead, String batchName) {
        Page<TaskBatch> pageObj = new Page<>(page, size);
        QueryWrapper<TaskBatch> wrapper = new QueryWrapper<TaskBatch>()
                .eq("batch_head", batchHead);
        if (StringUtils.isNotBlank(batchName)) {
            wrapper.like("batch_name", batchName);
        }
        wrapper.orderByDesc("create_time").orderByDesc("batch_id");
        return taskBatchMapper.selectPage(pageObj, wrapper);
    }

    public TaskBatch findById(Long id) {
        return taskBatchMapper.selectById(id);
    }

    public boolean addTaskBatch(TaskBatch taskBatch) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        taskBatch.setCreateBy(userName);
        taskBatch.setUpdateBy(userName);
        taskBatch.setCreateTime(now);
        taskBatch.setUpdateTime(now);
        return taskBatchMapper.insert(taskBatch) > 0;
    }

    public boolean updateTaskBatch(TaskBatch taskBatch) {
        taskBatch.setUpdateBy(SecurityUtil.getUserName());
        taskBatch.setUpdateTime(LocalDateTime.now());
        return taskBatchMapper.updateById(taskBatch) > 0;
    }

    public boolean deleteTaskBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        List<Long> taskIds = taskMapper.selectList(
                        new QueryWrapper<Task>().in("batch_id", ids).select("task_id"))
                .stream()
                .map(Task::getTaskId)
                .collect(Collectors.toList());
        if (!taskIds.isEmpty()) {
            taskService.deleteTask(taskIds);
        }
        return taskBatchMapper.deleteBatchIds(ids) > 0;
    }
}
