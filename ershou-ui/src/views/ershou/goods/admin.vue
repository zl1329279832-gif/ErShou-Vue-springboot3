<template>
  <div class="app-container">
    <el-alert type="info" show-icon :closable="false" class="mb12" :title="t.flowTitle" :description="t.flowDesc" />
    <el-form :inline="true" size="small">
      <el-form-item :label="t.titleLabel"><el-input v-model="query.title" clearable @keyup.enter.native="getList" /></el-form-item>
      <el-form-item :label="t.auditLabel">
        <el-select v-model="query.auditStatus" clearable :placeholder="t.all">
          <el-option :label="t.auditPending" value="0" /><el-option :label="t.auditPass" value="1" /><el-option :label="t.auditReject" value="2" />
        </el-select>
      </el-form-item>
      <el-form-item :label="t.saleLabel">
        <el-select v-model="query.saleStatus" clearable :placeholder="t.all">
          <el-option :label="t.saleOff" value="0" /><el-option :label="t.saleOn" value="1" /><el-option :label="t.saleTrading" value="2" /><el-option :label="t.saleSold" value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="getList">{{ t.search }}</el-button>
        <el-button type="success" icon="el-icon-plus" @click="openAdd" v-hasPermi="['ershou:goods:add']">{{ t.addGoods }}</el-button>
        <el-button type="default" icon="el-icon-view" @click="goAudit">{{ t.goAudit }}</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="rows">
      <el-table-column label="ID" prop="goodsId" width="70" />
      <el-table-column :label="t.titleLabel" prop="title" min-width="140" show-overflow-tooltip />
      <el-table-column :label="t.sellerIdCol" prop="sellerUserId" width="88" />
      <el-table-column :label="t.auditLabel" width="88">
        <template slot-scope="s">{{ auditLabel(s.row.auditStatus) }}</template>
      </el-table-column>
      <el-table-column :label="t.saleLabel" width="88">
        <template slot-scope="s">{{ saleLabel(s.row.saleStatus) }}</template>
      </el-table-column>
      <el-table-column :label="t.priceCol" width="96">
        <template slot-scope="s">{{ pricePrefix + s.row.price }}</template>
      </el-table-column>
      <el-table-column :label="t.actions" width="260" fixed="right">
        <template slot-scope="s">
          <el-button size="mini" type="primary" plain @click="openEdit(s.row)" v-hasPermi="['ershou:goods:edit']">{{ t.edit }}</el-button>
          <el-button size="mini" type="warning" @click="forceOff(s.row)" v-hasPermi="['ershou:goods:offline']">{{ t.forceOff }}</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />

    <el-dialog :title="dialogTitle" :visible.sync="dialogOpen" width="640px" append-to-body @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item v-if="form.goodsId" :label="t.goodsIdLabel">
          <span>{{ form.goodsId }}</span>
        </el-form-item>
        <el-form-item :label="t.sellerUserIdLabel" prop="sellerUserId">
          <el-input-number v-model="form.sellerUserId" :min="1" :step="1" controls-position="right" style="width:100%" />
          <div class="hint">{{ t.sellerHint }}</div>
        </el-form-item>
        <el-form-item :label="t.categoryLabel" prop="categoryId">
          <el-select v-model="form.categoryId" :placeholder="t.selectPlaceholder" filterable style="width:100%">
            <el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t.titleLabel" prop="title">
          <el-input v-model="form.title" maxlength="128" show-word-limit />
        </el-form-item>
        <el-form-item :label="t.priceLabel" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" style="width:100%" />
        </el-form-item>
        <el-form-item :label="t.qualityLabel" prop="qualityTag">
          <el-input v-model="form.qualityTag" maxlength="32" />
        </el-form-item>
        <el-form-item :label="t.stockLabel" prop="stock">
          <el-input-number v-model="form.stock" :min="1" :max="999" :step="1" style="width:100%" />
        </el-form-item>
        <el-form-item :label="t.imagesLabel" prop="images">
          <el-input v-model="form.images" type="textarea" :rows="2" :placeholder="t.imagesPh" />
        </el-form-item>
        <el-form-item :label="t.descLabel" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" :loading="saving" @click="submitForm">{{ t.ok }}</el-button>
        <el-button @click="dialogOpen = false">{{ t.cancel }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listAdminGoods, forceOfflineGoods, getAdminGoods, adminPublishGoods, adminUpdateGoods } from '@/api/ershou/goods'
