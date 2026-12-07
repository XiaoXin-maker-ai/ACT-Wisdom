package com.itbaizhan.farm_plant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_plant.entity.GermplasmJob;
import com.itbaizhan.farm_plant.service.GermplasmJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 标准作业任务控制器
 */
@RestController
@RequestMapping("/germplasmJob")
public class GermplasmJobController {

    @Autowired
    private GermplasmJobService germplasmJobService;

    /**
     * 分页查询标准作业任务
     *
     * @param pageNum     当前页码，默认1
     * @param pageSize    每页显示条数，默认10
     * @param germplasmId 种质ID，可选
     * @param jobName     作业任务名称，可选
     * @return 标准作业任务分页数据
     */
    @GetMapping("/list")
    public BaseResult<IPage<GermplasmJob>> getGermplasmJobList(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "germplasmId", required = false) Long germplasmId,
            @RequestParam(value = "jobName", required = false) String jobName
    ) {
        IPage<GermplasmJob> result = germplasmJobService.findGermplasmJobPage(
                pageNum, pageSize, germplasmId, jobName
        );
        return BaseResult.ok(result);
    }

    /**
     * 根据ID查询标准作业任务详情
     *
     * @param id 作业任务ID
     * @return 作业任务信息
     */
    @GetMapping("/getGermplasmJobById")
    public BaseResult<GermplasmJob> findById(@RequestParam("id") Long id) {
        GermplasmJob germplasmJob = germplasmJobService.findById(id);
        return BaseResult.ok(germplasmJob);
    }

    /**
     * 新增标准作业任务
     *
     * @param germplasmJob 作业任务信息
     * @return 操作结果
     */
    @PostMapping("/addGermplasmJob")
    public BaseResult addGermplasmJob(@RequestBody GermplasmJob germplasmJob) {
        germplasmJobService.addGermplasmJob(germplasmJob);
        return BaseResult.ok();
    }

    /**
     * 修改标准作业任务
     *
     * @param germplasmJob 作业任务信息
     * @return 操作结果
     */
    @PutMapping("/updateGermplasmJob")
    public BaseResult updateGermplasmJob(@RequestBody GermplasmJob germplasmJob) {
        germplasmJobService.updateGermplasmJob(germplasmJob);
        return BaseResult.ok();
    }

    /**
     * 删除标准作业任务
     *
     * @param ids 作业任务ID字符串，多个ID以逗号分隔
     * @return 操作结果
     */
    @DeleteMapping("/deleteGermplasmJob")
    public BaseResult deleteGermplasmJob(@RequestParam("ids") String ids) {
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        germplasmJobService.deleteGermplasmJob(idList);
        return BaseResult.ok();
    }
}
