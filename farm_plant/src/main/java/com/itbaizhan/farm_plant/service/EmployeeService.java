package com.itbaizhan.farm_plant.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_plant.entity.Employee;
import com.itbaizhan.farm_plant.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 雇员服务类
 */
@Service
@Transactional
public class EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 分页查询雇员
     *
     * @param page         当前页码
     * @param size         每页显示条数
     * @param employeeCode 雇员编码，可选，模糊查询
     * @param employeeName 雇员姓名，可选，模糊查询
     * @param employeeType 雇员类型，可选
     * @return 雇员分页数据
     */
    public IPage<Employee> findEmployeePage(int page, int size, String employeeCode,
                                            String employeeName, String employeeType) {
        Page<Employee> pageObj = new Page<>(page, size);
        QueryWrapper<Employee> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(employeeCode)) {
            queryWrapper.like("employee_code", employeeCode);
        }
        if (StringUtils.isNotBlank(employeeName)) {
            queryWrapper.like("employee_name", employeeName);
        }
        if (StringUtils.isNotBlank(employeeType)) {
            queryWrapper.eq("employee_type", employeeType);
        }
        queryWrapper.orderByAsc("employee_id");
        return employeeMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询雇员详情
     *
     * @param id 雇员ID
     * @return 雇员信息，不存在返回null
     */
    public Employee findById(Long id) {
        return employeeMapper.selectById(id);
    }

    /**
     * 新增雇员
     *
     * @param employee 雇员信息
     * @return true成功，false失败
     */
    public boolean addEmployee(Employee employee) {
        LocalDateTime now = LocalDateTime.now();
        employee.setCreateTime(now);
        employee.setUpdateTime(now);
        return employeeMapper.insert(employee) > 0;
    }

    /**
     * 修改雇员
     *
     * @param employee 雇员信息
     * @return true成功，false失败
     */
    public boolean updateEmployee(Employee employee) {
        employee.setUpdateTime(LocalDateTime.now());
        return employeeMapper.updateById(employee) > 0;
    }

    /**
     * 批量删除雇员
     *
     * @param ids 雇员ID列表
     * @return true成功，false失败
     */
    public boolean deleteEmployee(List<Long> ids) {
        return employeeMapper.deleteBatchIds(ids) > 0;
    }
}
