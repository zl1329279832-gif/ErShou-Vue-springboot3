<template>
  <div class="dashboard-page" v-loading="loading">
    <section class="hero-card">
      <div>
        <div class="eyebrow">Campus Market Console</div>
        <h1>校园二手交易运营中心</h1>
        <p>聚合商品审核、交易订单、支付转化和分类供给数据，帮助运营人员快速判断平台状态。</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" icon="el-icon-view" @click="$router.push('/ershou/audit')">处理审核</el-button>
        <el-button icon="el-icon-data-analysis" @click="$router.push('/ershou/stats')">查看统计</el-button>
      </div>
    </section>

    <el-row :gutter="18" class="metric-row">
      <el-col v-for="card in metricCards" :key="card.key" :xs="24" :sm="12" :lg="6">
        <section class="metric-card" :class="card.theme">
          <div class="metric-icon"><i :class="card.icon"></i></div>
          <div>
            <div class="metric-label">{{ card.label }}</div>
            <div class="metric-value">{{ valueOf(card.key) }}</div>
            <div class="metric-desc">{{ card.desc }}</div>
          </div>
        </section>
      </el-col>
    </el-row>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="15">
        <section class="panel">
          <div class="panel-head">
            <div>
              <h2>近 7 日运营趋势</h2>
              <p>按真实商品上新和订单创建数据汇总</p>
            </div>
          </div>
          <div class="trend-list">
            <div v-for="item in trendRows" :key="item.name" class="trend-item">
              <span>{{ item.name }}</span>
              <div class="trend-bar">
                <i :style="{ width: trendWidth(item.value) }"></i>
              </div>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </section>
      </el-col>
      <el-col :xs="24" :lg="9">
        <section class="panel">
          <div class="panel-head">
            <div>
              <h2>运营待办</h2>
              <p>需要优先关注的业务事项</p>
            </div>
          </div>
          <div class="todo-list">
            <div v-for="todo in todoList" :key="todo.name" class="todo-item" @click="goTodo(todo)">
              <div>
                <span>{{ todo.name }}</span>
                <small>{{ todo.hint }}</small>
              </div>
              <strong>{{ todo.value }}</strong>
            </div>
          </div>
        </section>
      </el-col>
    </el-row>

    <el-row :gutter="18">
      <el-col v-for="entry in quickEntries" :key="entry.path" :xs="24" :sm="12" :lg="4">
        <section class="quick-card" @click="go(entry.path)">
          <i :class="entry.icon"></i>
          <span>{{ entry.title }}</span>
          <small>{{ entry.desc }}</small>
        </section>
      </el-col>
    </el-row>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="12">
        <section class="panel">
          <div class="panel-head">
            <div>
              <h2>商品状态</h2>
              <p>审核、在售、下架和售出概况</p>
            </div>
          </div>
          <div class="status-grid">
            <div v-for="item in stats.goodsStatus || []" :key="item.name">
              <span>{{ item.name }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </section>
      </el-col>
      <el-col :xs="24" :lg="12">
        <section class="panel">
          <div class="panel-head">
            <div>
              <h2>订单概览</h2>
              <p>订单总量、支付和完成情况</p>
            </div>
          </div>
          <div class="ratio-box">
            <div>
              <span>支付转化率</span>
              <strong>{{ payRate }}%</strong>
            </div>
            <div>
              <span>订单完成率</span>
              <strong>{{ completeRate }}%</strong>
            </div>
          </div>
        </section>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getDashboard } from '@/api/ershou/stats'

export default {
  name: 'Index',
  data() {
    return {
      loading: false,
      stats: {},
      metricCards: [
        { key: 'userTotal', label: '平台用户', desc: '已注册账号', icon: 'el-icon-user-solid', theme: 'green' },
        { key: 'goodsTotal', label: '商品总数', desc: '累计发布商品', icon: 'el-icon-goods', theme: 'blue' },
        { key: 'orderTotal', label: '订单总数', desc: '累计交易订单', icon: 'el-icon-s-order', theme: 'orange' },
        { key: 'orderPaySuccess', label: '已支付订单', desc: '完成支付链路', icon: 'el-icon-bank-card', theme: 'purple' }
      ],
      quickEntries: [
        { title: '商品审核', desc: '处理待审核商品', path: '/ershou/audit', icon: 'el-icon-view' },
        { title: '商品管理', desc: '维护商品上下架', path: '/ershou/goods', icon: 'el-icon-goods' },
        { title: '订单管理', desc: '查看交易订单', path: '/ershou/order', icon: 'el-icon-s-order' },
        { title: '支付流水', desc: '核对支付记录', path: '/ershou/payRecord', icon: 'el-icon-money' },
        { title: '数据统计', desc: '进入分析看板', path: '/ershou/stats', icon: 'el-icon-data-analysis' },
        { title: '前台首页', desc: '查看交易门户', path: '/front/home', icon: 'el-icon-monitor' }
      ]
    }
  },
  computed: {
    todoList() {
      return (this.stats.todoList || []).map(item => ({
        ...item,
        path: item.extra,
        hint: item.value > 0 ? '建议立即处理' : '暂无积压'
      }))
    },
    trendRows() {
      const goods = this.stats.recentGoodsTrend || []
      const orders = this.stats.recentOrderTrend || []
      const days = Array.from(new Set(goods.concat(orders).map(item => item.name)))
      return days.map(day => {
        const goodsItem = goods.find(item => item.name === day)
        const orderItem = orders.find(item => item.name === day)
        return { name: day, value: (goodsItem ? goodsItem.value : 0) + (orderItem ? orderItem.value : 0) }
      })
    },
    maxTrend() {
      return Math.max(...this.trendRows.map(item => item.value), 1)
    },
    payRate() {
      return this.percent(this.stats.orderPaySuccess, this.stats.orderTotal)
    },
    completeRate() {
      return this.percent(this.stats.orderCompleted, this.stats.orderTotal)
    }
  },
  created() {
    this.fetchStats()
  },
  methods: {
    fetchStats() {
      this.loading = true
      getDashboard(7).then(res => {
        this.stats = res.data || {}
      }).finally(() => { this.loading = false })
    },
    valueOf(key) {
      return this.stats[key] || 0
    },
    trendWidth(value) {
      return `${Math.max((value / this.maxTrend) * 100, value > 0 ? 8 : 0)}%`
    },
    percent(value, total) {
      if (!total) return 0
      return Math.round((Number(value || 0) / Number(total)) * 100)
    },
    go(path) {
      this.$router.push(path)
    },
    goTodo(todo) {
      if (todo.path) this.$router.push(todo.path)
    }
  }
}
</script>

