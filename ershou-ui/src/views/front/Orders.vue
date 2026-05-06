<template>
  <div class="front-page orders-page" v-loading="loading">
    <section class="front-hero">
      <el-button class="ghost-btn" icon="el-icon-arrow-left" @click="$router.push('/front/home')">返回首页</el-button>
      <div class="hero-badge">我的订单</div>
      <h1>查看买到与卖出的每一笔交易</h1>
      <p>订单状态、支付状态和操作入口集中管理，交易进度更清晰。</p>
    </section>

    <section class="front-card orders-card">
      <el-tabs v-model="tab" @tab-click="onTab" class="order-tabs">
        <el-tab-pane label="我买到的" name="buy" />
        <el-tab-pane label="我卖出的" name="sell" />
      </el-tabs>
      <el-table :data="rows" empty-text="暂无订单">
        <el-table-column label="订单号" prop="orderNo" min-width="190" show-overflow-tooltip />
        <el-table-column label="商品" prop="goods.title" min-width="180" show-overflow-tooltip />
        <el-table-column label="金额" width="110">
          <template slot-scope="s"><span class="price">￥{{ s.row.totalAmount }}</span></template>
        </el-table-column>
        <el-table-column label="订单状态" width="120">
          <template slot-scope="s"><el-tag size="mini" :type="orderTagType(s.row.orderStatus)">{{ orderStatus(s.row.orderStatus) }}</el-tag></template>
        </el-table-column>
        <el-table-column label="支付" width="100">
          <template slot-scope="s"><el-tag size="mini" :type="s.row.payStatus === '1' ? 'success' : 'info'">{{ s.row.payStatus === '1' ? '已支付' : '未支付' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="270">
          <template slot-scope="s">
            <el-button
              v-if="tab === 'buy' && s.row.orderStatus === '0'"
              type="text"
              :loading="payId === s.row.orderId"
              :disabled="payId !== null && payId !== s.row.orderId"
              @click="pay(s.row)"
            >支付宝支付</el-button>
            <el-button v-if="tab === 'buy' && s.row.orderStatus === '0'" type="text" :disabled="payId !== null" @click="cancel(s.row)">取消订单</el-button>
            <el-button v-if="tab === 'buy' && s.row.orderStatus === '1'" type="text" @click="complete(s.row)">确认收货</el-button>
          </template>
        </el-table-column>
      </el-table>
      <pagination v-show="total > 0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="load" />
    </section>
  </div>
</template>

<script>
import { listMyBuy, listMySell, cancelOrder, completeOrder } from '@/api/ershou/order'
import { getAlipayPage } from '@/api/ershou/pay'
import Pagination from '@/components/Pagination'

export default {
  name: 'FrontOrders',
  components: { Pagination },
  data() {
    return {
      tab: 'buy',
      loading: false,
      rows: [],
      total: 0,
      query: { pageNum: 1, pageSize: 10 },
      payId: null
    }
  },
  created() {
    this.load()
  },
  methods: {
    onTab(tab) {
      this.tab = tab.name
      this.query.pageNum = 1
      this.load()
    },
    orderStatus(s) {
      const m = { '0': '待支付', '1': '交易中', '2': '已完成', '3': '已取消', '4': '已关闭' }
      return m[s] || s
    },
    orderTagType(s) {
      const m = { '0': 'warning', '1': 'primary', '2': 'success', '3': 'info', '4': 'info' }
      return m[s] || 'info'
    },
    load() {
      this.loading = true
      const api = this.tab === 'buy' ? listMyBuy : listMySell
      api(this.query).then(res => {
        this.rows = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
    },
    async pay(row) {
      if (this.payId !== null) {
        this.$message.warning('正在跳转支付宝支付，请勿重复点击')
        return
      }
      this.payId = row.orderId
      const returnUrl = `${window.location.origin}/front/pay/return`
      try {
        const res = await getAlipayPage(row.orderId, returnUrl)
        const html = res.payForm
        if (!html) {
          this.$message.error('未获取到支付表单')
          this.payId = null
          return
        }
        const div = document.createElement('div')
        div.innerHTML = html
        document.body.appendChild(div)
        const form = div.querySelector('form')
        if (form) {
          form.submit()
          return
        } else {
          this.$message.error('支付表单无效')
          this.payId = null
        }
      } catch (e) {
        this.payId = null
      }
    },
    cancel(row) {
      this.$confirm('确定取消该订单？', '提示', { type: 'warning' }).then(() => {
        cancelOrder(row.orderId).then(() => {
          this.$message.success('已取消')
          this.load()
        })
      }).catch(() => {})
    },
    complete(row) {
      this.$confirm('确认线下交货已完成？', '提示', { type: 'warning' }).then(() => {
        completeOrder(row.orderId).then(() => {
          this.$message.success('订单已完成')
          this.load()
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.front-page {
  color: #172b4d;
}

.front-hero {
  margin-bottom: 22px;
  padding: 34px;
  border-radius: 28px;
  border: 1px solid rgba(255, 255, 255, 0.78);
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.92), rgba(238, 255, 248, 0.76)),
    url("../../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
  box-shadow: 0 24px 70px rgba(43, 84, 121, 0.14);
}

.front-hero h1 {
  margin: 16px 0 10px;
  font-size: 32px;
}

.front-hero p {
  margin: 0;
  color: #557077;
}

.front-card {
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 16px 38px rgba(43, 84, 121, 0.1);
}

.orders-card {
  padding: 22px;
}

.hero-badge {
  display: inline-flex;
  margin-top: 18px;
  padding: 8px 14px;
  border-radius: 999px;
  color: #119f73;
  font-size: 13px;
  font-weight: 800;
  background: rgba(24, 184, 133, 0.1);
}

.order-tabs {
  margin-bottom: 8px;
}

.price {
  color: #ff6b3d;
  font-weight: 800;
}

.ghost-btn {
  border-radius: 12px;
  color: #2f78ff;
  border-color: rgba(47, 120, 255, 0.22);
  background: rgba(255, 255, 255, 0.72);
}
</style>
