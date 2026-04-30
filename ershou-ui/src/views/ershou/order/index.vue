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
      <el-table-column label="订单状态" prop="orderStatus" width="90" />
      <el-table-column label="支付状态" prop="payStatus" width="80" />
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
      ]
    }
  },
  created() { this.getList() },
  methods: {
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