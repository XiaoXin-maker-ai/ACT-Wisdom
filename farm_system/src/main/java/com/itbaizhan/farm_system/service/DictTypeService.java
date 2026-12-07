package com.itbaizhan.farm_system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_system.entity.DictType;
import com.itbaizhan.farm_system.mapper.DictTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 字典类型服务类
 */
@Service
@Transactional
public class DictTypeService {
    @Autowired
    private DictTypeMapper dictTypeMapper;

    /**
     * 分页查询字典类型
     *
     * @param page     当前页码
     * @param size     每页显示条数
     * @param dictName 字典名称，可选
     * @param status   状态，可选
     * @return 字典类型分页数据
     */
    public IPage<DictType> findDictTypePage(int page, int size, String dictName, String status) {
        Page<DictType> pageObj = new Page<>(page, size);
        QueryWrapper<DictType> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(dictName)) {
            queryWrapper.like("dict_name", dictName);
        }
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("dict_id");
        return dictTypeMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询字典类型详情
     *
     * @param id 字典类型ID
     * @return 字典类型信息，不存在返回null
     */
    public DictType findById(Long id) {
        return dictTypeMapper.selectById(id);
    }

    /**
     * 新增字典类型
     *
     * @param dictType 字典类型信息
     * @return true成功，false失败
     */
    public boolean addDictType(DictType dictType) {
        //设置默认状态为正常
        if (StringUtils.isBlank(dictType.getStatus())) {
            dictType.setStatus("0");
        }
        //添加创建人，创建时间，修改人，修改时间
        String userName = SecurityUtil.getUserName();
        dictType.setCreateBy(userName);
        dictType.setUpdateBy(userName);
        dictType.setCreateTime(LocalDateTime.now());
        dictType.setUpdateTime(LocalDateTime.now());
        return dictTypeMapper.insert(dictType) > 0;
    }

    /**
     * 修改字典类型
     *
     * @param dictType 字典类型信息
     * @return true成功，false失败
     */
    public boolean updateDictType(DictType dictType) {
        dictType.setUpdateBy(SecurityUtil.getUserName());
        dictType.setUpdateTime(LocalDateTime.now());
        return dictTypeMapper.updateById(dictType) > 0;
    }

    /**
     * 删除字典类型
     *
     * @param ids 字典类型ID列表
     * @return true成功，false失败
     */
    public boolean deleteDictType(List<Long> ids) {
        return dictTypeMapper.deleteBatchIds(ids) > 0;
    }
}
