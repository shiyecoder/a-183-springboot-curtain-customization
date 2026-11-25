package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.SysUser;
import com.curtain.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 用户管理控制器
 * 处理用户CRUD操作及个人信息管理
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /** 分页查询用户列表 */
    @GetMapping("")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        PageResult<SysUser> result = userService.getList(pageNum, pageSize, username, phone, status);
        return Result.success(result);
    }

    /** 根据ID查询用户 */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        return Result.success(user);
    }

    /** 获取当前登录用户信息（含菜单） */
    @GetMapping("/info")
    public Result<Map<String, Object>> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> data = userService.getUserInfoWithMenus(userId);
        return Result.success(data);
    }

    /** 新增用户 */
    @PostMapping
    public Result<?> add(@RequestBody SysUser user) {
        try {
            userService.add(user);
            return Result.success("新增成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 更新用户 */
    @PutMapping
    public Result<?> update(@RequestBody SysUser user) {
        userService.update(user);
        return Result.success("更新成功");
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success("删除成功");
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        try {
            userService.updatePassword(userId, oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 更新头像 */
    @PutMapping("/avatar")
    public Result<?> updateAvatar(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String avatar = params.get("avatar");
        userService.updateAvatar(userId, avatar);
        return Result.success("头像更新成功");
    }

    /** 更新个人信息 */
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody SysUser user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        userService.update(user);
        return Result.success("个人信息更新成功");
    }

    /** 设置支付密码 */
    @PostMapping("/pay-password")
    public Result<?> setPayPassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String payPassword = params.get("payPassword");
        if (payPassword == null || payPassword.length() != 6 || !payPassword.matches("\\d{6}")) {
            return Result.error("支付密码必须为6位数字");
        }
        userService.setPayPassword(userId, payPassword);
        return Result.success("支付密码设置成功");
    }

    /** 修改支付密码 */
    @PutMapping("/pay-password")
    public Result<?> updatePayPassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPayPassword = params.get("oldPayPassword");
        String newPayPassword = params.get("newPayPassword");
        if (newPayPassword == null || newPayPassword.length() != 6 || !newPayPassword.matches("\\d{6}")) {
            return Result.error("支付密码必须为6位数字");
        }
        try {
            userService.updatePayPassword(userId, oldPayPassword, newPayPassword);
            return Result.success("支付密码修改成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 充值余额 */
    @PostMapping("/recharge")
    public Result<?> recharge(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String payPassword = params.get("payPassword");
        String amountStr = params.get("amount");
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("充值金额必须大于0");
            }
            if (amount.compareTo(new BigDecimal("50000")) > 0) {
                return Result.error("单次充值金额不能超过50000元");
            }
            // 校验支付密码
            if (!userService.verifyPayPassword(userId, payPassword)) {
                return Result.error("支付密码错误");
            }
            userService.recharge(userId, amount);
            BigDecimal newBalance = userService.getBalance(userId);
            return Result.success("充值成功", newBalance);
        } catch (NumberFormatException e) {
            return Result.error("金额格式不正确");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 获取余额 */
    @GetMapping("/balance")
    public Result<BigDecimal> getBalance(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getBalance(userId));
    }
}
