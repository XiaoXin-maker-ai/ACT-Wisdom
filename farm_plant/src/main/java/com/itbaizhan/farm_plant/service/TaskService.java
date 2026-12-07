package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_plant.entity.Employee;
import com.itbaizhan.farm_plant.entity.Task;
import com.itbaizhan.farm_plant.entity.TaskBatch;
import com.itbaizhan.farm_plant.entity.TaskEmployee;
import com.itbaizhan.farm_plant.mapper.EmployeeMapper;
import com.itbaizhan.farm_plant.mapper.TaskBatchMapper;
import com.itbaizhan.farm_plant.mapper.TaskEmployeeMapper;
import com.itbaizhan.farm_plant.mapper.TaskEmployeeTimeMapper;
import com.itbaizhan.farm_plant.mapper.TaskMachineTimeMapper;
import com.itbaizhan.farm_plant.mapper.TaskMaterialTimeMapper;
import com.itbaizhan.farm_plant.mapper.TaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 种植任务服务类。
 */
@Service
@Transactional
public class TaskService {

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private TaskBatchMapper taskBatchMapper;

    @Autowired
    private TaskEmployeeMapper taskEmployeeMapper;

    @Autowired
    private TaskEmployeeTimeMapper taskEmployeeTimeMapper;

    @Autowired
    private TaskMachineTimeMapper taskMachineTimeMapper;

    @Autowired
    private TaskMaterialTimeMapper taskMaterialTimeMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    public IPage<Task> findTaskPage(int page, int size, String taskName, Long batchId, String status) {
        Page<Task> pageObj = new Page<>(page, size);
        QueryWrapper<Task> wrapper = buildQuery(taskName, batchId, status);
        wrapper.orderByAsc("task_id");
        return taskMapper.selectPage(pageObj, wrapper);
    }

    public IPage<Task> findUserTaskPage(int page, int size, Long batchHead,
                                        Long batchId, String taskName, String status) {
        List<Long> batchIds = taskBatchMapper.selectList(
                        new QueryWrapper<TaskBatch>().eq("batch_head", batchHead).select("batch_id"))
                .stream()
                .map(TaskBatch::getBatchId)
                .collect(Collectors.toList());
        if (batchIds.isEmpty()) {
            return new Page<>(page, size);
        }

        Page<Task> pageObj = new Page<>(page, size);
        QueryWrapper<Task> wrapper = buildQuery(taskName, batchId, status);
        wrapper.in("batch_id", batchIds).orderByAsc("task_id");
        return taskMapper.selectPage(pageObj, wrapper);
    }

    public Task findById(Long id) {
        return taskMapper.selectById(id);
    }

    public boolean addTask(Task task) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        if (StringUtils.isBlank(task.getStatus())) {
            task.setStatus("0");
        }
        task.setCreateBy(userName);
        task.setUpdateBy(userName);
        task.setCreateTime(now);
        task.setUpdateTime(now);
        return taskMapper.insert(task) > 0;
    }

    public boolean updateTask(Task task) {
        task.setUpdateBy(SecurityUtil.getUserName());
        task.setUpdateTime(LocalDateTime.now());
        return taskMapper.updateById(task) > 0;
    }

    public boolean deleteTask(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        taskEmployeeMapper.delete(new QueryWrapper<TaskEmployee>().in("task_id", ids));
        taskEmployeeTimeMapper.delete(new QueryWrapper<com.itbaizhan.farm_plant.entity.TaskEmployeeTime>()
                .in("task_id", ids));
        taskMachineTimeMapper.delete(new QueryWrapper<com.itbaizhan.farm_plant.entity.TaskMachineTime>()
                .in("task_id", ids));
        taskMaterialTimeMapper.delete(new QueryWrapper<com.itbaizhan.farm_plant.entity.TaskMaterialTime>()
                .in("task_id", ids));
        return taskMapper.deleteBatchIds(ids) > 0;
    }

    public List<Employee> findTaskEmployees(Long taskId) {
        List<Long> employeeIds = taskEmployeeMapper.selectList(
                        new QueryWrapper<TaskEmployee>().eq("task_id", taskId))
                .stream()
                .map(TaskEmployee::getEmployeeId)
                .distinct()
                .collect(Collectors.toList());
        if (employeeIds.isEmpty()) {
            return Collections.emptyList();
        }
        return employeeMapper.selectBatchIds(employeeIds);
    }

    public void addTaskEmployees(Long taskId, List<Long> employeeIds) {
        for (Long employeeId : employeeIds) {
            Long count = taskEmployeeMapper.selectCount(new QueryWrapper<TaskEmployee>()
                    .eq("task_id", taskId)
                    .eq("employee_id", employeeId));
            if (count != null && count > 0) {
                continue;
            }
            TaskEmployee taskEmployee = new TaskEmployee();
            taskEmployee.setTaskId(taskId);
            taskEmployee.setEmployeeId(employeeId);
            applyCreateAudit(taskEmployee);
            taskEmployeeMapper.insert(taskEmployee);
        }
        updateTaskStatus(taskId, "0", "1");
    }

    public void removeTaskEmployees(Long taskId, List<Long> employeeIds) {
        if (employeeIds == null || employeeIds.isEmpty()) {
            return;
        }
        taskEmployeeMapper.delete(new QueryWrapper<TaskEmployee>()
                .eq("task_id", taskId)
                .in("employee_id", employeeIds));
        if (taskEmployeeMapper.selectCount(new QueryWrapper<TaskEmployee>().eq("task_id", taskId)) == 0) {
            updateTaskStatus(taskId, "1", "0");
        }
    }

    public void removeAllTaskEmployees(Long taskId) {
        taskEmployeeMapper.delete(new QueryWrapper<TaskEmployee>().eq("task_id", taskId));
        updateTaskStatus(taskId, "1", "0");
    }

    private QueryWrapper<Task> buildQuery(String taskName, Long batchId, String status) {
        QueryWrapper<Task> wrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(taskName)) {
            wrapper.like("task_name", taskName);
        }
        if (batchId != null) {
            wrapper.eq("batch_id", batchId);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status);
        }
        return wrapper;
    }

    private void applyCreateAudit(TaskEmployee taskEmployee) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        taskEmployee.setCreateBy(userName);
        taskEmployee.setUpdateBy(userName);
        taskEmployee.setCreateTime(now);
        taskEmployee.setUpdateTime(now);
    }

    private void updateTaskStatus(Long taskId, String expectedStatus, String targetStatus) {
        Task task = taskMapper.selectById(taskId);
        if (task != null && expectedStatus.equals(task.getStatus())) {
            Task update = new Task();
            update.setTaskId(taskId);
            update.setStatus(targetStatus);
            update.setUpdateBy(SecurityUtil.getUserName());
            update.setUpdateTime(LocalDateTime.now());
            taskMapper.updateById(update);
        }
    }
}
