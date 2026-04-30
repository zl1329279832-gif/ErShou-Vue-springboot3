# -*- coding: utf-8 -*-
"""Write UTF-8 SQL and ASCII-only Vue (Unicode escapes in JS) to avoid toolchain mojibake."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def write_sql():
    lines = [
        "-- \u6821\u56ed\u4e8c\u624b\u4e1a\u52a1\u83dc\u5355\uff08\u6267\u884c\u524d\u8bf7\u786e\u8ba4 menu_id \u4e0e\u73b0\u6709\u6570\u636e\u4e0d\u51b2\u7a81\uff0c\u5fc5\u8981\u65f6\u8c03\u6574 ID\uff09",
        "-- \u8d85\u7ea7\u7ba1\u7406\u5458\u5728\u300c\u89d2\u8272\u7ba1\u7406\u300d\u4e2d\u4e3a\u89d2\u8272\u52fe\u9009\u83dc\u5355\u540e\u65b9\u53ef\u8bbf\u95ee",
        "",
        "INSERT INTO sys_menu VALUES(3500, '\u6821\u56ed\u4e8c\u624b', 0, 5, 'ershou', NULL, '', '', 1, 0, 'M', '0', '0', '', 'shopping', 'admin', sysdate(), '', NULL, '\u6821\u56ed\u4e8c\u624b\u4e1a\u52a1');",
        "",
        "INSERT INTO sys_menu VALUES(3501, '\u5206\u7c7b\u7ba1\u7406', 3500, 1, 'category', 'ershou/category/index', '', '', 1, 0, 'C', '0', '0', 'ershou:category:list', 'tree', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3502, '\u5546\u54c1\u5ba1\u6838', 3500, 2, 'audit', 'ershou/goods/audit', '', '', 1, 0, 'C', '0', '0', 'ershou:goods:audit', 'eye-open', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3503, '\u5546\u54c1\u7ba1\u7406', 3500, 3, 'goods', 'ershou/goods/admin', '', '', 1, 0, 'C', '0', '0', 'ershou:goods:list', 'list', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3504, '\u8ba2\u5355\u7ba1\u7406', 3500, 4, 'order', 'ershou/order/index', '', '', 1, 0, 'C', '0', '0', 'ershou:order:list', 'order', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3505, '\u652f\u4ed8\u6d41\u6c34', 3500, 5, 'payRecord', 'ershou/payRecord/index', '', '', 1, 0, 'C', '0', '0', 'ershou:pay:list', 'money', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3506, '\u6570\u636e\u7edf\u8ba1', 3500, 6, 'stats', 'ershou/stats/index', '', '', 1, 0, 'C', '0', '0', 'ershou:stats:view', 'chart', 'admin', sysdate(), '', NULL, '');",
        "",
        "INSERT INTO sys_menu VALUES(3510, '\u5206\u7c7b\u67e5\u8be2', 3501, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:category:query', '#', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3511, '\u5206\u7c7b\u65b0\u589e', 3501, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:category:add', '#', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3512, '\u5206\u7c7b\u4fee\u6539', 3501, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:category:edit', '#', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3513, '\u5206\u7c7b\u5220\u9664', 3501, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:category:remove', '#', 'admin', sysdate(), '', NULL, '');",
        "",
        "INSERT INTO sys_menu VALUES(3520, '\u5f3a\u5236\u4e0b\u67b6', 3503, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:goods:offline', '#', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3521, '\u5546\u54c1\u67e5\u8be2', 3503, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:goods:query', '#', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3522, '\u5546\u54c1\u65b0\u589e', 3503, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:goods:add', '#', 'admin', sysdate(), '', NULL, '');",
        "INSERT INTO sys_menu VALUES(3523, '\u5546\u54c1\u4fee\u6539', 3503, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:goods:edit', '#', 'admin', sysdate(), '', NULL, '');",
        "",
    ]
    (ROOT / "sql" / "ershou_menu.sql").write_text("\n".join(lines), encoding="utf-8", newline="\n")


def _u(s: str) -> str:
    """ASCII-safe representation for embedding in generated .vue script."""
    return "".join("\\u%04x" % ord(c) for c in s)


def admin_vue():
    t = {
        "flowTitle": "\u5546\u54c1\u540e\u53f0\u6d41\u7a0b",
        "flowDesc": "\u2460 \u5728\u6b64\u65b0\u589e\u6216\u4ee3\u53d1\u5546\u54c1\uff08\u5f85\u5ba1\u3001\u4e0b\u67b6\uff09\u2192 \u2461 \u5546\u54c1\u5ba1\u6838\u901a\u8fc7\u5e76\u4e0a\u67b6 \u2192 \u2462 \u524d\u53f0\u5c55\u793a\u3002\u5728\u552e\u5546\u54c1\u4fee\u6539\u540e\u5c06\u91cd\u65b0\u5f85\u5ba1\u4e0b\u67b6\uff1b\u4ea4\u6613\u4e2d/\u5df2\u552e\u4e0d\u53ef\u7f16\u8f91\uff0c\u4ec5\u53ef\u5f3a\u5236\u4e0b\u67b6\u3002",
        "titleLabel": "\u6807\u9898",
        "auditLabel": "\u5ba1\u6838",
        "saleLabel": "\u552e\u5356",
        "all": "\u5168\u90e8",
        "auditPending": "\u5f85\u5ba1",
        "auditPass": "\u901a\u8fc7",
        "auditReject": "\u9a73\u56de",
        "saleOff": "\u4e0b\u67b6",
        "saleOn": "\u5728\u552e",
        "saleTrading": "\u4ea4\u6613\u4e2d",
        "saleSold": "\u5df2\u552e",
        "search": "\u641c\u7d22",
        "addGoods": "\u65b0\u589e\u5546\u54c1",
        "goAudit": "\u53bb\u5546\u54c1\u5ba1\u6838",
        "sellerIdCol": "\u5356\u5bb6ID",
        "priceCol": "\u4ef7\u683c",
        "actions": "\u64cd\u4f5c",
        "edit": "\u7f16\u8f91",
        "forceOff": "\u5f3a\u5236\u4e0b\u67b6",
        "goodsIdLabel": "\u5546\u54c1ID",
        "sellerUserIdLabel": "\u5356\u5bb6\u7528\u6237ID",
        "sellerHint": "\u5bf9\u5e94\u7cfb\u7edf\u7528\u6237\u8868 user_id\uff0c\u987b\u5b58\u5728\u4e14\u672a\u5220\u9664",
        "categoryLabel": "\u5206\u7c7b",
        "selectPlaceholder": "\u8bf7\u9009\u62e9",
        "priceLabel": "\u4ef7\u683c",
        "qualityLabel": "\u6210\u8272",
        "stockLabel": "\u5e93\u5b58",
        "imagesLabel": "\u56fe\u7247URL",
        "imagesPh": "\u591a\u5f20\u7528\u82f1\u6587\u9017\u53f7\u5206\u9694",
        "descLabel": "\u63cf\u8ff0",
        "ok": "\u786e\u5b9a",
        "cancel": "\u53d6\u6d88",
    }
    t_js = ",\n        ".join('%s: "%s"' % (k, _u(v)) for k, v in t.items())
    rules_js = ",\n        ".join(
        [
            'sellerUserId: [{ required: true, message: "%s", trigger: "change" ]' % _u("\u8bf7\u586b\u5199\u5356\u5bb6\u7528\u6237ID"),
            'categoryId: [{ required: true, message: "%s", trigger: "change" ]' % _u("\u8bf7\u9009\u62e9\u5206\u7c7b"),
            'title: [{ required: true, message: "%s", trigger: "blur" ]' % _u("\u8bf7\u586b\u5199\u6807\u9898"),
            'price: [{ required: true, message: "%s", trigger: "change" ]' % _u("\u8bf7\u586b\u5199\u4ef7\u683c"),
        ]
    )
    audit_map = '"0": "%s", "1": "%s", "2": "%s"' % (_u("\u5f85\u5ba1"), _u("\u901a\u8fc7"), _u("\u9a73\u56de"))
    sale_map = '"0": "%s", "1": "%s", "2": "%s", "3": "%s"' % (
        _u("\u4e0b\u67b6"),
        _u("\u5728\u552e"),
        _u("\u4ea4\u6613\u4e2d"),
        _u("\u5df2\u552e"),
    )
    dlg_add = _u("\u65b0\u589e\u5546\u54c1\uff08\u4ee3\u53d1\uff09")
    dlg_edit = _u("\u7f16\u8f91\u5546\u54c1")
    msg_load_fail = _u("\u52a0\u8f7d\u5546\u54c1\u5931\u8d25")
    msg_save_ok = _u("\u4fdd\u5b58\u6210\u529f")
    cfm_l = _u("\u786e\u5b9a\u5f3a\u5236\u4e0b\u67b6\u5546\u54c1\u300c")
    cfm_r = _u("\u300d\uff1f")
    tip = _u("\u63d0\u793a")
    msg_off_ok = _u("\u5df2\u4e0b\u67b6")
    force_confirm = '"%s" + row.title + "%s"' % (cfm_l, cfm_r)

    return """<template>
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
          <el-input-number v-model="form.sellerUserId" :min="1" :step="1" controls-position="right" style="width:100%%" />
          <div class="hint">{{ t.sellerHint }}</div>
        </el-form-item>
        <el-form-item :label="t.categoryLabel" prop="categoryId">
          <el-select v-model="form.categoryId" :placeholder="t.selectPlaceholder" filterable style="width:100%%">
            <el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t.titleLabel" prop="title">
          <el-input v-model="form.title" maxlength="128" show-word-limit />
        </el-form-item>
        <el-form-item :label="t.priceLabel" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" style="width:100%%" />
        </el-form-item>
        <el-form-item :label="t.qualityLabel" prop="qualityTag">
          <el-input v-model="form.qualityTag" maxlength="32" />
        </el-form-item>
        <el-form-item :label="t.stockLabel" prop="stock">
          <el-input-number v-model="form.stock" :min="1" :max="999" :step="1" style="width:100%%" />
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
        %(t_js)s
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
        %(rules_js)s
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
      const m = { %(audit_map)s }
      return m[v] || v
    },
    saleLabel(v) {
      const m = { %(sale_map)s }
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
      this.dialogTitle = "%(dlg_add)s"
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
        this.dialogTitle = "%(dlg_edit)s"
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
        this.$message.error("%(msg_load_fail)s")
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
          this.$message.success("%(msg_save_ok)s")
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
      this.$confirm(%(force_confirm)s, "%(tip)s", { type: 'warning' }).then(() => {
        forceOfflineGoods(row.goodsId).then(() => {
          this.$message.success("%(msg_off_ok)s")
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
""" % dict(
        t_js=t_js,
        rules_js=rules_js,
        audit_map=audit_map,
        sale_map=sale_map,
        dlg_add=dlg_add,
        dlg_edit=dlg_edit,
        msg_load_fail=msg_load_fail,
        msg_save_ok=msg_save_ok,
        force_confirm=force_confirm,
        tip=tip,
        msg_off_ok=msg_off_ok,
    )


def audit_vue():
    t = {
        "alertTitle": "\u5546\u54c1\u5ba1\u6838\u4e0e\u5546\u54c1\u7ba1\u7406",
        "alertDesc": "\u672c\u9875\u5904\u7406\u5f85\u5ba1\u5217\u8868\uff1a\u901a\u8fc7/\u9a73\u56de\u540e\u5546\u54c1\u8fdb\u5165\u5bf9\u5e94\u552e\u5356\u72b6\u6001\u3002\u82e5\u9700\u4ee3\u53d1\u3001\u6539\u4ef7\u6216\u6539\u63cf\u8ff0\uff0c\u70b9\u300c\u7f16\u8f91\u300d\u8df3\u8f6c\u5546\u54c1\u7ba1\u7406\u5e76\u6253\u5f00\u7f16\u8f91\u5f39\u7a97\uff1b\u4e5f\u53ef\u4ece\u5546\u54c1\u7ba1\u7406\u300c\u53bb\u5546\u54c1\u5ba1\u6838\u300d\u56de\u5230\u6b64\u5904\u3002",
        "goGoods": "\u53bb\u5546\u54c1\u7ba1\u7406",
        "colTitle": "\u6807\u9898",
        "colSeller": "\u5356\u5bb6",
        "colPrice": "\u4ef7\u683c",
        "colActions": "\u64cd\u4f5c",
        "edit": "\u7f16\u8f91",
        "pass": "\u901a\u8fc7",
        "reject": "\u9a73\u56de",
    }
    t_js = ",\n        ".join('%s: "%s"' % (k, _u(v)) for k, v in t.items())
    p_title = _u("\u5ba1\u6838\u5907\u6ce8\uff08\u53ef\u9009\uff09")
    p_pass = _u("\u5ba1\u6838\u901a\u8fc7")
    p_reject_title = _u("\u9a73\u56de\u539f\u56e0")
    p_reject = _u("\u9a73\u56de")
    ok = _u("\u786e\u5b9a")
    cancel = _u("\u53d6\u6d88")
    s_pass = _u("\u5df2\u901a\u8fc7")
    s_reject = _u("\u5df2\u9a73\u56de")
    return """<template>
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
        %(t_js)s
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
      this.$prompt("%(p_title)s", "%(p_pass)s", { confirmButtonText: "%(ok)s", cancelButtonText: "%(cancel)s" }).then(({ value }) => {
        auditPass(row.goodsId, value).then(() => { this.$message.success("%(s_pass)s"); this.getList() })
      }).catch(() => {})
    },
    reject(row) {
      this.$prompt("%(p_reject_title)s", "%(p_reject)s", { confirmButtonText: "%(ok)s", cancelButtonText: "%(cancel)s", inputPattern: /.+/ }).then(({ value }) => {
        auditReject(row.goodsId, value).then(() => { this.$message.success("%(s_reject)s"); this.getList() })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.mb12 { margin-bottom: 12px; }
.toolbar { margin-bottom: 12px; }
</style>
""" % dict(
        t_js=t_js,
        p_title=p_title,
        p_pass=p_pass,
        p_reject_title=p_reject_title,
        p_reject=p_reject,
        ok=ok,
        cancel=cancel,
        s_pass=s_pass,
        s_reject=s_reject,
    )


def write_goods_controller():
    """UTF-8 Java source; avoids editor toolchain mojibake on Chinese literals."""
    err_empty = "\u83b7\u53d6\u5546\u54c1\u4e3a\u7a7a"
    err_not_exist = "\u5546\u54c1\u4e0d\u5b58\u5728"
    log_add = "\u5546\u54c1\u540e\u53f0\u65b0\u589e"
    log_edit = "\u5546\u54c1\u540e\u53f0\u4fee\u6539"
    log_offline = "\u5546\u54c1\u4e0b\u67b6"
    log_pass = "\u5546\u54c1\u5ba1\u6838\u901a\u8fc7"
    log_reject = "\u5546\u54c1\u5ba1\u6838\u9a73\u56de"
    log_force = "\u5546\u54c1\u5f3a\u5236\u4e0b\u67b6"
    tpl = r"""package com.ruoyi.web.controller.ershou;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.ershou.domain.EsGoods;
import com.ruoyi.ershou.service.IEsFavoriteService;
import com.ruoyi.ershou.service.IEsGoodsService;

@RestController
@RequestMapping("/ershou/goods")
public class ErshouGoodsController extends BaseController
{
    @Autowired
    private IEsGoodsService goodsService;

    @Autowired
    private IEsFavoriteService favoriteService;

    @Anonymous
    @GetMapping("/public/list")
    public TableDataInfo publicList(EsGoods query)
    {
        startPage();
        Long uid = null;
        try
        {
            uid = SecurityUtils.getUserId();
        }
        catch (Exception ignored)
        {
        }
        List<EsGoods> list = goodsService.selectFrontList(query, uid);
        return getDataTable(list);
    }

    @Anonymous
    @GetMapping("/public/{goodsId}")
    public AjaxResult publicDetail(@PathVariable Long goodsId)
    {
        EsGoods g = goodsService.selectById(goodsId);
        if (g == null)
        {
            return error("@@ERR_EMPTY@@");
        }
        Long uid = null;
        try
        {
            uid = SecurityUtils.getUserId();
        }
        catch (Exception ignored)
        {
        }
        if (uid != null)
        {
            g.setFavorited(favoriteService.isFavorited(uid, goodsId));
        }
        return success(g);
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:list')")
    @GetMapping("/admin/list")
    public TableDataInfo adminList(EsGoods query)
    {
        startPage();
        List<EsGoods> list = goodsService.selectAdminList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:query')")
    @GetMapping("/admin/{goodsId}")
    public AjaxResult adminDetail(@PathVariable Long goodsId)
    {
        EsGoods g = goodsService.selectById(goodsId);
        return g != null ? success(g) : error("@@ERR_NOT_EXIST@@");
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:add')")
    @Log(title = "@@LOG_ADD@@", businessType = BusinessType.INSERT)
    @PostMapping("/admin")
    public AjaxResult adminPublish(@Validated @RequestBody EsGoods goods)
    {
        goods.setCreateBy(getUsername());
        goodsService.adminPublish(goods);
        return success(goods.getGoodsId());
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:edit')")
    @Log(title = "@@LOG_EDIT@@", businessType = BusinessType.UPDATE)
    @PutMapping("/admin")
    public AjaxResult adminUpdate(@Validated @RequestBody EsGoods goods)
    {
        goods.setUpdateBy(getUsername());
        return toAjax(goodsService.adminUpdate(goods));
    }

    @GetMapping("/my/list")
    public TableDataInfo myList(EsGoods query)
    {
        startPage();
        List<EsGoods> list = goodsService.selectMyGoods(SecurityUtils.getUserId(), query);
        return getDataTable(list);
    }

    @PostMapping
    public AjaxResult publish(@Validated @RequestBody EsGoods goods)
    {
        goods.setSellerUserId(SecurityUtils.getUserId());
        goods.setCreateBy(getUsername());
        goodsService.publish(goods);
        return success(goods.getGoodsId());
    }

    @PutMapping
    public AjaxResult editMine(@Validated @RequestBody EsGoods goods)
    {
        goods.setUpdateBy(getUsername());
        return toAjax(goodsService.updateMyGoods(goods, SecurityUtils.getUserId()));
    }

    @Log(title = "@@LOG_OFFLINE@@", businessType = BusinessType.UPDATE)
    @PutMapping("/offline/{goodsId}")
    public AjaxResult offlineMine(@PathVariable Long goodsId)
    {
        return toAjax(goodsService.offlineMyGoods(goodsId, SecurityUtils.getUserId()));
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:audit')")
    @Log(title = "@@LOG_PASS@@", businessType = BusinessType.UPDATE)
    @PutMapping("/audit/pass/{goodsId}")
    public AjaxResult auditPass(@PathVariable Long goodsId, String auditRemark)
    {
        return toAjax(goodsService.auditPass(goodsId, auditRemark));
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:audit')")
    @Log(title = "@@LOG_REJECT@@", businessType = BusinessType.UPDATE)
    @PutMapping("/audit/reject/{goodsId}")
    public AjaxResult auditReject(@PathVariable Long goodsId, String auditRemark)
    {
        return toAjax(goodsService.auditReject(goodsId, auditRemark));
    }

    @PreAuthorize("@ss.hasPermi('ershou:goods:offline')")
    @Log(title = "@@LOG_FORCE@@", businessType = BusinessType.UPDATE)
    @PutMapping("/admin/forceOffline/{goodsId}")
    public AjaxResult forceOffline(@PathVariable Long goodsId)
    {
        return toAjax(goodsService.forceOffline(goodsId));
    }
}
"""
    out = (
        tpl.replace("@@ERR_EMPTY@@", err_empty)
        .replace("@@ERR_NOT_EXIST@@", err_not_exist)
        .replace("@@LOG_ADD@@", log_add)
        .replace("@@LOG_EDIT@@", log_edit)
        .replace("@@LOG_OFFLINE@@", log_offline)
        .replace("@@LOG_PASS@@", log_pass)
        .replace("@@LOG_REJECT@@", log_reject)
        .replace("@@LOG_FORCE@@", log_force)
    )
    path = ROOT / "ershou-admin" / "src" / "main" / "java" / "com" / "ruoyi" / "web" / "controller" / "ershou" / "ErshouGoodsController.java"
    path.write_text(out, encoding="utf-8", newline="\n")


def main():
    write_sql()
    write_goods_controller()
    ui = ROOT / "ershou-ui" / "src" / "views" / "ershou" / "goods"
    (ui / "admin.vue").write_text(admin_vue(), encoding="utf-8", newline="\n")
    (ui / "audit.vue").write_text(audit_vue(), encoding="utf-8", newline="\n")
    print("Wrote sql/ershou_menu.sql, ErshouGoodsController.java, admin.vue, audit.vue")


if __name__ == "__main__":
    main()
