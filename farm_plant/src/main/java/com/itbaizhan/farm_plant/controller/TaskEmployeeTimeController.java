package com.itbaizhan.farm_plant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_plant.entity.TaskEmployeeTime;
import com.itbaizhan.farm_plant.service.TaskEmployeeTimeService;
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
 * 人工工时控制器。
 */
@RestController
@RequestMapping("/taskEmployeeTime")
public class TaskEmployeeTimeController {

    @Autowired
    private TaskEmployeeTimeService service;

    @GetMapping("/list")
    public BaseResult<IPage<TaskEmployeeTime>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "taskId", required = false) Long taskId,
            @RequestParam(value = "employeeId", required = false) Long employeeId) {
        return BaseResult.ok(service.findPage(pageNum, pageSize, taskId, employeeId));
    }

    @GetMapping("/getTaskEmployeeTimeById")
    public BaseResult<TaskEmployeeTime> getById(@RequestParam("id") Long id) {
        return BaseResult.ok(service.findById(id));
    }

    @PostMapping("/addTaskEmployeeTime")
    public BaseResult add(@RequestBody TaskEmployeeTime record) {
        service.add(record);
        return BaseResult.ok();
    }

    @PutMapping("/updateTaskEmployeeTime")
    public BaseResult update(@RequestBody TaskEmployeeTime record) {
        service.update(record);
        return BaseResult.ok();
    }

    @DeleteMapping("/deleteTaskEmployeeTime")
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
