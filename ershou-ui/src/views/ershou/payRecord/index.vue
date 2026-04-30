<template>
  <div class="app-container">
    <el-form :inline="true" size="small">
      <el-form-item label="订单号"><el-input v-model="query.orderNo" clearable @keyup.enter.native="getList" /></el-form-item>
      <el-form-item><el-button type="primary" icon="el-icon-search" @click="getList">搜索</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="rows">
      <el-table-column label="流水ID" prop="recordId" width="80" />
      <el-table-column label="订单号" prop="orderNo" width="200" />
      <el-table-column label="金额" width="100"><template slot-scope="s">￥{{ s.row.amount }}</template></el-table-column>
      <el-table-column label="渠道" prop="payChannel" width="100" />
      <el-table-column label="状态" prop="payStatus" width="80" />
      <el-table-column label="交易号" prop="tradeNo" />
      <el-table-column label="时间" prop="createTime" width="170" />
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />
  </div>
</template>

<script>
import { listAdminPayRecord } from '@/api/ershou/payRecord'
import Pagination from '@/components/Pagination'

export default {
  name: 'ErshouPayRecord',
  components: { Pagination },
  data() {
    return { loading: false, rows: [], total: 0, query: { pageNum: 1, pageSize: 10 } }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listAdminPayRecord(this.query).then(res => {
        this.rows = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
    }
  }
}
</script>