package com.itbaizhan.farm_plant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_plant.entity.Land;
import com.itbaizhan.farm_plant.service.LandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 地块控制器
 */
@RestController
@RequestMapping("/land")
public class LandController {

    @Autowired
    private LandService landService;

    /**
     * 分页查询地块
     *
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页显示条数，默认10
     * @param landName 地块名称，可选
     * @param landType 地块类型，可选
     * @return 地块分页数据
     */
    @GetMapping("/list")
    public BaseResult<IPage<Land>> getLandList(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "landName", required = false) String landName,
            @RequestParam(value = "landType", required = false) String landType
    ) {
        IPage<Land> result = landService.findLandPage(pageNum, pageSize, landName, landType);
        return BaseResult.ok(result);
    }

    /**
     * 根据ID查询地块详情
     *
     * @param id 地块ID
     * @return 地块信息
     */
    @GetMapping("/getLandById")
    public BaseResult<Land> findById(@RequestParam("id") Long id) {
        Land land = landService.findById(id);
        return BaseResult.ok(land);
    }

    /**
     * 新增地块
     *
     * @param land 地块信息
     * @return 操作结果
     */
    @PostMapping("/addLand")
    public BaseResult addLand(@RequestBody Land land) {
        landService.addLand(land);
        return BaseResult.ok();
    }

    /**
     * 修改地块
     *
     * @param land 地块信息
     * @return 操作结果
     */
    @PutMapping("/updateLand")
    public BaseResult updateLand(@RequestBody Land land) {
        landService.updateLand(land);
        return BaseResult.ok();
    }

    /**
     * 删除地块
     *
     * @param ids 地块ID字符串，多个ID以逗号分隔
     * @return 操作结果
     */
    @DeleteMapping("/deleteLand")
    public BaseResult deleteLand(@RequestParam("ids") String ids) {
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        landService.deleteLand(idList);
        return BaseResult.ok();
    }
}
