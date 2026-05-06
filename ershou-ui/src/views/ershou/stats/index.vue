<template>
  <div class="stats-page" v-loading="loading">
    <section class="stats-hero">
      <div>
        <div class="eyebrow">Analytics</div>
        <h1>校园二手数据统计</h1>
        <p>从商品供给、订单履约、支付转化和分类结构观察平台运营质量。</p>
      </div>
      <el-radio-group v-model="recentDays" size="small" @change="fetchStats">
        <el-radio-button :label="7">近 7 天</el-radio-button>
        <el-radio-button :label="14">近 14 天</el-radio-button>
        <el-radio-button :label="30">近 30 天</el-radio-button>
      </el-radio-group>
    </section>

    <el-row :gutter="16">
      <el-col v-for="card in cards" :key="card.key" :xs="24" :sm="12" :lg="6">
        <section class="kpi-card">
          <div>
            <span>{{ card.title }}</span>
            <strong>{{ number(stats[card.key]) }}</strong>
          </div>
          <i :class="card.icon"></i>
        </section>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="14">
        <section class="chart-card">
          <div class="card-head">
            <h2>商品 / 订单趋势</h2>
            <p>统计周期内每日新增商品与订单数量</p>
          </div>
          <div ref="trendChart" class="chart"></div>
        </section>
      </el-col>
      <el-col :xs="24" :lg="10">
        <section class="chart-card">
          <div class="card-head">
            <h2>支付转化</h2>
            <p>已支付订单占总订单比例</p>
          </div>
          <div ref="payChart" class="chart"></div>
        </section>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="12">
        <section class="chart-card">
          <div class="card-head">
            <h2>订单状态分布</h2>
            <p>待支付、交易中、已完成等订单数量</p>
          </div>
          <div ref="orderChart" class="chart"></div>
        </section>
      </el-col>
      <el-col :xs="24" :lg="12">
        <section class="chart-card">
          <div class="card-head">
            <h2>分类商品分布</h2>
            <p>按一级分类统计商品供给结构</p>
          </div>
          <div ref="categoryChart" class="chart"></div>
        </section>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="10">
        <section class="chart-card compact">
          <div class="card-head">
            <h2>商品状态</h2>
            <p>审核与交易状态概览</p>
          </div>
          <div class="status-list">
            <div v-for="item in stats.goodsStatus || []" :key="item.name">
              <span>{{ item.name }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </section>
      </el-col>
      <el-col :xs="24" :lg="14">
        <section class="chart-card compact">
          <div class="card-head">
            <h2>运营建议</h2>
            <p>基于当前真实数据生成的运营关注点</p>
          </div>
          <div class="insight-list">
            <div v-for="item in insights" :key="item.title">
              <i :class="item.icon"></i>
              <div>
                <strong>{{ item.title }}</strong>
                <p>{{ item.desc }}</p>
              </div>
            </div>
          </div>
        </section>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
require('echarts/theme/macarons')
import { getDashboard } from '@/api/ershou/stats'

export default {
  name: 'ErshouStats',
  data() {
    return {
      loading: false,
      recentDays: 14,
      stats: {},
      charts: {},
      resizeHandler: null,
      cards: [
        { key: 'userTotal', title: '用户总数', icon: 'el-icon-user-solid' },
        { key: 'goodsTotal', title: '商品总数', icon: 'el-icon-goods' },
        { key: 'goodsPendingAudit', title: '待审核商品', icon: 'el-icon-view' },
        { key: 'orderTotal', title: '订单总数', icon: 'el-icon-s-order' },
        { key: 'orderPendingPay', title: '待支付订单', icon: 'el-icon-time' },
        { key: 'orderCompleted', title: '已完成订单', icon: 'el-icon-circle-check' },
        { key: 'orderPaySuccess', title: '已支付订单', icon: 'el-icon-bank-card' },
        { key: 'goodsRecentCount', title: '周期内上新', icon: 'el-icon-plus' }
      ]
    }
  },
  computed: {
    payRate() {
      return this.percent(this.stats.orderPaySuccess, this.stats.orderTotal)
    },
    completeRate() {
      return this.percent(this.stats.orderCompleted, this.stats.orderTotal)
    },
    insights() {
      return [
        {
          icon: 'el-icon-warning-outline',
          title: '审核效率',
          desc: this.stats.goodsPendingAudit > 0 ? `当前有 ${this.stats.goodsPendingAudit} 件商品待审核，建议优先处理。` : '暂无待审核商品，供给审核链路健康。'
        },
        {
          icon: 'el-icon-bank-card',
          title: '支付转化',
          desc: `当前支付转化率约 ${this.payRate}%，可结合待支付订单做提醒运营。`
        },
        {
          icon: 'el-icon-finished',
          title: '履约完成',
          desc: `订单完成率约 ${this.completeRate}%，交易中订单可持续跟踪履约体验。`
        }
      ]
    }
  },
  created() {
    this.fetchStats()
  },
  mounted() {
    this.resizeHandler = () => Object.values(this.charts).forEach(chart => chart && chart.resize())
    window.addEventListener('resize', this.resizeHandler)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeHandler)
    Object.values(this.charts).forEach(chart => chart && chart.dispose())
  },
  methods: {
    fetchStats() {
      this.loading = true
      getDashboard(this.recentDays).then(res => {
        this.stats = res.data || {}
        this.$nextTick(this.renderCharts)
      }).finally(() => { this.loading = false })
    },
    number(value) {
      return value || 0
    },
    percent(value, total) {
      if (!total) return 0
      return Math.round((Number(value || 0) / Number(total)) * 100)
    },
    chart(refName) {
      if (!this.charts[refName]) {
        this.charts[refName] = echarts.init(this.$refs[refName], 'macarons')
      }
      return this.charts[refName]
    },
    renderCharts() {
      this.renderTrendChart()
      this.renderPayChart()
      this.renderOrderChart()
      this.renderCategoryChart()
    },
    renderTrendChart() {
      const goods = this.stats.recentGoodsTrend || []
      const orders = this.stats.recentOrderTrend || []
      const days = Array.from(new Set(goods.concat(orders).map(item => item.name)))
      this.chart('trendChart').setOption({
        tooltip: { trigger: 'axis' },
        legend: { top: 0, data: ['商品上新', '订单新增'] },
        grid: { left: 36, right: 24, top: 48, bottom: 30 },
        xAxis: { type: 'category', data: days },
        yAxis: { type: 'value', minInterval: 1 },
        series: [
          { name: '商品上新', type: 'line', smooth: true, areaStyle: {}, data: days.map(day => this.findValue(goods, day)) },
          { name: '订单新增', type: 'line', smooth: true, areaStyle: {}, data: days.map(day => this.findValue(orders, day)) }
        ]
      })
    },
    renderPayChart() {
      const paid = Number(this.stats.orderPaySuccess || 0)
      const unpaid = Math.max(Number(this.stats.orderTotal || 0) - paid, 0)
      this.chart('payChart').setOption({
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie',
          radius: ['52%', '72%'],
          center: ['50%', '54%'],
          label: { formatter: '{b}: {d}%' },
          data: [
            { name: '已支付', value: paid },
            { name: '未支付', value: unpaid }
          ]
        }]
      })
    },
    renderOrderChart() {
      const data = this.stats.orderStatus || []
      this.chart('orderChart').setOption({
        tooltip: { trigger: 'axis' },
        grid: { left: 36, right: 20, top: 24, bottom: 30 },
        xAxis: { type: 'category', data: data.map(item => item.name) },
        yAxis: { type: 'value', minInterval: 1 },
        series: [{ type: 'bar', barWidth: 28, data: data.map(item => item.value) }]
      })
    },
    renderCategoryChart() {
      const data = this.stats.categoryGoods || []
      this.chart('categoryChart').setOption({
        tooltip: { trigger: 'item' },
        legend: { type: 'scroll', bottom: 0 },
        series: [{
          type: 'pie',
          radius: '64%',
          center: ['50%', '46%'],
          data: data.map(item => ({ name: item.name, value: item.value }))
        }]
      })
    },
    findValue(list, name) {
      const target = list.find(item => item.name === name)
      return target ? target.value : 0
    }
  }
}
</script>

