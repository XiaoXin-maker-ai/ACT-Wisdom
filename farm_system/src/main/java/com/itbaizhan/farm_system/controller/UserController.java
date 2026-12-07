package com.itbaizhan.farm_system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_system.entity.User;
import com.itbaizhan.farm_system.service.UserService;
import lombok.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

//***********************控制器*******************


@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    /**
     * 根据id查询用户
     * @param id 用户id
     * @return 用户详情
     */
    @GetMapping("/getUserById")
    public BaseResult<User> findById(Long id)
    {
        User user=userService.findById(id);
        return BaseResult.ok(user);
    }

    /**
     * 分页查询用户列表
     * @param page 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @param userName 用户名，可选
     * @param status 用户状态，可选
     * @return 用户分页结果
     */

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('/user/list')")
    public BaseResult<IPage<User>> getUserList(
            @RequestParam(value = "pageNum",defaultValue = "1") int page,
            @RequestParam(value = "pageSize",defaultValue = "10") int pageSize,
            @RequestParam(value ="userName",required = false)String userName,
            @RequestParam(value = "status",required = false)String status){
        IPage<User> userPage=userService.finUserPage(page,pageSize,userName,status);
        return BaseResult.ok(userPage);
    }

    /**
    *新增用户
    * user 用户信息
    * return操作结果
     */
    @PostMapping("/addUser")
    public BaseResult addUser(@RequestBody User user){
        userService.addUser(user);
        return BaseResult.ok();
    }

    /**
     * 修改用户
     * @param user 用户信息
     * @return 操作结果
     */
    @PutMapping("/updateUser")
    public BaseResult updateUser(@RequestBody User user){
        userService.updateUser(user);
        return BaseResult.ok();
    }

    /**
     * 重置密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 操作结果
     */
    @PutMapping("/resetPassword")
    public BaseResult resetPassword(Long userId,String newPassword){
        userService.resetPassword(userId,newPassword);
        return BaseResult.ok();
    }

    /**
     * 修改用户状态
     * @param userId 用户ID
     * @param status 新状态
     * @return 操作结果
     */
    @PutMapping("/changeStatus")
    public BaseResult changeStatus(Long userId,String status){
        userService.updateStatus(userId,status);
        return BaseResult.ok();
    }

    /**
     * 删除用户
     * @param ids 用户id字符串，多个id用逗号分割
     * @return 操作结果
     */
    @DeleteMapping("/deleteUser")
    public BaseResult deleteUser(String ids){
        List<Long> idList= Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        userService.deleteUser(idList);
        return BaseResult.ok();
    }

    /**
     * 分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 操作结果
     */
    @PutMapping("/assignRoles")
    public BaseResult assignRoles(@RequestParam("userId")Long userId,
                                  @RequestParam(value = "roleIds",required = false)List<Long> roleIds
                                  ){
        userService.assignRole(userId,roleIds);
        return BaseResult.ok();
    }

    /**
     * 获取当前登录用户名
     * @return 用户名
     */
    @GetMapping("/getUsername")
    public BaseResult<String> getUsername(){
        String userName= SecurityUtil.getUserName();
        return BaseResult.ok(userName);
    }
}
