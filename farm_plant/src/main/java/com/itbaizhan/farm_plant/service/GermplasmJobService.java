package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_plant.entity.GermplasmJob;
import com.itbaizhan.farm_plant.mapper.GermplasmJobMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 标准作业任务服务类
 */
@Service
@Transactional
public class GermplasmJobService {

    @Autowired
    private GermplasmJobMapper germplasmJobMapper;

    /**
     * 分页查询标准作业任务
     *
     * @param page        当前页码
     * @param size        每页显示条数
     * @param germplasmId 种质ID，可选
     * @param jobName     作业任务名称，可选，模糊查询
     * @return 标准作业任务分页数据
     */
    public IPage<GermplasmJob> findGermplasmJobPage(int page, int size, Long germplasmId,
                                                    String jobName) {
        Page<GermplasmJob> pageObj = new Page<>(page, size);
        QueryWrapper<GermplasmJob> queryWrapper = new QueryWrapper<>();
        if (germplasmId != null) {
            queryWrapper.eq("germplasm_id", germplasmId);
        }
        if (StringUtils.isNotBlank(jobName)) {
            queryWrapper.like("job_name", jobName);
        }
        queryWrapper.orderByAsc("job_id");
        return germplasmJobMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询标准作业任务详情
     *
     * @param id 作业任务ID
     * @return 作业任务信息，不存在返回null
     */
    public GermplasmJob findById(Long id) {
        return germplasmJobMapper.selectById(id);
    }

    /**
     * 新增标准作业任务
     *
     * @param germplasmJob 作业任务信息
     * @return true成功，false失败
     */
    public boolean addGermplasmJob(GermplasmJob germplasmJob) {
        LocalDateTime now = LocalDateTime.now();
        germplasmJob.setCreateTime(now);
        germplasmJob.setUpdateTime(now);
        return germplasmJobMapper.insert(germplasmJob) > 0;
    }

    /**
     * 修改标准作业任务
     *
     * @param germplasmJob 作业任务信息
     * @return true成功，false失败
     */
    public boolean updateGermplasmJob(GermplasmJob germplasmJob) {
        germplasmJob.setUpdateTime(LocalDateTime.now());
        return germplasmJobMapper.updateById(germplasmJob) > 0;
    }

    /**
     * 批量删除标准作业任务
     *
     * @param ids 作业任务ID列表
     * @return true成功，false失败
     */
    public boolean deleteGermplasmJob(List<Long> ids) {
        return germplasmJobMapper.deleteBatchIds(ids) > 0;
    }
}