<style scoped>
.stats-page {
  min-height: calc(100vh - 84px);
  padding: 20px;
  background: #f5f8fb;
}

.stats-hero,
.kpi-card,
.chart-card {
  border: 1px solid rgba(225, 235, 245, 0.9);
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 14px 34px rgba(31, 45, 61, 0.06);
}

.stats-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 26px;
  color: #fff;
  background: linear-gradient(135deg, #172b4d, #2f78ff);
}

.stats-hero h1 {
  margin: 8px 0;
  font-size: 28px;
}

.stats-hero p {
  margin: 0;
  opacity: 0.86;
}

.eyebrow {
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  opacity: 0.78;
}

.kpi-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 112px;
  margin-bottom: 16px;
  padding: 20px;
}

.kpi-card span,
.card-head p,
.status-list span,
.insight-list p {
  color: #8a98a8;
}

.kpi-card strong {
  display: block;
  margin-top: 8px;
  color: #172b4d;
  font-size: 26px;
}

.kpi-card i {
  color: #18a779;
  font-size: 30px;
}

.chart-card {
  margin-bottom: 16px;
  padding: 20px;
}

.chart-card.compact {
  min-height: 278px;
}

.card-head {
  margin-bottom: 14px;
}

.card-head h2 {
  margin: 0 0 6px;
  color: #172b4d;
  font-size: 18px;
}

.card-head p {
  margin: 0;
}

.chart {
  height: 320px;
}

.status-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.status-list div {
  padding: 16px;
  border-radius: 16px;
  background: #f7fbfa;
}

.status-list strong {
  display: block;
  margin-top: 8px;
  color: #172b4d;
  font-size: 24px;
}

.insight-list {
  display: grid;
  gap: 12px;
}

.insight-list div {
  display: flex;
  gap: 12px;
  padding: 14px;
  border-radius: 16px;
  background: #f7fbfa;
}

.insight-list i {
  color: #2f78ff;
  font-size: 22px;
}

.insight-list strong {
  color: #172b4d;
}

.insight-list p {
  margin: 6px 0 0;
  line-height: 1.7;
}

@media (max-width: 768px) {
  .stats-hero {
    align-items: flex-start;
    flex-direction: column;
    gap: 16px;
  }

  .status-list {
    grid-template-columns: 1fr;
  }
}
</style>
