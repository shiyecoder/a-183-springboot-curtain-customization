<template>
  <div class="dashboard">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card card-blue">
          <div class="stat-info">
            <div class="stat-value">{{ stats.userCount || 0 }}</div>
            <div class="stat-label">用户总数</div>
          </div>
          <el-icon class="stat-icon"><User /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-green">
          <div class="stat-info">
            <div class="stat-value">{{ stats.orderCount || 0 }}</div>
            <div class="stat-label">订单总数</div>
          </div>
          <el-icon class="stat-icon"><Document /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-cyan">
          <div class="stat-info">
            <div class="stat-value">{{ stats.productCount || 0 }}</div>
            <div class="stat-label">产品总数</div>
          </div>
          <el-icon class="stat-icon"><Goods /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-red">
          <div class="stat-info">
            <div class="stat-value">¥{{ formatMoney(stats.totalIncome) }}</div>
            <div class="stat-label">累计收入</div>
          </div>
          <el-icon class="stat-icon"><TrendCharts /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 第1行：订单状态分布 + 近7天订单趋势 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">订单状态分布</div>
          <div ref="orderStatusChart" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="16">
        <div class="chart-card">
          <div class="chart-title">近7天订单趋势</div>
          <div ref="orderTrendChart" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 第2行：月度收入统计 + 产品销量TOP5 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">月度收入统计</div>
          <div ref="monthlyIncomeChart" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">产品销量TOP5</div>
          <div ref="topSalesChart" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 第3行：生产任务状态 + 库存预警 + 用户注册趋势 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">生产任务状态</div>
          <div ref="productionChart" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">库存预警</div>
          <div ref="inventoryChart" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">用户注册趋势</div>
          <div ref="userTrendChart" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboardStats } from '@/api/dashboard'

const stats = ref({})

// 图表DOM引用
const orderStatusChart = ref(null)
const orderTrendChart = ref(null)
const monthlyIncomeChart = ref(null)
const topSalesChart = ref(null)
const productionChart = ref(null)
const inventoryChart = ref(null)
const userTrendChart = ref(null)

// 图表实例
let charts = []

