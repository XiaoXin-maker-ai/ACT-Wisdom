package com.itbaizhan.farm_system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_system.entity.DictType;
import com.itbaizhan.farm_system.service.DictTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 字典类型控制器
 */
@RestController
@RequestMapping("/dictType")
public class DictTypeController {
    @Autowired
    private DictTypeService dictTypeService;

    /**
     * 分页查询字典类型
     *
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页显示条数，默认10
     * @param dictName 字典名称，可选
     * @param status   状态，可选
     * @return 字典类型分页数据
     */
    @GetMapping("/list")
    public BaseResult<IPage<DictType>> getDictTypeList(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "dictName", required = false) String dictName,
            @RequestParam(value = "status", required = false) String status
    ) {
        IPage<DictType> result = dictTypeService.findDictTypePage(pageNum, pageSize, dictName, status);
        return BaseResult.ok(result);
    }

    /**
     * 根据ID查询字典类型详情
     *
     * @param id 字典类型ID
     * @return 字典类型信息
     */
    @GetMapping("/getDictTypeById")
    public BaseResult<DictType> findById(@RequestParam("id") Long id) {
        DictType dictType = dictTypeService.findById(id);
        return BaseResult.ok(dictType);
    }

    /**
     * 新增字典类型
     *
     * @param dictType 字典类型信息
     * @return 操作结果
     */
    @PostMapping("/addDictType")
    public BaseResult addDictType(@RequestBody DictType dictType) {
        dictTypeService.addDictType(dictType);
        return BaseResult.ok();
    }

    /**
     * 修改字典类型
     *
     * @param dictType 字典类型信息
     * @return 操作结果
     */
    @PutMapping("/updateDictType")
    public BaseResult updateDictType(@RequestBody DictType dictType) {
        dictTypeService.updateDictType(dictType);
        return BaseResult.ok();
    }

    /**
     * 删除字典类型
     *
     * @param ids 字典类型ID字符串，多个ID以逗号分割
     * @return 操作结果
     */
    @DeleteMapping("/deleteDictType")
    public BaseResult deleteDictType(@RequestParam("ids") String ids) {
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        dictTypeService.deleteDictType(idList);
        return BaseResult.ok();
    }
}
