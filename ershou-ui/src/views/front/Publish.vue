<template>
  <div class="front-page publish-page">
    <section class="front-hero">
      <div class="hero-badge">发布闲置</div>
      <h1>把闲置变成校园里的新价值</h1>
      <p>上传清晰图片、填写真实描述，提交后进入审核流程，审核通过即可在首页展示。</p>
    </section>

    <section class="front-card form-card">
      <el-form ref="form" :model="form" :rules="rules" label-width="96px" v-loading="submitting">
        <el-row :gutter="18">
          <el-col :xs="24" :md="14">
            <el-form-item label="标题" prop="title">
              <el-input v-model="form.title" maxlength="128" show-word-limit placeholder="例如：九成新蓝牙耳机" />
            </el-form-item>
            <el-form-item label="分类" prop="categoryId">
              <treeselect v-model="form.categoryId" :options="categories" :normalizer="categoryNormalizer" placeholder="请选择分类" />
            </el-form-item>
            <el-row :gutter="12">
              <el-col :xs="24" :sm="12">
                <el-form-item label="价格" prop="price">
                  <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" style="width:100%" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="成色" prop="qualityTag">
                  <el-input v-model="form.qualityTag" maxlength="32" placeholder="如：九成新" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="图片" prop="images">
              <image-upload v-model="form.images" :limit="9" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="10">
            <div class="tips-card">
              <div class="section-kicker">Tips</div>
              <h3>发布建议</h3>
              <p>建议上传实拍图片，写清购买时间、使用情况和交易方式。审核通过后商品将自动上架展示。</p>
              <ul>
                <li>标题简洁，突出品牌或型号</li>
                <li>价格合理，描述真实</li>
                <li>图片清晰，避免水印遮挡</li>
              </ul>
            </div>
          </el-col>
        </el-row>
        <el-form-item label="描述" prop="description">
          <editor v-model="form.description" :min-height="220" />
        </el-form-item>
        <div class="form-actions">
          <el-button type="primary" class="primary-btn" :loading="submitting" @click="submit">提交审核</el-button>
          <el-button class="ghost-btn" @click="$router.push('/front/home')">返回首页</el-button>
        </div>
      </el-form>
    </section>
  </div>
</template>

<script>
import { listPublicCategory } from '@/api/ershou/category'
import { publishGoods } from '@/api/ershou/goods'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'

export default {
  name: 'FrontPublish',
  components: { Treeselect },
  data() {
    return {
      categories: [],
      submitting: false,
      form: { title: '', categoryId: undefined, price: undefined, qualityTag: '', images: '', description: '' },
      rules: {
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
        price: [{ required: true, message: '请输入价格', trigger: 'change' }]
      }
    }
  },
  created() {
    listPublicCategory().then(res => { this.categories = res.data || [] })
  },
  methods: {
    categoryNormalizer(node) {
      return {
        id: node.categoryId,
        label: node.categoryName,
        children: node.children && node.children.length ? node.children : undefined
      }
    },
    submit() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        this.submitting = true
        publishGoods(this.form).then(() => {
          this.$message.success('已提交审核')
          this.$router.push('/front/my-goods')
        }).finally(() => { this.submitting = false })
      })
    }
  }
}
</script>

<style scoped>
.front-page {
  color: #172b4d;
}

.front-hero,
.front-card {
  border: 1px solid rgba(255, 255, 255, 0.78);
  box-shadow: 0 18px 42px rgba(43, 84, 121, 0.08);
}

.front-hero {
  margin-bottom: 22px;
  padding: 34px;
  border-radius: 28px;
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.92), rgba(238, 255, 248, 0.76)),
    url("../../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
}

.front-hero h1 {
  margin: 16px 0 10px;
  font-size: 32px;
}

.front-hero p {
  margin: 0;
  color: #557077;
  line-height: 1.8;
}

.front-card {
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.88);
}

.form-card {
  padding: 28px;
}

.hero-badge,
.section-kicker {
  display: inline-flex;
  align-items: center;
  padding: 8px 14px;
  border-radius: 999px;
  color: #119f73;
  font-size: 13px;
  font-weight: 800;
  background: rgba(24, 184, 133, 0.1);
}

.tips-card {
  padding: 22px;
  border-radius: 22px;
  background: linear-gradient(145deg, rgba(24, 184, 133, 0.1), rgba(77, 139, 255, 0.08));
}

.tips-card h3 {
  margin: 14px 0 10px;
}

.tips-card p,
.tips-card li {
  color: #60737c;
  line-height: 1.8;
}

.tips-card ul {
  padding-left: 18px;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.primary-btn {
  border: none;
  border-radius: 14px;
  font-weight: 700;
  background: linear-gradient(135deg, #18b885, #4d8bff);
}

.ghost-btn {
  border-radius: 14px;
  color: #2f78ff;
  border-color: rgba(47, 120, 255, 0.22);
  background: rgba(255, 255, 255, 0.72);
}
</style>
