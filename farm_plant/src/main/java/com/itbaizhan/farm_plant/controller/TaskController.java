package com.itbaizhan.farm_plant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_plant.entity.Employee;
import com.itbaizhan.farm_plant.entity.Task;
import com.itbaizhan.farm_plant.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 种植任务控制器。
 */
@RestController
@RequestMapping("/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping("/list")
    public BaseResult<IPage<Task>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "taskName", required = false) String taskName,
            @RequestParam(value = "batchId", required = false) Long batchId,
            @RequestParam(value = "status", required = false) String status) {
        return BaseResult.ok(taskService.findTaskPage(pageNum, pageSize, taskName, batchId, status));
    }

    @GetMapping("/userList")
    public BaseResult<IPage<Task>> userList(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam("batchHead") Long batchHead,
            @RequestParam(value = "batchId", required = false) Long batchId,
            @RequestParam(value = "taskName", required = false) String taskName,
            @RequestParam(value = "status", required = false) String status) {
        return BaseResult.ok(taskService.findUserTaskPage(
                pageNum, pageSize, batchHead, batchId, taskName, status));
    }

    @GetMapping("/getTaskById")
    public BaseResult<Task> getById(@RequestParam("id") Long id) {
        return BaseResult.ok(taskService.findById(id));
    }

    @PostMapping("/addTask")
    public BaseResult addTask(@RequestBody Task task) {
        taskService.addTask(task);
        return BaseResult.ok();
    }

    @PutMapping("/updateTask")
    public BaseResult updateTask(@RequestBody Task task) {
        taskService.updateTask(task);
        return BaseResult.ok();
    }

    @DeleteMapping("/deleteTask")
    public BaseResult deleteTask(@RequestParam("ids") String ids) {
        taskService.deleteTask(parseIds(ids));
        return BaseResult.ok();
    }

    @GetMapping("/getTaskEmployees")
    public BaseResult<List<Employee>> getTaskEmployees(@RequestParam("taskId") Long taskId) {
        return BaseResult.ok(taskService.findTaskEmployees(taskId));
    }

    @PostMapping("/addTaskEmployees")
    public BaseResult addTaskEmployees(@RequestParam("taskId") Long taskId,
                                       @RequestParam("employeeIds") String employeeIds) {
        taskService.addTaskEmployees(taskId, parseIds(employeeIds));
        return BaseResult.ok();
    }

    @DeleteMapping("/removeTaskEmployees")
    public BaseResult removeTaskEmployees(@RequestParam("taskId") Long taskId,
                                          @RequestParam("employeeIds") String employeeIds) {
        taskService.removeTaskEmployees(taskId, parseIds(employeeIds));
        return BaseResult.ok();
    }

    @DeleteMapping("/removeAllTaskEmployees")
    public BaseResult removeAllTaskEmployees(@RequestParam("taskId") Long taskId) {
        taskService.removeAllTaskEmployees(taskId);
        return BaseResult.ok();
    }

    private List<Long> parseIds(String ids) {
        return Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }
}
