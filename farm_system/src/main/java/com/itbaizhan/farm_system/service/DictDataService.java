package com.itbaizhan.farm_system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_system.entity.DictData;
import com.itbaizhan.farm_system.mapper.DictDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 字典数据服务类
 */
@Service
@Transactional
public class DictDataService {
    @Autowired
    private DictDataMapper dictDataMapper;

    /**
     * 分页查询字典数据
     *
     * @param page      当前页码
     * @param size      每页显示条数
     * @param dictLabel 字典标签，可选
     * @param status    状态，可选
     * @return 字典数据分页数据
     */
    public IPage<DictData> findDictDataPage(int page, int size, String dictLabel, String status) {
        Page<DictData> pageObj = new Page<>(page, size);
        QueryWrapper<DictData> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(dictLabel)) {
            queryWrapper.like("dict_label", dictLabel);
        }
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByAsc("dict_sort");
        return dictDataMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询字典数据详情
     *
     * @param id 字典数据ID
     * @return 字典数据信息，不存在返回null
     */
    public DictData findById(Long id) {
        return dictDataMapper.selectById(id);
    }

    /**
     * 根据字典类型查询字典数据信息
     *
     * @param dictType 字典类型ID
     * @return 字典数据列表
     */
    public List<DictData> findByDictType(Long dictType) {
        QueryWrapper<DictData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dict_type", dictType);
        queryWrapper.orderByAsc("dict_sort");
        return dictDataMapper.selectList(queryWrapper);
    }

    /**
     * 新增字典数据
     *
     * @param dictData 字典数据信息
     * @return true成功，false失败
     */
    public boolean addDictData(DictData dictData) {
        //设置默认值
        if (StringUtils.isBlank(dictData.getIsDefault())) {
            dictData.setIsDefault("N");
        }
        if (StringUtils.isBlank(dictData.getStatus())) {
            dictData.setStatus("0");
        }
        //添加创建人，创建时间，修改人，修改时间
        String userName = SecurityUtil.getUserName();
        dictData.setCreateBy(userName);
        dictData.setUpdateBy(userName);
        dictData.setCreateTime(LocalDateTime.now());
        dictData.setUpdateTime(LocalDateTime.now());
        return dictDataMapper.insert(dictData) > 0;
    }

    /**
     * 修改字典数据
     *
     * @param dictData 字典数据信息
     * @return true成功，false失败
     */
    public boolean updateDictData(DictData dictData) {
        dictData.setUpdateBy(SecurityUtil.getUserName());
        dictData.setUpdateTime(LocalDateTime.now());
        return dictDataMapper.updateById(dictData) > 0;
    }

    /**
     * 删除字典数据
     *
     * @param ids 字典数据ID列表
     * @return true成功，false失败
     */
    public boolean deleteDictData(List<Long> ids) {
        return dictDataMapper.deleteBatchIds(ids) > 0;
    }
}
