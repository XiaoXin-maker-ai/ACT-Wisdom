package com.itbaizhan.farm_system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.exception.BusException;
import com.itbaizhan.farm_common.result.CodeEnum;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_system.entity.Permission;
import com.itbaizhan.farm_system.entity.Role;
import com.itbaizhan.farm_system.entity.User;
import com.itbaizhan.farm_system.mapper.PermissionMapper;
import com.itbaizhan.farm_system.mapper.RoleMapper;
import com.itbaizhan.farm_system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/*
***************角色服务层********************
 */
@Service
@Transactional
public class RoleService {
    @Autowired
    private RoleMapper roleMapper;//角色
    @Autowired
    public UserMapper userMapper;//用户
    @Autowired
    private PermissionMapper permissionMapper;//权限
    /**
     * 分页查询角色
     * @param page 当前页
     * @param size 每页显示条数
     * @param roleName 角色名称
     * @param status 角色状态
     * @return 角色分页数据
     */
    public IPage<Role> findRolePage(int page, int size, String roleName, String status) {
        Page<Role> pageObj = new Page<>(page, size);
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(roleName)) {
            queryWrapper.eq("role_name", roleName);
        }
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("role_sort");
        return roleMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据ID查询角色（包含权限信息）
     * @param id 角色ID
     * @return 角色信息，包含权限列表，不存在返回null
     */
    public Role findById(Long id){
        //查询角色基本信息
        Role role = roleMapper.selectById(id);
        if(role != null){
            //查询角色对应的权限ID列表
            List<Long> permissionIds=roleMapper.selectRolePermissionIds(id);
            if(permissionIds != null && !permissionIds.isEmpty()){
                List<Permission> permissions=permissionMapper.selectBatchIds(permissionIds);
                role.setPermissions(permissions);
            }
        }
        return role;
    }

    /**
     * 新增角色
     * @param role 角色信息
     * @return true成功，false失败
     */
    public boolean addRole(Role role){
        //检查角色名称是否存在
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_name", role.getRoleName());
        Role existRole = roleMapper.selectOne(queryWrapper);
        if(existRole != null){
            //角色已存在
            throw new BusException(CodeEnum.SYS_ROLE_EXIST);
        }
        role.setCreateTime(LocalDateTime.now());//创建时间
        role.setStatus("0");//默认正常状态
        //添加创建人，创建时间，修改人，修改时间
        String userName= SecurityUtil.getUserName();
        role.setCreateBy(userName);
        role.setUpdateBy(userName);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        return roleMapper.insert(role) > 0;//insert添加
    }

    /**
     * 修改角色
     * @param role 角色信息
     * @return true成功，false失败
     */
    public boolean updateRole(Role role){
        //检查角色名称是否存在(排除自己)
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_name", role.getRoleName())
                    .ne("role_id", role.getRoleId());
        Role existRole = roleMapper.selectOne(queryWrapper);
        if(existRole != null){
            //用户名称已存在
            throw new BusException(CodeEnum.SYS_ROLE_EXIST);
        }
        role.setUpdateTime(LocalDateTime.now());//修改时间
        return  roleMapper.updateById(role) > 0;
    }

    /**
     * 修改角色状态
     * @param roleId 角色ID
     * @param status 角色状态
     * @return true成功，false失败
     */
    public boolean updateRoleStatus(Long roleId,String status){
        Role role=new Role();
        role.setRoleId(roleId);
        role.setStatus(status);
        role.setUpdateTime(LocalDateTime.now());
        return  roleMapper.updateById(role) > 0;
    }

