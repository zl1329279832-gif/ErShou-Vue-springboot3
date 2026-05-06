<template>
  <div class="app-container">
    <el-form :inline="true" size="small">
      <el-form-item label="订单号"><el-input v-model="query.orderNo" clearable @keyup.enter.native="getList" /></el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="query.orderStatus" clearable placeholder="全部">
          <el-option v-for="o in statusOpts" :key="o.v" :label="o.l" :value="o.v" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" icon="el-icon-search" @click="getList">搜索</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="rows">
      <el-table-column label="订单号" prop="orderNo" width="200" />
      <el-table-column label="商品" prop="goods.title" />
      <el-table-column label="买家" prop="buyerNickName" width="100" />
      <el-table-column label="卖家" prop="sellerNickName" width="100" />
      <el-table-column label="金额" width="90"><template slot-scope="s">￥{{ s.row.totalAmount }}</template></el-table-column>
      <el-table-column label="订单状态" width="100">
        <template slot-scope="s">
          <el-tag size="mini" :type="orderTagType(s.row.orderStatus)">{{ orderStatusLabel(s.row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="支付状态" width="90">
        <template slot-scope="s">
          <el-tag size="mini" :type="payTagType(s.row.payStatus)">{{ payStatusLabel(s.row.payStatus) }}</el-tag>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />
  </div>
</template>

<script>
import { listAdminOrders } from '@/api/ershou/order'
import Pagination from '@/components/Pagination'

export default {
  name: 'ErshouOrderAdmin',
  components: { Pagination },
  data() {
    return {
      loading: false,
      rows: [],
      total: 0,
      query: { pageNum: 1, pageSize: 10 },
      statusOpts: [
        { v: '0', l: '待支付' }, { v: '1', l: '交易中' }, { v: '2', l: '已完成' }, { v: '3', l: '已取消' }, { v: '4', l: '已关闭' }
      ],
      payStatusOpts: [
        { v: '0', l: '未支付' }, { v: '1', l: '已支付' }
      ]
    }
  },
  created() { this.getList() },
  methods: {
    orderStatusLabel(status) {
      const target = this.statusOpts.find(item => item.v === String(status))
      return target ? target.l : status
    },
    orderTagType(status) {
      const types = { '0': 'warning', '1': 'primary', '2': 'success', '3': 'info', '4': 'info' }
      return types[String(status)] || 'info'
    },
    payStatusLabel(status) {
      const target = this.payStatusOpts.find(item => item.v === String(status))
      return target ? target.l : status
    },
    payTagType(status) {
      return String(status) === '1' ? 'success' : 'info'
    },
    getList() {
      this.loading = true
      listAdminOrders(this.query).then(res => {
        this.rows = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
    }
  }
}
</script>