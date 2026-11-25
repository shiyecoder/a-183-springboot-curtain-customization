package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.SysMenu;
import com.curtain.entity.SysUser;
import com.curtain.mapper.MenuMapper;
import com.curtain.mapper.UserMapper;
import com.curtain.util.JwtUtils;
import com.curtain.util.Md5Utils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户服务类
 * 处理用户相关的业务逻辑
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MenuMapper menuMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private WalletRecordService walletRecordService;

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 包含token和用户信息的Map
     */
    public Map<String, Object> login(String username, String password) {
        // 查询用户
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        // 校验密码（MD5加密后比对）
        if (!Md5Utils.md5(password).equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 校验状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }
        // 生成JWT令牌
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        // 获取用户菜单（根据角色）
        List<SysMenu> menus = new ArrayList<>();
        if (user.getRoleId() != null) {
            menus = menuMapper.selectByRoleId(user.getRoleId());
        }
        // 构建菜单树
        List<SysMenu> menuTree = buildMenuTree(menus, 0L);
        // 清除密码信息
        boolean hasPayPwd = user.getPayPassword() != null && !user.getPayPassword().isEmpty();
        user.setPassword(null);
        user.setPayPassword(null);
        user.setMenus(menuTree);
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        result.put("hasPayPassword", hasPayPwd);
        return result;
    }

    /**
     * 用户注册
     * @param user 用户信息
     * @param roleId 角色ID
     */
    @Transactional
    public void register(SysUser user, Long roleId) {
        // 校验用户名是否存在
        SysUser existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 密码MD5加密
        user.setPassword(Md5Utils.md5(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        // 插入用户
        userMapper.insert(user);
        // 插入用户角色关联（默认为客户角色）
        if (roleId == null) {
            roleId = 2L;
        }
        userMapper.insertUserRole(user.getId(), roleId);
    }

    /**
     * 分页查询用户列表
     */
    public PageResult<SysUser> getList(int pageNum, int pageSize, String username, String phone, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = userMapper.selectList(username, phone, status);
        // 清除密码
        list.forEach(u -> { u.setPassword(null); u.setPayPassword(null); });
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询用户
     */
    public SysUser getById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
            user.setPayPassword(null);
        }
        return user;
    }

    /**
     * 新增用户
     */
    @Transactional
    public void add(SysUser user) {
        SysUser existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(Md5Utils.md5(user.getPassword()));
        userMapper.insert(user);
        if (user.getRoleId() != null) {
            userMapper.insertUserRole(user.getId(), user.getRoleId());
        }
    }

    /**
     * 更新用户
     */
    @Transactional
    public void update(SysUser user) {
        userMapper.update(user);
        // 更新角色关联
        if (user.getRoleId() != null) {
            userMapper.deleteUserRole(user.getId());
            userMapper.insertUserRole(user.getId(), user.getRoleId());
        }
    }

    /**
     * 删除用户
     */
    @Transactional
    public void delete(Long id) {
        userMapper.deleteUserRole(id);
        userMapper.deleteById(id);
    }

    /**
     * 修改密码
     */
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!Md5Utils.md5(oldPassword).equals(user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        userMapper.updatePassword(id, Md5Utils.md5(newPassword));
    }

    /**
     * 更新头像
     */
    public void updateAvatar(Long id, String avatar) {
        userMapper.updateAvatar(id, avatar);
    }

    /**
     * 设置支付密码
     */
    public void setPayPassword(Long id, String payPassword) {
        userMapper.updatePayPassword(id, Md5Utils.md5(payPassword));
    }

    /**
     * 修改支付密码
     */
    public void updatePayPassword(Long id, String oldPayPassword, String newPayPassword) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPayPassword() == null || user.getPayPassword().isEmpty()) {
            throw new RuntimeException("请先设置支付密码");
        }
        if (!Md5Utils.md5(oldPayPassword).equals(user.getPayPassword())) {
            throw new RuntimeException("原支付密码错误");
        }
        userMapper.updatePayPassword(id, Md5Utils.md5(newPayPassword));
    }

    /**
     * 校验支付密码
     */
    public boolean verifyPayPassword(Long id, String payPassword) {
        SysUser user = userMapper.selectById(id);
        if (user == null || user.getPayPassword() == null || user.getPayPassword().isEmpty()) {
            return false;
        }
        return Md5Utils.md5(payPassword).equals(user.getPayPassword());
    }

    /**
     * 充值余额（需要支付密码验证）
     */
    @Transactional
    public void recharge(Long id, BigDecimal amount) {
        recharge(id, amount, null, "余额充值");
    }

    @Transactional
    public void recharge(Long id, BigDecimal amount, String relatedOrderNo, String remark) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        BigDecimal newBalance = (user.getBalance() == null ? BigDecimal.ZERO : user.getBalance()).add(amount);
        userMapper.updateBalance(id, newBalance);
        walletRecordService.addRecord(id, 1, amount, newBalance, relatedOrderNo, remark);
    }

    /**
     * 扣减余额
     */
    @Transactional
    public void deductBalance(Long id, BigDecimal amount) {
        deductBalance(id, amount, null, "订单支付");
    }

    @Transactional
    public void deductBalance(Long id, BigDecimal amount, String relatedOrderNo, String remark) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        BigDecimal currentBalance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        if (currentBalance.compareTo(amount) < 0) {
            throw new RuntimeException("余额不足，当前余额：" + currentBalance + "元，需支付：" + amount + "元");
        }
        BigDecimal newBalance = currentBalance.subtract(amount);
        userMapper.updateBalance(id, newBalance);
        walletRecordService.addRecord(id, 2, amount.negate(), newBalance, relatedOrderNo, remark);
    }

    /**
     * 退回余额
     */
    @Transactional
    public void refundBalance(Long id, BigDecimal amount) {
        refundBalance(id, amount, null, "订单退款");
    }

    @Transactional
    public void refundBalance(Long id, BigDecimal amount, String relatedOrderNo, String remark) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        BigDecimal newBalance = (user.getBalance() == null ? BigDecimal.ZERO : user.getBalance()).add(amount);
        userMapper.updateBalance(id, newBalance);
        walletRecordService.addRecord(id, 3, amount, newBalance, relatedOrderNo, remark);
    }

    /**
     * 获取用户余额
     */
    public BigDecimal getBalance(Long id) {
        SysUser user = userMapper.selectById(id);
        return user != null && user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
    }

    /**
     * 获取用户统计信息
     */
    public int getCount() {
        return userMapper.selectCount();
    }

    /**
     * 获取每月新增用户统计
     */
    public List<Map<String, Object>> getMonthlyCount() {
        return userMapper.selectMonthlyCount();
    }

    /**
     * 获取用户信息（含菜单树，用于页面刷新后恢复菜单）
     */
    public Map<String, Object> getUserInfoWithMenus(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user != null) {
            boolean hasPayPwd = user.getPayPassword() != null && !user.getPayPassword().isEmpty();
            user.setPassword(null);
            user.setPayPassword(null);
            List<SysMenu> menus = new ArrayList<>();
            if (user.getRoleId() != null) {
                menus = menuMapper.selectByRoleId(user.getRoleId());
            }
            user.setMenus(buildMenuTree(menus, 0L));
            Map<String, Object> result = new HashMap<>();
            result.put("user", user);
            result.put("menus", user.getMenus());
            result.put("hasPayPassword", hasPayPwd);
            return result;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("user", null);
        result.put("menus", new ArrayList<>());
        result.put("hasPayPassword", false);
        return result;
    }

    /**
     * 构建菜单树形结构
     * @param menus 菜单列表
     * @param parentId 父菜单ID
     * @return 菜单树
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .peek(m -> m.setChildren(buildMenuTree(menus, m.getId())))
                .collect(Collectors.toList());
    }
}