// 格式化金额
const formatMoney = (val) => {
  if (!val) return '0.00'
  return Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 初始化所有图表
const initCharts = (data) => {
  // 清理已有实例
  charts.forEach(c => c && c.dispose())
  charts = []

  // 1. 订单状态饼图
  const c1 = echarts.init(orderStatusChart.value)
  c1.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    color: ['#2d8cf0', '#19be6b', '#2db7f5', '#e74c3c', '#909399'],
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '55%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, fontSize: 12 },
      data: (data.orderStatusList || []).map(item => ({ name: item.name, value: item.value }))
    }]
  })
  charts.push(c1)

  // 2. 近7天订单趋势折线图
  const c2 = echarts.init(orderTrendChart.value)
  const trendData = data.recentOrderList || []
  c2.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: trendData.map(i => i.date), axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'line',
      data: trendData.map(i => i.count),
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { width: 3, color: '#2d8cf0' },
      itemStyle: { color: '#2d8cf0' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(45,140,240,0.3)' },
          { offset: 1, color: 'rgba(45,140,240,0.02)' }
        ])
      }
    }]
  })
  charts.push(c2)

  // 3. 月度收入柱状图
  const c3 = echarts.init(monthlyIncomeChart.value)
  const incomeData = data.monthlyIncomeList || []
  c3.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}<br/>收入: ¥{c}' },
    grid: { left: 60, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: incomeData.map(i => i.month), axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value' },
    series: [{
      type: 'line',
      data: incomeData.map(i => i.income),
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { width: 3, color: '#2d8cf0' },
      itemStyle: { color: '#2d8cf0' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(45,140,240,0.3)' },
          { offset: 1, color: 'rgba(45,140,240,0.02)' }
        ])
      }
    }]
  })
  charts.push(c3)

  // 4. 产品销量TOP5 条形图
  const c4 = echarts.init(topSalesChart.value)
  const salesData = data.topSalesList || []
  c4.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 110, right: 30, top: 10, bottom: 20 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: {
      type: 'category',
      data: salesData.map(i => i.name).reverse(),
      axisLabel: { fontSize: 11, width: 90, overflow: 'truncate' }
    },
    series: [{
      type: 'bar',
      data: salesData.map(i => i.sales).reverse(),
      barWidth: '50%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#19be6b' },
          { offset: 1, color: '#5cdba1' }
        ]),
        borderRadius: [0, 4, 4, 0]
      }
    }]
  })
  charts.push(c4)

  // 5. 生产任务状态饼图
  const c5 = echarts.init(productionChart.value)
  c5.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    color: ['#2d8cf0', '#19be6b', '#faad14', '#909399'],
    series: [{
      type: 'pie',
      radius: '65%',
      center: ['50%', '55%'],
      label: { fontSize: 11 },
      data: (data.productionStatusList || []).map(item => ({ name: item.name, value: item.value }))
    }]
  })
  charts.push(c5)

  // 6. 库存预警条形图
  const c6 = echarts.init(inventoryChart.value)
  const warnData = data.inventoryWarningList || []
  c6.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 90, right: 20, top: 10, bottom: 20 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: {
      type: 'category',
      data: warnData.map(i => i.name).reverse(),
      axisLabel: { fontSize: 11, width: 70, overflow: 'truncate' }
    },
    series: [
      {
        name: '当前库存',
        type: 'bar',
        data: warnData.map(i => i.quantity).reverse(),
        barWidth: '35%',
        itemStyle: { color: '#e74c3c', borderRadius: [0, 3, 3, 0] }
      },
      {
        name: '最低库存',
        type: 'bar',
        data: warnData.map(i => i.minStock).reverse(),
        barWidth: '35%',
        itemStyle: { color: '#ddd', borderRadius: [0, 3, 3, 0] }
      }
    ]
  })
  charts.push(c6)

  // 7. 用户注册趋势
  const c7 = echarts.init(userTrendChart.value)
  const userMonthly = data.userMonthlyList || []
  c7.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 10, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: userMonthly.map(i => i.month), axisLabel: { fontSize: 10 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'line',
      data: userMonthly.map(i => i.count),
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { width: 3, color: '#2db7f5' },
      itemStyle: { color: '#2db7f5' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(45,183,245,0.3)' },
          { offset: 1, color: 'rgba(45,183,245,0.02)' }
        ])
      }
    }]
  })
  charts.push(c7)
}

// 窗口缩放时自适应
const handleResize = () => {
  charts.forEach(c => c && c.resize())
}

onMounted(async () => {
  try {
    const res = await getDashboardStats()
    if (res.data) {
      stats.value = res.data
      await nextTick()
      initCharts(res.data)
    }
  } catch (e) {
    console.error('加载Dashboard数据失败', e)
  }
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c && c.dispose())
})
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

/* 统计卡片 */
.stat-cards {
  margin-bottom: 16px;
}
.stat-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-radius: 8px;
  color: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.card-blue { background: linear-gradient(135deg, #2d8cf0, #5ba7f5); }
.card-green { background: linear-gradient(135deg, #19be6b, #47d68e); }
.card-cyan { background: linear-gradient(135deg, #2db7f5, #6dcdf7); }
.card-red { background: linear-gradient(135deg, #e74c3c, #f08070); }

.stat-info .stat-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}
.stat-info .stat-label {
  font-size: 13px;
  margin-top: 4px;
  opacity: 0.9;
}
.stat-icon {
  font-size: 42px;
  opacity: 0.3;
}

/* 图表卡片 */
.chart-row {
  margin-bottom: 16px;
}
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}
.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #2d8cf0;
}
.chart-box {
  width: 100%;
  height: 240px;
}
</style>
