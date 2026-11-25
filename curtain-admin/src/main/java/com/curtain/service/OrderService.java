package com.curtain.service;

import com.curtain.common.PageResult;
import com.curtain.entity.CurtainOrder;
import com.curtain.mapper.OrderMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 订单服务类
 * 处理订单相关的业务逻辑
 */
@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductionService productionService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private InventoryService inventoryService;

    /** 分页查询订单列表 */
    public PageResult<CurtainOrder> getList(int pageNum, int pageSize, String orderNo, Integer status, Long userId, String customerName) {
        PageHelper.startPage(pageNum, pageSize);
        List<CurtainOrder> list = orderMapper.selectList(orderNo, status, userId, customerName);
        PageInfo<CurtainOrder> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /** 根据ID查询订单 */
    public CurtainOrder getById(Long id) {
        return orderMapper.selectById(id);
    }

    /** 新增订单（自动生成订单编号，状态为待支付） */
    public void add(CurtainOrder order) {
        // 生成订单编号: ORD + 年月日 + 6位随机序号
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String orderNo = "ORD" + dateStr + String.format("%06d", (long)(Math.random() * 999999));
        order.setOrderNo(orderNo);
        if (order.getStatus() == null) {
            order.setStatus(0); // 待支付
        }
        if (order.getPaymentStatus() == null) {
            order.setPaymentStatus(0); // 未支付
        }
        orderMapper.insert(order);
    }

    /** 关闭订单（取消/拒绝，如已支付则退款） */
    @Transactional
    public void closeOrder(Long orderId, Long userId, Integer finalStatus) {
        CurtainOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (userId != null && !order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (finalStatus == null || (finalStatus != 5 && finalStatus != 6)) {
            throw new RuntimeException("不支持的关闭状态");
        }
        if (order.getStatus() == 4 || order.getStatus() == 5 || order.getStatus() == 6) {
            throw new RuntimeException("当前订单已结束，不能重复操作");
        }
        if (order.getPaymentStatus() != null && order.getPaymentStatus() == 1) {
            userService.refundBalance(order.getUserId(), order.getTotalPrice(), order.getOrderNo(), finalStatus == 5 ? "订单取消退款" : "订单拒绝退款");
            orderMapper.updateRefundStatus(orderId, finalStatus);
            return;
        }
        orderMapper.updateStatus(orderId, finalStatus);
    }

    /** 支付订单（余额支付） */
    @Transactional
    public void payOrder(Long orderId, Long userId, String payPassword) {
        CurtainOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }
        // 校验支付密码
        if (!userService.verifyPayPassword(userId, payPassword)) {
            throw new RuntimeException("支付密码错误");
        }
        // 扣减余额
        BigDecimal amount = order.getTotalPrice();
        userService.deductBalance(userId, amount, order.getOrderNo(), "窗帘定制订单支付");
        // 更新订单支付状态
        orderMapper.updatePaymentStatus(orderId, 1, new Date(), 1); // 已支付待确认
    }

    /** 取消订单（用户取消，如已支付则退款） */
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        CurtainOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new RuntimeException("当前订单状态不允许取消");
        }
        closeOrder(orderId, userId, 5);
    }

    /** 管理员拒绝订单（退回余额） */
    @Transactional
    public void rejectOrder(Long orderId) {
        closeOrder(orderId, null, 6);
    }

    /** 更新订单 */
    public void update(CurtainOrder order) {
        orderMapper.update(order);
    }

    /** 删除订单 */
    public void delete(Long id) {
        orderMapper.deleteById(id);
    }

    /** 更新订单状态 */
    @Transactional
    public void updateStatus(Long id, Integer status) {
        CurtainOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (status != null && status == 3 && (order.getStatus() == null || order.getStatus() != 3)) {
            Integer consumeQuantity = calcMaterialConsume(order);
            if (order.getMaterialId() != null && consumeQuantity > 0) {
                materialService.deductStock(order.getMaterialId(), consumeQuantity);
                if (order.getMaterialName() != null && !order.getMaterialName().isEmpty()) {
                    inventoryService.deductMaterialInventory(order.getMaterialName(), consumeQuantity);
                }
            }
            productionService.createOrStartByOrder(order);
        }
        orderMapper.updateStatus(id, status);
        if (status != null && status == 4) {
            productionService.completeByOrderId(id);
        }
    }

    private Integer calcMaterialConsume(CurtainOrder order) {
        if (order.getWidth() == null || order.getHeight() == null || order.getQuantity() == null) {
            return 0;
        }
        BigDecimal consume = order.getWidth()
                .multiply(order.getHeight())
                .multiply(BigDecimal.valueOf(order.getQuantity()));
        return consume.setScale(0, RoundingMode.UP).intValue();
    }

    /** 查询订单总数 */
    public int getCount() {
        return orderMapper.selectCount();
    }

    /** 查询各状态订单数量 */
    public List<Map<String, Object>> getStatusCount() {
        return orderMapper.selectStatusCount();
    }

    /** 查询近7天订单趋势 */
    public List<Map<String, Object>> getRecentDaysCount() {
        return orderMapper.selectRecentDaysCount();
    }

    /** 查询月度收入 */
    public List<Map<String, Object>> getMonthlyIncome() {
        return orderMapper.selectMonthlyIncome();
    }

    /** 查询总收入 */
    public Map<String, Object> getTotalIncome() {
        return orderMapper.selectTotalIncome();
    }
}
