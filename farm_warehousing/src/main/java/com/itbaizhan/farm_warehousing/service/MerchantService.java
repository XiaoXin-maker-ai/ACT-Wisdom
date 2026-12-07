package com.itbaizhan.farm_warehousing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_warehousing.entity.Merchant;
import com.itbaizhan.farm_warehousing.mapper.MerchantMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 往来单位服务类
 */
@Service
@Transactional
public class MerchantService {
    @Autowired
    private MerchantMapper merchantMapper;

    /**
     * 分页查询往来单位
     *
     * @param page         当前页码
     * @param size         每页显示条数
     * @param merchantName 单位名称，可选
     * @param merchantCode 单位编码，可选
     * @param merchantType 单位类型，可选
     * @return 往来单位分页数据
     */
    public IPage<Merchant> findMerchantPage(int page, int size, String merchantName,
                                            String merchantCode, Integer merchantType) {
        Page<Merchant> pageObj = new Page<>(page, size);
        QueryWrapper<Merchant> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(merchantName)) {
            queryWrapper.like("merchant_name", merchantName);
        }
        if (StringUtils.isNotBlank(merchantCode)) {
            queryWrapper.like("merchant_code", merchantCode);
        }
        if (merchantType != null) {
            queryWrapper.eq("merchant_type", merchantType);
        }
        queryWrapper.orderByDesc("id");
        return merchantMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询往来单位详情
     *
     * @param id 往来单位ID
     * @return 往来单位信息，不存在返回null
     */
    public Merchant findById(Long id) {
        return merchantMapper.selectById(id);
    }

    /**
     * 新增往来单位
     *
     * @param merchant 往来单位信息
     * @return true成功，false失败
     */
    public boolean addMerchant(Merchant merchant) {
        String userName = SecurityUtil.getUserName();
        LocalDateTime now = LocalDateTime.now();
        merchant.setCreateBy(userName);
        merchant.setUpdateBy(userName);
        merchant.setCreateTime(now);
        merchant.setUpdateTime(now);
        return merchantMapper.insert(merchant) > 0;
    }

    /**
     * 修改往来单位
     *
     * @param merchant 往来单位信息
     * @return true成功，false失败
     */
    public boolean updateMerchant(Merchant merchant) {
        merchant.setUpdateBy(SecurityUtil.getUserName());
        merchant.setUpdateTime(LocalDateTime.now());
        return merchantMapper.updateById(merchant) > 0;
    }

    /**
     * 删除往来单位
     *
     * @param ids 往来单位ID列表
     * @return true成功，false失败
     */
    public boolean deleteMerchant(List<Long> ids) {
        return merchantMapper.deleteBatchIds(ids) > 0;
    }
}
