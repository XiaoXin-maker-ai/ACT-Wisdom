package com.itbaizhan.farm_plant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_plant.entity.TaskBatch;
import com.itbaizhan.farm_plant.service.TaskBatchService;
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
 * 种植批次控制器。
 */
@RestController
@RequestMapping("/taskBatch")
public class TaskBatchController {

    @Autowired
    private TaskBatchService taskBatchService;

    @GetMapping("/list")
    public BaseResult<IPage<TaskBatch>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "batchName", required = false) String batchName,
            @RequestParam(value = "germplasmId", required = false) Long germplasmId,
            @RequestParam(value = "landId", required = false) Long landId,
            @RequestParam(value = "createBy", required = false) Long createBy) {
        return BaseResult.ok(taskBatchService.findTaskBatchPage(
                pageNum, pageSize, batchName, germplasmId, landId, createBy));
    }

    @GetMapping("/userList")
    public BaseResult<IPage<TaskBatch>> userList(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam("batchHead") Long batchHead,
            @RequestParam(value = "batchName", required = false) String batchName) {
        return BaseResult.ok(taskBatchService.findUserTaskBatchPage(
                pageNum, pageSize, batchHead, batchName));
    }

    @GetMapping("/getTaskBatchById")
    public BaseResult<TaskBatch> getById(@RequestParam("id") Long id) {
        return BaseResult.ok(taskBatchService.findById(id));
    }

    @PostMapping("/addTaskBatch")
    public BaseResult addTaskBatch(@RequestBody TaskBatch taskBatch) {
        taskBatchService.addTaskBatch(taskBatch);
        return BaseResult.ok();
    }

    @PutMapping("/updateTaskBatch")
    public BaseResult updateTaskBatch(@RequestBody TaskBatch taskBatch) {
        taskBatchService.updateTaskBatch(taskBatch);
        return BaseResult.ok();
    }

    @DeleteMapping("/deleteTaskBatch")
    public BaseResult deleteTaskBatch(@RequestParam("ids") String ids) {
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
        taskBatchService.deleteTaskBatch(idList);
        return BaseResult.ok();
    }
}
