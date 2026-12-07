package com.itbaizhan.farm_plant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_plant.entity.TaskMaterialTime;
import com.itbaizhan.farm_plant.service.TaskMaterialTimeService;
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
 * 农资用量控制器。
 */
@RestController
@RequestMapping("/taskMaterialTime")
public class TaskMaterialTimeController {

    @Autowired
    private TaskMaterialTimeService service;

    @GetMapping("/list")
    public BaseResult<IPage<TaskMaterialTime>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "taskId", required = false) Long taskId,
            @RequestParam(value = "materialId", required = false) Long materialId) {
        return BaseResult.ok(service.findPage(pageNum, pageSize, taskId, materialId));
    }

    @GetMapping("/getTaskMaterialTimeById")
    public BaseResult<TaskMaterialTime> getById(@RequestParam("id") Long id) {
        return BaseResult.ok(service.findById(id));
    }

    @PostMapping("/addTaskMaterialTime")
    public BaseResult add(@RequestBody TaskMaterialTime record) {
        service.add(record);
        return BaseResult.ok();
    }

    @PutMapping("/updateTaskMaterialTime")
    public BaseResult update(@RequestBody TaskMaterialTime record) {
        service.update(record);
        return BaseResult.ok();
    }

    @DeleteMapping("/deleteTaskMaterialTime")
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
