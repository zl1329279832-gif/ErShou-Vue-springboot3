<template>
  <div class="app-container">
    <el-alert type="info" show-icon :closable="false" class="mb12" :title="t.alertTitle" :description="t.alertDesc" />
    <div class="toolbar">
      <el-button type="default" icon="el-icon-s-goods" @click="goGoodsAdmin">{{ t.goGoods }}</el-button>
    </div>
    <el-table v-loading="loading" :data="rows" stripe border>
      <el-table-column label="ID" prop="goodsId" width="72" align="center" />
      <el-table-column :label="t.colTitle" prop="title" min-width="140" show-overflow-tooltip />
      <el-table-column :label="t.colSeller" prop="sellerNickName" width="120" show-overflow-tooltip />
      <el-table-column :label="t.colPrice" width="96" align="right">
        <template slot-scope="s">{{ pricePrefix + s.row.price }}</template>
      </el-table-column>
      <el-table-column :label="t.colActions" width="280" fixed="right" align="center">
        <template slot-scope="s">
          <el-button-group>
            <el-button size="mini" type="primary" plain @click="goEdit(s.row)" v-hasPermi="['ershou:goods:edit']">{{ t.edit }}</el-button>
            <el-button size="mini" type="success" @click="pass(s.row)" v-hasPermi="['ershou:goods:audit']">{{ t.pass }}</el-button>
            <el-button size="mini" type="danger" @click="reject(s.row)" v-hasPermi="['ershou:goods:audit']">{{ t.reject }}</el-button>
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />
  </div>
</template>

<script>
import { listAdminGoods, auditPass, auditReject } from '@/api/ershou/goods'
import Pagination from '@/components/Pagination'

export default {
  name: 'ErshouGoodsAudit',
  components: { Pagination },
  data() {
    return {
      t: {
        alertTitle: '商品审核',
        alertDesc: '本页处理待审列表：通过或驳回后商品进入对应售卖状态。若需代发、改价或修改描述，请点击「编辑」跳转商品管理并打开编辑弹窗。',
        goGoods: '去商品管理',
        colTitle: '标题',
        colSeller: '卖家',
        colPrice: '价格',
        colActions: '操作',
        edit: '编辑',
        pass: '通过',
        reject: '驳回'
      },
      loading: false,
      rows: [],
      total: 0,
      query: { pageNum: 1, pageSize: 10, auditStatus: '0' }
    }
  },
  computed: {
    pricePrefix() {
      return '¥'
    }
  },
  created() {
    this.getList()
  },
  methods: {
    goGoodsAdmin() {
      this.$router.push({ path: '/ershou/goods' })
    },
    goEdit(row) {
      this.$router.push({ path: '/ershou/goods', query: { openEdit: String(row.goodsId) } })
    },
    getList() {
      this.loading = true
      listAdminGoods(this.query)
        .then(res => {
          this.rows = res.rows || []
          this.total = res.total || 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    pass(row) {
      this.$prompt('审核备注（可选）', '审核通过', { confirmButtonText: '确定', cancelButtonText: '取消' })
        .then(({ value }) => {
          return auditPass(row.goodsId, value)
        })
        .then(() => {
          this.$modal.msgSuccess('已通过')
          this.getList()
        })
        .catch(() => {})
    },
    reject(row) {
      this.$prompt('驳回原因', '驳回', { confirmButtonText: '确定', cancelButtonText: '取消', inputPattern: /.+/ })
        .then(({ value }) => {
          return auditReject(row.goodsId, value)
        })
        .then(() => {
          this.$modal.msgSuccess('已驳回')
          this.getList()
        })
        .catch(() => {})
    }
  }
}
</script>

<style scoped>
.mb12 {
  margin-bottom: 12px;
}
.toolbar {
  margin-bottom: 12px;
}
</style>
