<template>
  <div v-loading="loading">
    <el-page-header @back="$router.push('/front/home')" content="我的订单" />
    <el-tabs v-model="tab" @tab-click="onTab" class="mt16">
      <el-tab-pane label="我买到的" name="buy" />
      <el-tab-pane label="我卖出的" name="sell" />
    </el-tabs>
    <el-table :data="rows" empty-text="暂无订单">
      <el-table-column label="订单号" prop="orderNo" width="200" />
      <el-table-column label="商品" prop="goods.title" />
      <el-table-column label="金额" width="100">
        <template slot-scope="s">￥{{ s.row.totalAmount }}</template>
      </el-table-column>
      <el-table-column label="订单状态" width="120">
        <template slot-scope="s">{{ orderStatus(s.row.orderStatus) }}</template>
      </el-table-column>
      <el-table-column label="支付" width="100">
        <template slot-scope="s">{{ s.row.payStatus === '1' ? '已支付' : '未支付' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template slot-scope="s">
          <el-button v-if="tab === 'buy' && s.row.orderStatus === '0'" type="text" :loading="payId === s.row.orderId" @click="pay(s.row)">支付宝支付</el-button>
          <el-button v-if="tab === 'buy' && s.row.orderStatus === '0'" type="text" @click="cancel(s.row)">取消订单</el-button>
          <el-button v-if="tab === 'buy' && s.row.orderStatus === '1'" type="text" @click="complete(s.row)">确认收货</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="load" />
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
    load() {
      this.loading = true
      const api = this.tab === 'buy' ? listMyBuy : listMySell
      api(this.query).then(res => {
        this.rows = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
    },
    pay(row) {
      this.payId = row.orderId
      getAlipayPage(row.orderId).then(res => {
        const html = res.payForm
        if (!html) {
          this.$message.error('未获取到支付表单')
          return
        }
        const div = document.createElement('div')
        div.innerHTML = html
        document.body.appendChild(div)
        const form = div.querySelector('form')
        if (form) {
          form.submit()
        } else {
          this.$message.error('支付表单无效')
        }
      }).finally(() => { this.payId = null })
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
.mt16 { margin-top: 16px; }
</style>