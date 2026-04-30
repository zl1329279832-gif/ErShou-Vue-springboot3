<template>
  <div class="app-container">
    <el-alert type="info" show-icon :closable="false" class="mb12" :title="t.alertTitle" :description="t.alertDesc" />
    <div class="toolbar">
      <el-button type="default" icon="el-icon-s-goods" @click="goGoodsAdmin">{{ t.goGoods }}</el-button>
    </div>
    <el-table v-loading="loading" :data="rows">
      <el-table-column label="ID" prop="goodsId" width="70" />
      <el-table-column :label="t.colTitle" prop="title" />
      <el-table-column :label="t.colSeller" prop="sellerNickName" width="120" />
      <el-table-column :label="t.colPrice" width="90">
        <template slot-scope="s">{{ pricePrefix + s.row.price }}</template>
      </el-table-column>
      <el-table-column :label="t.colActions" width="300">
        <template slot-scope="s">
          <el-button size="mini" type="primary" plain @click="goEdit(s.row)" v-hasPermi="['ershou:goods:edit']">{{ t.edit }}</el-button>
          <el-button size="mini" type="success" @click="pass(s.row)" v-hasPermi="['ershou:goods:audit']">{{ t.pass }}</el-button>
          <el-button size="mini" type="danger" @click="reject(s.row)" v-hasPermi="['ershou:goods:audit']">{{ t.reject }}</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />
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
        alertTitle: "\u5546\u54c1\u5ba1\u6838\u4e0e\u5546\u54c1\u7ba1\u7406",
        alertDesc: "\u672c\u9875\u5904\u7406\u5f85\u5ba1\u5217\u8868\uff1a\u901a\u8fc7\u002f\u9a73\u56de\u540e\u5546\u54c1\u8fdb\u5165\u5bf9\u5e94\u552e\u5356\u72b6\u6001\u3002\u82e5\u9700\u4ee3\u53d1\u3001\u6539\u4ef7\u6216\u6539\u63cf\u8ff0\uff0c\u70b9\u300c\u7f16\u8f91\u300d\u8df3\u8f6c\u5546\u54c1\u7ba1\u7406\u5e76\u6253\u5f00\u7f16\u8f91\u5f39\u7a97\uff1b\u4e5f\u53ef\u4ece\u5546\u54c1\u7ba1\u7406\u300c\u53bb\u5546\u54c1\u5ba1\u6838\u300d\u56de\u5230\u6b64\u5904\u3002",
        goGoods: "\u53bb\u5546\u54c1\u7ba1\u7406",
        colTitle: "\u6807\u9898",
        colSeller: "\u5356\u5bb6",
        colPrice: "\u4ef7\u683c",
        colActions: "\u64cd\u4f5c",
        edit: "\u7f16\u8f91",
        pass: "\u901a\u8fc7",
        reject: "\u9a73\u56de"
      },
      loading: false,
      rows: [],
      total: 0,
      query: { pageNum: 1, pageSize: 10, auditStatus: '0' }
    }
  },
  computed: {
    pricePrefix() {
      return String.fromCharCode(0xffe5)
    }
  },
  created() { this.getList() },
  methods: {
    goGoodsAdmin() {
      this.$router.push({ path: '/ershou/goods' })
    },
    goEdit(row) {
      this.$router.push({ path: '/ershou/goods', query: { openEdit: String(row.goodsId) } })
    },
    getList() {
      this.loading = true
      listAdminGoods(this.query).then(res => {
        this.rows = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
    },
    pass(row) {
      this.$prompt("\u5ba1\u6838\u5907\u6ce8\uff08\u53ef\u9009\uff09", "\u5ba1\u6838\u901a\u8fc7", { confirmButtonText: "\u786e\u5b9a", cancelButtonText: "\u53d6\u6d88" }).then(({ value }) => {
        auditPass(row.goodsId, value).then(() => { this.$message.success("\u5df2\u901a\u8fc7"); this.getList() })
      }).catch(() => {})
    },
    reject(row) {
      this.$prompt("\u9a73\u56de\u539f\u56e0", "\u9a73\u56de", { confirmButtonText: "\u786e\u5b9a", cancelButtonText: "\u53d6\u6d88", inputPattern: /.+/ }).then(({ value }) => {
        auditReject(row.goodsId, value).then(() => { this.$message.success("\u5df2\u9a73\u56de"); this.getList() })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.mb12 { margin-bottom: 12px; }
.toolbar { margin-bottom: 12px; }
</style>
