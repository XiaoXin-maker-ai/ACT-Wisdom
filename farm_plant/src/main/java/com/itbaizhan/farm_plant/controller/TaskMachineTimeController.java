package com.itbaizhan.farm_plant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_plant.entity.TaskMachineTime;
import com.itbaizhan.farm_plant.service.TaskMachineTimeService;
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
 * 机械工时控制器。
 */
@RestController
@RequestMapping("/taskMachineTime")
public class TaskMachineTimeController {

    @Autowired
    private TaskMachineTimeService service;

    @GetMapping("/list")
    public BaseResult<IPage<TaskMachineTime>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "taskId", required = false) Long taskId,
            @RequestParam(value = "machineId", required = false) Long machineId) {
        return BaseResult.ok(service.findPage(pageNum, pageSize, taskId, machineId));
    }

    @GetMapping("/getTaskMachineTimeById")
    public BaseResult<TaskMachineTime> getById(@RequestParam("id") Long id) {
        return BaseResult.ok(service.findById(id));
    }

    @PostMapping("/addTaskMachineTime")
    public BaseResult add(@RequestBody TaskMachineTime record) {
        service.add(record);
        return BaseResult.ok();
    }

    @PutMapping("/updateTaskMachineTime")
    public BaseResult update(@RequestBody TaskMachineTime record) {
        service.update(record);
        return BaseResult.ok();
    }

    @DeleteMapping("/deleteTaskMachineTime")
    public BaseResult delete(@RequestParam("ids") String ids) {
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
        service.delete(idList);
        return BaseResult.ok();
    }
}
