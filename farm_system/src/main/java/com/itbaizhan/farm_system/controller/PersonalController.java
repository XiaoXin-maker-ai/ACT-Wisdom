package com.itbaizhan.farm_system.controller;

import com.itbaizhan.farm_common.result.BaseResult;
import com.itbaizhan.farm_common.util.SecurityUtil;
import com.itbaizhan.farm_system.entity.User;
import com.itbaizhan.farm_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

/**
 * 个人中心控制器
 * 提供用户个人信息管理相关接口
 */
@RestController
@RequestMapping("/personal")
public class PersonalController {
    @Autowired
    private UserService userService;

    /**
     * 查询当前用户个人信息
     * @return 用户的个人信息
     */
    @GetMapping("/info")
    public BaseResult<User> getUserInfo(){
        //获取当前登录用户名
        String userName= SecurityUtil.getUserName();
        //根据用户名查询用户信息
        User user  = userService.findUserByName(userName);

        //返回用户信息
        return BaseResult.ok(user);
    }

    /**
     * 修改当前用户个人信息
     * @param user 修改后的用户信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public BaseResult updateUserInfo(@RequestBody User user){
        // 始终使用当前登录账号定位用户，避免客户端遗漏或篡改 userName
        String currentUserName = SecurityUtil.getUserName();
        user.setUserName(currentUserName);
        user.setUpdateBy(currentUserName);
        //修改用户信息
        userService.updateCurrentUserInfo(user);
        return BaseResult.ok();
    }
    /**
     * 修改当前用户密码
     * 用户需要提供当前密码和新密码进行验证和修改
     *
     * @param currentPassword 当前密码
     * @param newPassword 新密码
     * @param confirmPassword 确认新密码
     * @return 操作结果
     */
    @PutMapping("/password")
    public BaseResult updatePassword(@RequestParam String currentPassword,
                                     @RequestParam String newPassword,
                                     @RequestParam String confirmPassword) {
        // 获取当前登录用户名
        String currentUserName = SecurityUtil.getUserName();

        // 调用service层处理业务逻辑
        userService.updateCurrentUserPassword(currentPassword, newPassword,
                confirmPassword, currentUserName);
        return BaseResult.ok();
    }

}
