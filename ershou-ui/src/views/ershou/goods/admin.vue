<template>
  <div class="app-container">
    <el-alert type="info" show-icon :closable="false" class="mb12" :title="t.flowTitle" :description="t.flowDesc" />
    <el-form :inline="true" size="small" class="search-form" @submit.native.prevent="getList">
      <el-form-item :label="t.titleLabel">
        <el-input v-model="query.title" clearable :placeholder="t.titlePh" @keyup.enter.native="getList" />
      </el-form-item>
      <el-form-item :label="t.auditLabel">
        <el-select v-model="query.auditStatus" clearable :placeholder="t.all">
          <el-option :label="t.auditPending" value="0" />
          <el-option :label="t.auditPass" value="1" />
          <el-option :label="t.auditReject" value="2" />
        </el-select>
      </el-form-item>
      <el-form-item :label="t.saleLabel">
        <el-select v-model="query.saleStatus" clearable :placeholder="t.all">
          <el-option :label="t.saleOff" value="0" />
          <el-option :label="t.saleOn" value="1" />
          <el-option :label="t.saleTrading" value="2" />
          <el-option :label="t.saleSold" value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="getList">{{ t.search }}</el-button>
        <el-button type="success" icon="el-icon-plus" @click="openAdd" v-hasPermi="['ershou:goods:add']">{{ t.addGoods }}</el-button>
        <el-button v-if="hasAuditPerm" type="default" icon="el-icon-view" @click="goAudit">{{ t.goAudit }}</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" stripe border>
      <el-table-column label="ID" prop="goodsId" width="72" align="center" />
      <el-table-column :label="t.imagesLabel" width="92" align="center">
        <template slot-scope="s">
          <image-preview v-if="s.row.images" :src="s.row.images" width="56" height="56" />
          <span v-else class="text-muted">无</span>
        </template>
      </el-table-column>
      <el-table-column :label="t.titleLabel" prop="title" min-width="140" show-overflow-tooltip />
      <el-table-column :label="t.sellerIdCol" min-width="130" show-overflow-tooltip>
        <template slot-scope="s">{{ sellerText(s.row) }}</template>
      </el-table-column>
      <el-table-column :label="t.auditLabel" width="92" align="center">
        <template slot-scope="s">{{ auditLabel(s.row.auditStatus) }}</template>
      </el-table-column>
      <el-table-column :label="t.saleLabel" width="92" align="center">
        <template slot-scope="s">{{ saleLabel(s.row.saleStatus) }}</template>
      </el-table-column>
      <el-table-column :label="t.priceCol" width="100" align="right">
        <template slot-scope="s">{{ pricePrefix + s.row.price }}</template>
      </el-table-column>
      <el-table-column :label="t.actions" width="360" fixed="right" align="center">
        <template slot-scope="s">
          <el-button size="mini" type="primary" plain @click="openEdit(s.row)" v-hasPermi="['ershou:goods:edit']">{{ t.edit }}</el-button>
          <el-button
            v-if="canPutOn(s.row)"
            size="mini"
            type="success"
            @click="putOn(s.row)"
            v-hasPermi="['ershou:goods:edit']"
          >{{ t.putOn }}</el-button>
          <el-button
            v-if="canForceOff(s.row)"
            size="mini"
            type="warning"
            @click="forceOff(s.row)"
            v-hasPermi="['ershou:goods:offline']"
          >{{ t.forceOff }}</el-button>
          <el-button
            v-if="canViewAuditRemark(s.row)"
            size="mini"
            type="info"
            plain
            @click="showAuditRemark(s.row)"
          >{{ t.auditRemark }}</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />

    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogOpen"
      width="900px"
      top="6vh"
      append-to-body
      custom-class="goods-admin-dialog"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="108px">
        <el-form-item v-if="isEditMode" :label="t.goodsIdLabel">
          <el-input :value="String(form.goodsId)" disabled />
          <div class="hint">{{ t.goodsIdHint }}</div>
        </el-form-item>
        <el-form-item :label="t.sellerUserIdLabel" prop="sellerUserId">
          <el-select
            v-model="form.sellerUserId"
            filterable
            remote
            clearable
            reserve-keyword
            :placeholder="t.sellerSelectPlaceholder"
            :remote-method="remoteSellerSearch"
            :loading="sellerLoading"
            style="width:100%"
            @visible-change="handleSellerVisible"
          >
            <el-option
              v-for="item in sellerOptions"
              :key="item.userId"
              :label="sellerOptionLabel(item)"
              :value="item.userId"
            />
          </el-select>
          <div class="hint">{{ t.sellerHint }}</div>
        </el-form-item>
        <el-form-item :label="t.categoryLabel" prop="categoryId">
          <treeselect v-model="form.categoryId" :options="categories" :normalizer="categoryNormalizer" :placeholder="t.selectPlaceholder" />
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
          <image-upload v-model="form.images" :limit="9" />
          <div class="hint">{{ t.imagesHint }}</div>
        </el-form-item>
        <el-form-item :label="t.descLabel" prop="description">
          <editor v-model="form.description" :min-height="220" />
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
import { listAdminGoods, listSellerCandidates, forceOfflineGoods, adminOnlineGoods, getAdminGoods, adminPublishGoods, adminUpdateGoods } from '@/api/ershou/goods'
import { listPublicCategory } from '@/api/ershou/category'
import auth from '@/plugins/auth'
import Pagination from '@/components/Pagination'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'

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
  components: { Pagination, Treeselect },
  data() {
    return {
      t: {
        flowTitle: '商品后台流程',
        flowDesc: '新增或代发商品后默认为待审、下架；审核通过后上架并在前台展示。在售商品修改后会重新待审并下架；交易中、已售商品不可编辑。审核通过后若被强制下架，可使用「上架」恢复售卖（需库存大于0）。',
        titleLabel: '标题',
        titlePh: '支持回车搜索',
        auditLabel: '审核',
        saleLabel: '售卖',
        all: '全部',
        auditPending: '待审',
        auditPass: '通过',
        auditReject: '驳回',
        saleOff: '下架',
        saleOn: '在售',
        saleTrading: '交易中',
        saleSold: '已售',
        search: '搜索',
        addGoods: '新增商品',
        goAudit: '去商品审核',
        sellerIdCol: '卖家',
        priceCol: '价格',
        actions: '操作',
        edit: '编辑',
        putOn: '上架',
        forceOff: '强制下架',
        auditRemark: '审核备注',
        goodsIdLabel: '商品ID',
        goodsIdHint: '保存时不可修改，仅用于标识当前编辑记录',
        sellerUserIdLabel: '卖家',
        sellerSelectPlaceholder: '请输入用户名、昵称或手机号搜索',
        sellerHint: '仅查询未绑定 user 角色权限字符的正常用户',
        categoryLabel: '分类',
        selectPlaceholder: '请选择',
        priceLabel: '价格',
        qualityLabel: '成色',
        stockLabel: '库存',
        imagesLabel: '商品图片',
        imagesHint: '上传后将保存为相对路径，多张以英文逗号分隔',
        descLabel: '商品描述',
        ok: '确定',
        cancel: '取消'
      },
      loading: false,
      rows: [],
      total: 0,
      query: { pageNum: 1, pageSize: 10 },
      categories: [],
      sellerLoading: false,
      sellerOptions: [],
      dialogOpen: false,
      dialogTitle: '',
      saving: false,
      form: emptyForm(),
      rules: {
        sellerUserId: [{ required: true, message: '请选择卖家', trigger: 'change' }],
        categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
        title: [{ required: true, message: '请填写标题', trigger: 'blur' }],
        price: [{ required: true, message: '请填写价格', trigger: 'change' }]
      }
    }
  },
  computed: {
    pricePrefix() {
      return '¥'
    },
    hasAuditPerm() {
      return auth.hasPermi('ershou:goods:audit')
    },
    isEditMode() {
      return this.form.goodsId != null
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
  created() {
    this.loadCategories()
    this.getList()
  },
  methods: {
    auditLabel(v) {
      const m = { 0: '待审', 1: '通过', 2: '驳回' }
      return m[v] || m[String(v)] || v
    },
    saleLabel(v) {
      const m = { 0: '下架', 1: '在售', 2: '交易中', 3: '已售' }
      return m[v] || m[String(v)] || v
    },
    sellerText(row) {
      const name = row.sellerNickName || row.sellerUserId
      return name ? name + '（ID：' + row.sellerUserId + '）' : '-'
    },
    sellerOptionLabel(item) {
      const nickName = item.nickName || item.userName
      return nickName + ' / ' + item.userName + ' / ID：' + item.userId
    },
    canViewAuditRemark(row) {
      const auditStatus = String(row.auditStatus)
      return auditStatus === '1' || auditStatus === '2'
    },
    canPutOn(row) {
      return String(row.auditStatus) === '1' && String(row.saleStatus) === '0'
    },
    canForceOff(row) {
      const s = String(row.saleStatus)
      return s === '1' || s === '2'
    },
    categoryNormalizer(node) {
      return {
        id: node.categoryId,
        label: node.categoryName,
        children: node.children && node.children.length ? node.children : undefined
      }
    },
    loadCategories() {
      listPublicCategory().then(res => {
        this.categories = res.data || []
      })
    },
    handleSellerVisible(visible) {
      if (visible && this.sellerOptions.length === 0) {
        this.remoteSellerSearch('')
      }
    },
    remoteSellerSearch(keyword) {
      this.sellerLoading = true
      listSellerCandidates({ keyword })
        .then(res => {
          this.sellerOptions = res.data || []
        })
        .finally(() => {
          this.sellerLoading = false
        })
    },
    ensureSellerOption(goods) {
      if (!goods.sellerUserId) return
      const exists = this.sellerOptions.some(item => item.userId === goods.sellerUserId)
      if (!exists) {
        this.sellerOptions.unshift({
          userId: goods.sellerUserId,
          userName: goods.sellerUserId,
          nickName: goods.sellerNickName || goods.sellerUserId
        })
      }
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
    goAudit() {
      if (!auth.hasPermi('ershou:goods:audit')) {
        this.$modal.msgWarning('您没有商品审核权限，请联系管理员分配 ershou:goods:audit 权限')
        return
      }
      this.$router.push({ path: '/ershou/audit' })
    },
    openAdd() {
      this.dialogTitle = '新增商品（代发）'
      this.form = emptyForm()
      this.form.stock = 1
      this.dialogOpen = true
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },
    openEdit(row) {
      this.loadAndEdit(row.goodsId)
    },
    loadAndEdit(goodsId) {
      getAdminGoods(goodsId)
        .then(res => {
          const d = res.data || {}
          this.dialogTitle = '编辑商品'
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
          this.ensureSellerOption(d)
          this.dialogOpen = true
          this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
        })
        .catch(() => {
          this.$message.error('加载商品失败')
        })
    },
    resetForm() {
      this.form = emptyForm()
    },
    submitForm() {
      this.$refs.formRef.validate(valid => {
        if (!valid) return
        this.saving = true
        const f = this.form
        const payload = f.goodsId
          ? {
              goodsId: f.goodsId,
              sellerUserId: f.sellerUserId,
              categoryId: f.categoryId,
              title: f.title,
              price: f.price,
              qualityTag: f.qualityTag,
              stock: f.stock,
              images: f.images,
              description: f.description
            }
          : {
              sellerUserId: f.sellerUserId,
              categoryId: f.categoryId,
              title: f.title,
              price: f.price,
              qualityTag: f.qualityTag,
              stock: f.stock,
              images: f.images,
              description: f.description
            }
        const req = f.goodsId ? adminUpdateGoods(payload) : adminPublishGoods(payload)
        req
          .then(() => {
            this.$modal.msgSuccess('保存成功')
            this.dialogOpen = false
            this.getList()
            if (this.$route.query.openEdit) {
              const q = { ...this.$route.query }
              delete q.openEdit
              this.$router.replace({ path: this.$route.path, query: q })
            }
          })
          .finally(() => {
            this.saving = false
          })
      })
    },
    putOn(row) {
      this.$confirm('确定将商品「' + row.title + '」重新上架？', '提示', { type: 'warning' })
        .then(() => {
          return adminOnlineGoods(row.goodsId)
        })
        .then(() => {
          this.$modal.msgSuccess('已上架')
          this.getList()
        })
        .catch(() => {})
    },
    forceOff(row) {
      this.$confirm('确定强制下架商品「' + row.title + '」？', '提示', { type: 'warning' })
        .then(() => {
          return forceOfflineGoods(row.goodsId)
        })
        .then(() => {
          this.$modal.msgSuccess('已下架')
          this.getList()
        })
        .catch(() => {})
    },
    showAuditRemark(row) {
      const remark = row.auditRemark || '暂无备注'
      this.$alert(remark, '商品「' + row.title + '」审核备注', {
        confirmButtonText: '关闭'
      })
    }
  }
}
</script>

<style scoped>
.mb12 {
  margin-bottom: 12px;
}
.search-form {
  margin-bottom: 8px;
}
.hint {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>

<style>
.goods-admin-dialog .el-dialog__body {
  max-height: calc(100vh - 220px);
  overflow-y: auto;
}
</style>