    /**
     * 删除角色
     * @param ids 角色ID列表
     * @return true成功，false失败
     */
    public boolean deleteRole(List<Long> ids){
        //删除角色权限关联
        roleMapper.deleteRolePermissionByRoleIds(ids);
        //删除用户角色关联
        roleMapper.deleteUserRolesByRoleIds(ids);
        //删除角色
        return roleMapper.deleteBatchIds(ids) > 0;
    }
    /**
     * 获取角色下拉列表
     * @return 正常状态的角色列表
     */
    public List<Role> getRoleSelectList(){
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "0");//0表示正常
        queryWrapper.orderByDesc("role_sort");
        queryWrapper.select("role_id","role_name");
        return roleMapper.selectList(queryWrapper);
    }

    /**
     * 修改角色状态
     * @param roleId 角色ID
     * @param status 角色状态
     * @return true成功，false失败
     */
    public boolean updateStatus(Long roleId,String status){
        return false;
    }

    /**
     * 查询已分配该角色的用户列表
     * @param roleId 角色ID
     * @param page 当前页
     * @param size 每页显示条数
     * @param userName 用户名称
     * @return 已分配该角色的用户分页数据
     */
    public IPage<User> getAssignedUser(Long roleId,int page,int size,String userName){
        Page<User> pageObj = new Page<>(page, size);
        //查询已分配该角色的用户id
        List<Long> userIds=roleMapper.selectRoleUserIds(roleId);
        if(userIds.isEmpty()){
            return pageObj;//返回空页面
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("user_id", userIds);
        if(StringUtils.isNotBlank(userName)){
            queryWrapper.and(wrapper -> wrapper.like("user_name", userName)
                    .or()
                    .like("nick_name", userName));
        }
        queryWrapper.eq("status","0");//只查询正常状态的用户
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectPage(pageObj,queryWrapper);
    }

    /**
     * 查询未分配该角色的用户列表
     * @param roleId 角色ID
     * @param page 当前页
     * @param size 每页显示条数
     * @param userName 用户名称
     * @return 已分配该角色的用户分页数据
     */

    public IPage<User> getUnAssignedUser(Long roleId, int page, int size, String userName) {
        Page<User> pageObj = new Page<>(page, size);
        //查询已分配该角色的用户id
        List<Long> userIds = roleMapper.selectRoleUserIds(roleId);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (!userIds.isEmpty()) {
            queryWrapper.notIn("user_id", userIds);
        }
        if (StringUtils.isNotBlank(userName)) {
            queryWrapper.and(wrapper -> wrapper.like("user_name", userName)
                    .or()
                    .like("nick_name", userName));
        }
        queryWrapper.eq("status", "0");//只查询正常状态的用户
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 批量选择用户取消角色
     * @param roleId 用户id
     * @param userIds 用户id列表
     * @return true成功，false失败
     */
    public boolean cancelRoleFromUsers(Long roleId,List<Long> userIds){
        if(userIds==null||userIds.isEmpty()){
            return false;
        }
        roleMapper.deleteUserRolesByRoleIdAndUserIds(roleId,userIds);
        return true;
    }
    /**
     * 批量选择用户分配角色
     * @param roleId 角色id
     * @param userIds 用户id列表
     * @return true成功，false失败
     */
    public boolean assignRoleToUsers(Long roleId,List<Long> userIds){
        if (userIds==null||userIds.isEmpty()){
            return false;
        }
        for (Long userId : userIds) {
            //检查关联是否存在
            int count=roleMapper.countUserRoleExists(roleId,userId);
            if(count==0){
                //插入用户角色关联
                roleMapper.insertUserRole(roleId,userId);
            }
        }
        return true;
    }

    /**
     * 分配角色权限
     * @param roleId 角色id
     * @param PermissionIds 权限id列表
     * @return true成功，false失败
     */
    public boolean assignPermissions(Long roleId,List<Long> PermissionIds){
        //删除角色已有权限
        roleMapper.deleteRolePermissionByRoleIds(Collections.singletonList(roleId));
        //如果PermissionIds不为空，则插入新的权限关联
        if(PermissionIds!=null&&!PermissionIds.isEmpty()){
            roleMapper.insertRolePermissions(roleId,PermissionIds);
        }
        return true;
    }

    /**
     * 获取角色权限对象列表
     * @param roleId 角色id
     * @return true成功，false失败
     */
    public List<Permission> getRolePermissions(Long roleId){
        List<Long> permissionIds= roleMapper.selectRolePermissionIds(roleId);
        if(permissionIds!=null&&!permissionIds.isEmpty()){
            return permissionMapper.selectBatchIds(permissionIds);
        }
        return Arrays.asList();
    }
}
