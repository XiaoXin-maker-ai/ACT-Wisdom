package com.itbaizhan.farm_system.service;
/*
*****************服务层*********************
 */

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itbaizhan.farm_common.exception.BusException;
import com.itbaizhan.farm_common.result.CodeEnum;
import com.itbaizhan.farm_system.entity.Permission;
import com.itbaizhan.farm_system.entity.Role;
import com.itbaizhan.farm_system.entity.User;
import com.itbaizhan.farm_system.mapper.PermissionMapper;
import com.itbaizhan.farm_system.mapper.RoleMapper;
import com.itbaizhan.farm_system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;


    /**
    根据id查询用户
    @param id
    @return 用户
     */
    public User findById(Long id) {
        //查询用户基本信息
        User user = userMapper.selectById(id);
        if (user != null) {
            //查询用户的角色id列表
            List<Long> roleIds = userMapper.selectUserRoleIds(id);
            if (roleIds != null && !roleIds.isEmpty()) {//拥有角色
                //查询角色详细信息
                List<Role> roles = roleMapper.selectBatchIds(roleIds);
                //为每个角色查询权限信息
                for (Role role : roles) {
                    List<Long> permissionIds = roleMapper.selectRolePermissionIds(role.getRoleId());
                    if (permissionIds != null && !permissionIds.isEmpty()) {
                        List<Permission> permissions = permissionMapper.selectBatchIds(permissionIds);
                        role.setPermissions(permissions);
                    }
                }
                user.setRoles(roles);
            }
        }
        return user;
    }

    /**
     *添加用户
     *@para user 用户信息
     * @return 操作结果
     */
    public boolean addUser(User user) {
        //检查用户名是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", user.getUserName());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null) {
            throw new BusException(CodeEnum.SYS_SUER_EXIST);//如果存在,抛出异常
        }
        //设置默认值
        user.setCreateTime(LocalDateTime.now());//当前创建时间
        user.setStatus("0");//默认状态(正常)
        //默认密码
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword("123456");
        }
        // 加密密码
        String password = passwordEncoder.encode(user.getPassword());
        user.setPassword(password);
        //保存用户
        return userMapper.insert(user) > 0;
    }


    /**
     *修改用户
     * @param user 用户信息
     * @return 是否成功
     */
    public boolean updateUser(User user) {
        //检查用户名是否重复(排除自己)
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", user.getUserName())
                .ne("user_name", user.getUserName())
                .ne("user_id", user.getUserId());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null) {
            throw new BusException(CodeEnum.SYS_SUER_EXIST);
        }
        //设置更新时间
        user.setUpdateTime(LocalDateTime.now());
        //如果密码为空，则不更新密码
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword(null);
        }else{
            //加密密码
            String password = passwordEncoder.encode(user.getPassword());
            user.setPassword(password);
        }
        return userMapper.updateById(user) > 0;
    }

    /**
     *重置用户密码
     * @param userId 用户信息
     * @newPassword 新密码
     * @return  操作结果
     */
    public boolean resetPassword(Long userId, String newPassword) {
        User user = new User();
        user.setUserId(userId);
        user.setPassword(newPassword);
        user.setPwdUpdateDate(LocalDateTime.now());//密码修改时间
        user.setUpdateTime(LocalDateTime.now());//对象修改时间
        return userMapper.updateById(user) > 0;
    }

    /**
     *修改用户状态
     * @param userId 用户id
     * @status 状态
     * @return  操作结果
     */
    public boolean updateStatus(Long userId, String status) {
        User user = new User();
        user.setUserId(userId);
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.updateById(user) > 0;
    }

    /**
     * 删除用户
     * @param ids 用户id列表
     * @return 操作结果
     */
    public boolean deleteUser(List<Long> ids) {
        //删除用户角色关联
        userMapper.deleteUserRoleByUserIds(ids);
        //删除用户
        return userMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 分页查询用户
     *
     * @param page     当前页
     * @param size     每页大小
     * @param userName 用户名
     * @param status   状态
     * @return 分页结果
     */
    public IPage<User> finUserPage(Integer page, Integer size, String userName, String status) {
        Page<User> pageObj = new Page<>(page, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();

        if (StringUtils.hasText(userName)) {
            queryWrapper
                    .like("user_name", userName)
                    .or()
                    .like("nick_name", userName);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectPage(pageObj, queryWrapper);
    }
    public boolean assignRole(Long userId, List<Long> roleIds) {
        //删除用户已有角色关联
        userMapper.deleteUserRoleByUserIds(Collections.singletonList(userId));
        //插入新的角色关联
        if(roleIds != null && !roleIds.isEmpty()) {
            userMapper.insertUserRoles(userId, roleIds);
        }
        return true;
    }

    /**
     * 根据用户名查询用户
     * @param userName 用户名
     * @return 用户
     */
    public User findUserByName(String userName) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", userName);
        return  userMapper.selectOne(queryWrapper);
    }

    /**
     * 根据用户名查询用户所有权限
     * @param username 用户名
     * @return 权限列表
     */
    public List<Permission> findAllPermission(String username) {
       return userMapper.selectUserPermissions(username);
    }

    /**
     * 根据用户名修改当前登录用户的个人信息
     * @param user 用户信息
     * @return 修改结果
     */
    public boolean updateCurrentUserInfo(User user) {
        //根据用户名查询当前用户
        User currentUser= findUserByName(user.getUserName());
        if(currentUser==null){
            throw new BusException(CodeEnum.PERSONAL_USER_NOT_FOUND);
        }
        //修改数据
        if(user.getNickName()!=null){
            currentUser.setNickName(user.getNickName());
        }
        if(user.getPhonenumber()!=null){
            currentUser.setPhonenumber(user.getPhonenumber());
        }
        if(user.getEmail()!=null){
            currentUser.setEmail(user.getEmail());
        }
        if(user.getSex()!=null){
            currentUser.setSex(user.getSex());
        }
        currentUser.setUpdateTime(LocalDateTime.now());
        currentUser.setUpdateBy(user.getUpdateBy());
        //执行更新

        return userMapper.updateById(currentUser) > 0;
    }
    /**
     * 修改当前用户密码
     * 验证当前密码后更新为新密码
     *
     * @param currentPassword 当前密码
     * @param newPassword 新密码
     * @param confirmPassword 确认新密码
     * @param currentUserName 当前登录用户名
     * @return 修改结果
     */
    public boolean updateCurrentUserPassword(String currentPassword,
                                             String newPassword,
                                             String confirmPassword,
                                             String currentUserName) {
        // 参数校验
        if (currentPassword == null || currentPassword.trim().isEmpty()
                || newPassword == null || newPassword.trim().isEmpty()) {
            throw new BusException(CodeEnum.PERSONAL_PASSWORD_EMPTY);
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BusException(CodeEnum.PERSONAL_PASSWORD_NOT_MATCH);
        }

        // 根据用户名查询用户信息
        User user = findUserByName(currentUserName);
        if (user == null) {
            throw new BusException(CodeEnum.PERSONAL_USER_NOT_FOUND);
        }

        // 验证当前密码
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusException(CodeEnum.PERSONAL_CURRENT_PASSWORD_ERROR);
        }

        // 加密新密码
        String encodedNewPassword = passwordEncoder.encode(newPassword);

        // 更新密码
        user.setPassword(encodedNewPassword);
        user.setPwdUpdateDate(LocalDateTime.now());
        user.setUpdateBy(currentUserName);
        user.setUpdateTime(LocalDateTime.now());

        // 更新用户密码
        int result = userMapper.updateById(user);
        return result > 0;
    }


}

