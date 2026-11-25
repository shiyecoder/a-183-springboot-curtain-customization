package com.curtain.controller;

import com.curtain.common.PageResult;
import com.curtain.common.Result;
import com.curtain.entity.CurtainOrder;
import com.curtain.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /** 分页查询订单列表（管理员查看所有，客户只看自己的） */
    @GetMapping("")
    public Result<PageResult<CurtainOrder>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String customerName) {
        return Result.success(orderService.getList(pageNum, pageSize, orderNo, status, userId, customerName));
    }

    /** 查询我的订单（客户用） */
    @GetMapping("/my")
    public Result<PageResult<CurtainOrder>> myOrders(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(orderService.getList(pageNum, pageSize, orderNo, status, userId, null));
    }

    /** 根据ID查询订单 */
    @GetMapping("/{id}")
    public Result<CurtainOrder> getById(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    /** 新增订单 */
    @PostMapping
    public Result<?> add(@RequestBody CurtainOrder order, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        order.setUserId(userId);
        orderService.add(order);
        return Result.success("订单创建成功", order);
    }

    /** 更新订单 */
    @PutMapping
    public Result<?> update(@RequestBody CurtainOrder order) {
        orderService.update(order);
        return Result.success("更新成功");
    }

    /** 删除订单 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        orderService.delete(id);
        return Result.success("删除成功");
    }

    /** 更新订单状态 */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        if (status == 5) {
            orderService.closeOrder(id, null, 5);
            return Result.success("订单已取消，余额已处理");
        }
        if (status == 6) {
            orderService.rejectOrder(id);
            return Result.success("订单已拒绝，余额已退回");
        }
        orderService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    /** 支付订单 */
    @PostMapping("/pay")
    public Result<?> payOrder(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long orderId = Long.valueOf(params.get("orderId"));
        String payPassword = params.get("payPassword");
        try {
            orderService.payOrder(orderId, userId, payPassword);
            return Result.success("支付成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 用户取消订单（含退款） */
    @PostMapping("/cancel")
    public Result<?> cancelOrder(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long orderId = Long.valueOf(params.get("orderId").toString());
        try {
            orderService.cancelOrder(orderId, userId);
            return Result.success("订单已取消");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