import { listPublicCategory } from '@/api/ershou/category'
import Pagination from '@/components/Pagination'

const emptyForm = () => ({
  goodsId: undefined,
  sellerUserId: undefined,
  categoryId: undefined,
  title: '',
  price: undefined,
  qualityTag: '',
  stock: 1,
  images: '',
  description: ''
})

export default {
  name: 'ErshouGoodsAdmin',
  components: { Pagination },
  data() {
    return {
      t: {
        flowTitle: "\u5546\u54c1\u540e\u53f0\u6d41\u7a0b",
        flowDesc: "\u2460\u0020\u5728\u6b64\u65b0\u589e\u6216\u4ee3\u53d1\u5546\u54c1\uff08\u5f85\u5ba1\u3001\u4e0b\u67b6\uff09\u2192\u0020\u2461\u0020\u5546\u54c1\u5ba1\u6838\u901a\u8fc7\u5e76\u4e0a\u67b6\u0020\u2192\u0020\u2462\u0020\u524d\u53f0\u5c55\u793a\u3002\u5728\u552e\u5546\u54c1\u4fee\u6539\u540e\u5c06\u91cd\u65b0\u5f85\u5ba1\u4e0b\u67b6\uff1b\u4ea4\u6613\u4e2d\u002f\u5df2\u552e\u4e0d\u53ef\u7f16\u8f91\uff0c\u4ec5\u53ef\u5f3a\u5236\u4e0b\u67b6\u3002",
        titleLabel: "\u6807\u9898",
        auditLabel: "\u5ba1\u6838",
        saleLabel: "\u552e\u5356",
        all: "\u5168\u90e8",
        auditPending: "\u5f85\u5ba1",
        auditPass: "\u901a\u8fc7",
        auditReject: "\u9a73\u56de",
        saleOff: "\u4e0b\u67b6",
        saleOn: "\u5728\u552e",
        saleTrading: "\u4ea4\u6613\u4e2d",
        saleSold: "\u5df2\u552e",
        search: "\u641c\u7d22",
        addGoods: "\u65b0\u589e\u5546\u54c1",
        goAudit: "\u53bb\u5546\u54c1\u5ba1\u6838",
        sellerIdCol: "\u5356\u5bb6\u0049\u0044",
        priceCol: "\u4ef7\u683c",
        actions: "\u64cd\u4f5c",
        edit: "\u7f16\u8f91",
        forceOff: "\u5f3a\u5236\u4e0b\u67b6",
        goodsIdLabel: "\u5546\u54c1\u0049\u0044",
        sellerUserIdLabel: "\u5356\u5bb6\u7528\u6237\u0049\u0044",
        sellerHint: "\u5bf9\u5e94\u7cfb\u7edf\u7528\u6237\u8868\u0020\u0075\u0073\u0065\u0072\u005f\u0069\u0064\uff0c\u987b\u5b58\u5728\u4e14\u672a\u5220\u9664",
        categoryLabel: "\u5206\u7c7b",
        selectPlaceholder: "\u8bf7\u9009\u62e9",
        priceLabel: "\u4ef7\u683c",
        qualityLabel: "\u6210\u8272",
        stockLabel: "\u5e93\u5b58",
        imagesLabel: "\u56fe\u7247\u0055\u0052\u004c",
        imagesPh: "\u591a\u5f20\u7528\u82f1\u6587\u9017\u53f7\u5206\u9694",
        descLabel: "\u63cf\u8ff0",
        ok: "\u786e\u5b9a",
        cancel: "\u53d6\u6d88"
      },
      loading: false,
      rows: [],
      total: 0,
      query: { pageNum: 1, pageSize: 10 },
      categories: [],
      dialogOpen: false,
      dialogTitle: '',
      saving: false,
      form: emptyForm(),
      rules: {
        sellerUserId: [{ required: true, message: "\u8bf7\u586b\u5199\u5356\u5bb6\u7528\u6237\u0049\u0044", trigger: "change" ],
        categoryId: [{ required: true, message: "\u8bf7\u9009\u62e9\u5206\u7c7b", trigger: "change" ],
        title: [{ required: true, message: "\u8bf7\u586b\u5199\u6807\u9898", trigger: "blur" ],
        price: [{ required: true, message: "\u8bf7\u586b\u5199\u4ef7\u683c", trigger: "change" ]
      }
    }
  },
  watch: {
    '$route.query.openEdit': {
      handler(v) {
        if (!v) return
        const id = Number(v)
        if (!isNaN(id)) this.$nextTick(() => this.loadAndEdit(id))
      },
      immediate: true
    }
  },
  computed: {
    pricePrefix() {
      return String.fromCharCode(0xffe5)
    }
  },
  created() {
    this.loadCategories()
    this.getList()
  },
  methods: {
    auditLabel(v) {
      const m = { "0": "\u5f85\u5ba1", "1": "\u901a\u8fc7", "2": "\u9a73\u56de" }
      return m[v] || v
    },
    saleLabel(v) {
      const m = { "0": "\u4e0b\u67b6", "1": "\u5728\u552e", "2": "\u4ea4\u6613\u4e2d", "3": "\u5df2\u552e" }
      return m[v] || v
    },
    loadCategories() {
      listPublicCategory().then(res => { this.categories = res.data || [] })
    },
    getList() {
      this.loading = true
      listAdminGoods(this.query).then(res => {
        this.rows = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
    },
    goAudit() {
      this.$router.push({ path: '/ershou/audit' })
    },
    openAdd() {
      this.dialogTitle = "\u65b0\u589e\u5546\u54c1\uff08\u4ee3\u53d1\uff09"
      this.form = emptyForm()
      this.form.stock = 1
      this.dialogOpen = true
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },
    openEdit(row) {
      this.loadAndEdit(row.goodsId)
    },
    loadAndEdit(goodsId) {
      getAdminGoods(goodsId).then(res => {
        const d = res.data || {}
        this.dialogTitle = "\u7f16\u8f91\u5546\u54c1"
        this.form = {
          goodsId: d.goodsId,
          sellerUserId: d.sellerUserId,
          categoryId: d.categoryId,
          title: d.title,
          price: d.price != null ? Number(d.price) : undefined,
          qualityTag: d.qualityTag || '',
          stock: d.stock != null ? d.stock : 1,
          images: d.images || '',
          description: d.description || ''
        }
        this.dialogOpen = true
        this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
      }).catch(() => {
        this.$message.error("\u52a0\u8f7d\u5546\u54c1\u5931\u8d25")
      })
    },
    resetForm() {
      this.form = emptyForm()
    },
    submitForm() {
      this.$refs.formRef.validate(valid => {
        if (!valid) return
        this.saving = true
        const payload = { ...this.form }
        const req = payload.goodsId ? adminUpdateGoods(payload) : adminPublishGoods(payload)
        req.then(() => {
          this.$message.success("\u4fdd\u5b58\u6210\u529f")
          this.dialogOpen = false
          this.getList()
          if (this.$route.query.openEdit) {
            const q = { ...this.$route.query }
            delete q.openEdit
            this.$router.replace({ path: this.$route.path, query: q })
          }
        }).finally(() => { this.saving = false })
      })
    },
    forceOff(row) {
      this.$confirm("\u786e\u5b9a\u5f3a\u5236\u4e0b\u67b6\u5546\u54c1\u300c" + row.title + "\u300d\uff1f", "\u63d0\u793a", { type: 'warning' }).then(() => {
        forceOfflineGoods(row.goodsId).then(() => {
          this.$message.success("\u5df2\u4e0b\u67b6")
          this.getList()
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.mb12 { margin-bottom: 12px; }
.hint { font-size: 12px; color: #909399; margin-top: 4px; }
</style>
