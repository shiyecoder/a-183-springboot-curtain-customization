package com.curtain.controller;

import com.curtain.common.Result;
import com.curtain.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 仪表盘控制器
 * 提供首页数据统计接口，包括各类图表数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductionService productionService;

    @Autowired
    private InventoryService inventoryService;

    // 订单状态名称映射
    private static final Map<Integer, String> ORDER_STATUS_NAMES = new HashMap<>();
    static {
        ORDER_STATUS_NAMES.put(0, "待确认");
        ORDER_STATUS_NAMES.put(1, "已确认");
        ORDER_STATUS_NAMES.put(2, "生产中");
        ORDER_STATUS_NAMES.put(3, "已完成");
        ORDER_STATUS_NAMES.put(4, "已取消");
    }

    // 生产状态名称映射
    private static final Map<Integer, String> PROD_STATUS_NAMES = new HashMap<>();
    static {
        PROD_STATUS_NAMES.put(0, "待生产");
        PROD_STATUS_NAMES.put(1, "生产中");
        PROD_STATUS_NAMES.put(2, "已完成");
        PROD_STATUS_NAMES.put(3, "已暂停");
    }

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();

        // 基础统计
        stats.put("orderCount", orderService.getCount());
        stats.put("userCount", userService.getCount());
        stats.put("productCount", productService.getCount());
        Map<String, Object> incomeData = orderService.getTotalIncome();
        stats.put("totalIncome", incomeData != null ? incomeData.get("totalIncome") : 0);

        // 订单状态分布（饼图）- 转换 {status,count} → {name,value}
        List<Map<String, Object>> orderStatusList = orderService.getStatusCount().stream()
                .map(item -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", ORDER_STATUS_NAMES.getOrDefault(((Number) item.get("status")).intValue(), "未知"));
                    m.put("value", item.get("count"));
                    return m;
                }).collect(Collectors.toList());
        stats.put("orderStatusList", orderStatusList);

        // 近7天订单趋势（折线图）
        stats.put("recentOrderList", orderService.getRecentDaysCount());

        // 产品销量TOP5（柱状图）
        stats.put("topSalesList", productService.getTopSales());

        // 库存预警（柱状图）- 转换 itemName → name
        List<Map<String, Object>> inventoryWarningList = inventoryService.getWarningList().stream()
                .map(item -> {
                    Map<String, Object> m = new HashMap<>(item);
                    if (m.containsKey("itemName")) {
                        m.put("name", m.remove("itemName"));
                    }
                    return m;
                }).collect(Collectors.toList());
        stats.put("inventoryWarningList", inventoryWarningList);

        // 月度收入趋势（折线图）
        stats.put("monthlyIncomeList", orderService.getMonthlyIncome());

        // 生产任务状态分布（饼图）- 转换 {status,count} → {name,value}
        List<Map<String, Object>> productionStatusList = productionService.getStatusCount().stream()
                .map(item -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", PROD_STATUS_NAMES.getOrDefault(((Number) item.get("status")).intValue(), "未知"));
                    m.put("value", item.get("count"));
                    return m;
                }).collect(Collectors.toList());
        stats.put("productionStatusList", productionStatusList);

        // 用户增长趋势（折线图）
        stats.put("userMonthlyList", userService.getMonthlyCount());

        return Result.success(stats);
    }
}