<style scoped>
.dashboard-page {
  min-height: calc(100vh - 84px);
  padding: 20px;
  background: #f5f8fb;
}

.hero-card,
.metric-card,
.panel,
.quick-card {
  border: 1px solid rgba(225, 235, 245, 0.9);
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 14px 34px rgba(31, 45, 61, 0.06);
}

.hero-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
  padding: 28px;
  color: #fff;
  background: linear-gradient(135deg, #1f8efa, #18b885);
}

.hero-card h1 {
  margin: 8px 0 10px;
  font-size: 30px;
}

.hero-card p {
  margin: 0;
  opacity: 0.9;
}

.eyebrow {
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  opacity: 0.78;
}

.hero-actions {
  display: flex;
  gap: 10px;
}

.metric-row {
  margin-bottom: 2px;
}

.metric-card {
  display: flex;
  gap: 14px;
  min-height: 132px;
  margin-bottom: 18px;
  padding: 22px;
}

.metric-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  color: #fff;
  font-size: 24px;
}

.metric-card.green .metric-icon { background: linear-gradient(135deg, #18b885, #65d7a4); }
.metric-card.blue .metric-icon { background: linear-gradient(135deg, #2f78ff, #63b3ff); }
.metric-card.orange .metric-icon { background: linear-gradient(135deg, #ff8a3d, #ffc36b); }
.metric-card.purple .metric-icon { background: linear-gradient(135deg, #8b5cf6, #c084fc); }

.metric-label,
.panel-head h2 {
  color: #172b4d;
  font-weight: 800;
}

.metric-value {
  margin: 8px 0 4px;
  color: #172b4d;
  font-size: 28px;
  font-weight: 800;
}

.metric-desc,
.panel-head p,
.quick-card small,
.todo-item small,
.ratio-box span,
.status-grid span {
  color: #8a98a8;
}

.panel {
  margin-bottom: 18px;
  padding: 22px;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.panel-head h2 {
  margin: 0 0 6px;
  font-size: 18px;
}

.panel-head p {
  margin: 0;
}

.trend-item {
  display: grid;
  grid-template-columns: 56px 1fr 48px;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.trend-bar {
  height: 10px;
  overflow: hidden;
  border-radius: 999px;
  background: #edf3f7;
}

.trend-bar i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #18b885, #2f78ff);
}

.todo-item,
.quick-card,
.status-grid div,
.ratio-box div {
  transition: all 0.2s ease;
}

.todo-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 0;
  border-bottom: 1px solid #edf2f6;
  cursor: pointer;
}

.todo-item:hover,
.quick-card:hover {
  transform: translateY(-2px);
}

.todo-item span,
.todo-item strong {
  display: block;
  color: #172b4d;
  font-weight: 800;
}

.quick-card {
  min-height: 128px;
  margin-bottom: 18px;
  padding: 20px;
  cursor: pointer;
}

.quick-card i {
  color: #18a779;
  font-size: 28px;
}

.quick-card span {
  display: block;
  margin: 14px 0 6px;
  color: #172b4d;
  font-weight: 800;
}

.status-grid,
.ratio-box {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.status-grid div,
.ratio-box div {
  padding: 16px;
  border-radius: 16px;
  background: #f7fbfa;
}

.status-grid strong,
.ratio-box strong {
  display: block;
  margin-top: 8px;
  color: #172b4d;
  font-size: 24px;
}

.ratio-box {
  grid-template-columns: repeat(2, 1fr);
}

@media (max-width: 768px) {
  .hero-card {
    align-items: flex-start;
    flex-direction: column;
    gap: 16px;
  }

  .hero-actions,
  .status-grid,
  .ratio-box {
    grid-template-columns: 1fr;
    width: 100%;
  }

  .hero-actions {
    display: grid;
  }
}
</style>
