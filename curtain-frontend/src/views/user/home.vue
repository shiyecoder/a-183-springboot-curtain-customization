<template>
  <div class="home-page">
    <!-- Hero Banner -->
    <section class="hero-banner">
      <div class="hero-content">
        <h1 class="hero-title">定制您的专属窗帘</h1>
        <p class="hero-subtitle">从面料选择到精工制作，为您打造舒适温馨的居家空间</p>
        <el-button type="primary" size="large" round class="hero-btn" @click="$router.push('/products')">
          浏览窗帘展厅
          <el-icon class="el-icon--right"><ArrowRight /></el-icon>
        </el-button>
      </div>
      <svg class="hero-deco" viewBox="0 0 400 200" fill="none">
        <path d="M0,10 Q50,0 100,10 Q150,20 200,10 Q250,0 300,10 Q350,20 400,10 L400,200 L0,200Z" fill="rgba(45,140,240,0.06)"/>
        <path d="M20,15 C20,15 25,80 30,150 C32,170 18,170 20,150 C25,80 20,15 20,15Z" fill="rgba(45,140,240,0.1)"/>
        <path d="M80,12 C80,12 85,70 90,140 C92,160 78,160 80,140 C85,70 80,12 80,12Z" fill="rgba(45,140,240,0.08)"/>
        <path d="M140,10 C140,10 145,75 148,145 C150,165 136,165 138,145 C143,75 140,10 140,10Z" fill="rgba(45,140,240,0.12)"/>
        <path d="M300,12 C300,12 305,80 308,145 C310,165 296,165 298,145 C303,80 300,12 300,12Z" fill="rgba(45,140,240,0.08)"/>
        <path d="M360,10 C360,10 365,75 368,140 C370,160 356,160 358,140 C363,75 360,10 360,10Z" fill="rgba(45,140,240,0.1)"/>
        <rect x="0" y="5" width="400" height="5" rx="2.5" fill="rgba(200,168,110,0.3)"/>
      </svg>
    </section>

    <!-- 系统公告 -->
    <section class="section announcement-section" v-if="announcements.length > 0">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><Bell /></el-icon>
          系统公告
        </h2>
      </div>
      <div class="announcement-list">
        <div
          v-for="item in announcements"
          :key="item.id"
          class="announcement-card"
          @click="showAnnouncement(item)"
        >
          <div class="announcement-top">
            <el-icon class="ann-icon"><Notification /></el-icon>
            <h3 class="ann-title">{{ item.title }}</h3>
            <span class="ann-date">{{ formatDate(item.createTime) }}</span>
          </div>
          <p class="ann-summary">{{ truncate(item.content, 100) }}</p>
        </div>
      </div>
    </section>

    <!-- 热门窗帘推荐 -->
    <section class="section products-section">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><Star /></el-icon>
          热门推荐
        </h2>
        <el-button text type="primary" @click="$router.push('/products')">查看全部 <el-icon class="el-icon--right"><ArrowRight /></el-icon></el-button>
      </div>
      <div class="product-grid" v-loading="productsLoading">
        <div
          v-for="item in featuredProducts"
          :key="item.id"
          class="product-card"
          @click="$router.push('/products')"
        >
          <div class="product-img-wrap">
            <el-image
              v-if="item.image"
              :src="'/uploads/' + item.image"
              fit="cover"
              class="product-img"
            />
            <div v-else class="product-img-placeholder">
              <svg viewBox="0 0 64 64" fill="none" width="48" height="48">
                <rect x="12" y="8" width="40" height="4" rx="2" fill="#c8a86e" opacity="0.5"/>
                <path d="M16,12 Q18,18 17,30 Q16,42 20,52 L16,52 Q14,42 15,30 Q16,18 16,12Z" fill="#2d8cf0" opacity="0.2"/>
                <path d="M26,12 Q29,18 27,32 Q25,44 30,52 L26,52 Q23,42 25,30 Q27,18 26,12Z" fill="#2d8cf0" opacity="0.3"/>
                <path d="M36,12 Q38,17 37,31 Q36,44 39,52 L36,52 Q34,42 35,30 Q36,17 36,12Z" fill="#2d8cf0" opacity="0.25"/>
                <path d="M46,12 Q48,18 47,30 Q46,42 49,52 L46,52 Q44,42 45,30 Q46,18 46,12Z" fill="#2d8cf0" opacity="0.2"/>
              </svg>
            </div>
          </div>
          <div class="product-info">
            <h4 class="product-name">{{ item.name }}</h4>
            <div class="product-meta">
              <el-tag size="small" type="info" effect="plain">{{ item.categoryName || '窗帘' }}</el-tag>
              <span v-if="item.style" class="product-style">{{ item.style }}</span>
            </div>
            <div class="product-bottom">
              <span class="product-price">¥{{ item.basePrice }}</span>
              <span class="product-price-label">起</span>
            </div>
          </div>
        </div>
        <el-empty v-if="!productsLoading && featuredProducts.length === 0" description="暂无推荐产品" />
      </div>
    </section>

    <!-- 服务特色 -->
    <section class="section features-section">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><Medal /></el-icon>
          我们的服务
        </h2>
      </div>
      <div class="features-grid">
        <div class="feature-card">
          <div class="feature-icon-wrap" style="background: rgba(45,140,240,0.1); color: #2d8cf0;">
            <el-icon :size="28"><Brush /></el-icon>
          </div>
          <h4>个性定制</h4>
          <p>尺寸、面料、风格，一切由您做主</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon-wrap" style="background: rgba(103,194,58,0.1); color: #67c23a;">
            <el-icon :size="28"><Check /></el-icon>
          </div>
          <h4>品质保障</h4>
          <p>精选面料，严格质检，品质可靠</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon-wrap" style="background: rgba(230,162,60,0.1); color: #e6a23c;">
            <el-icon :size="28"><Van /></el-icon>
          </div>
          <h4>上门安装</h4>
          <p>专业师傅免费上门量尺安装</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon-wrap" style="background: rgba(144,147,153,0.1); color: #909399;">
            <el-icon :size="28"><Service /></el-icon>
          </div>
          <h4>售后无忧</h4>
          <p>完善售后体系，让您没有后顾之忧</p>
        </div>
      </div>
    </section>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="annDialogVisible" :title="annDetail.title" width="640px">
      <div class="ann-detail-meta">
        发布时间: {{ formatDate(annDetail.createTime) }}
        <span v-if="annDetail.publisherName">&nbsp;·&nbsp;发布人: {{ annDetail.publisherName }}</span>
      </div>
      <div class="ann-detail-content">{{ annDetail.content }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAnnouncementList } from '@/api/announcement'
import { getAllProducts } from '@/api/product'

const announcements = ref([])
const featuredProducts = ref([])
const productsLoading = ref(false)
const annDialogVisible = ref(false)
const annDetail = ref({})

const formatDate = (dt) => {
  if (!dt) return ''
  return dt.substring(0, 10)
}

const truncate = (str, len) => {
  if (!str) return ''
  return str.length > len ? str.substring(0, len) + '...' : str
}

const showAnnouncement = (item) => {
  annDetail.value = item
  annDialogVisible.value = true
}

const loadAnnouncements = async () => {
  try {
    const res = await getAnnouncementList({ pageNum: 1, pageSize: 5, status: 1 })
    announcements.value = res.data?.list || []
  } catch (e) {
    console.error('加载公告失败', e)
  }
}

const loadFeaturedProducts = async () => {
  productsLoading.value = true
  try {
    const res = await getAllProducts()
    const all = res.data || []
    // 只取上架的前8个
    featuredProducts.value = all.filter(p => p.status === 1).slice(0, 8)
  } finally {
    productsLoading.value = false
  }
}

onMounted(() => {
  loadAnnouncements()
  loadFeaturedProducts()
})
</script>

<style scoped>
.home-page {
  padding-bottom: 16px;
}

/* ========== Hero Banner ========== */
.hero-banner {
  position: relative;
  background: linear-gradient(135deg, #1a3a5c 0%, #2d6eb0 50%, #1e4a7a 100%);
  border-radius: 16px;
  padding: 56px 48px;
  margin-bottom: 24px;
  overflow: hidden;
  color: #fff;
}
.hero-content { position: relative; z-index: 1; }
.hero-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 12px;
  letter-spacing: 2px;
}
.hero-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0 0 28px;
}
.hero-btn {
  font-size: 16px;
  padding: 12px 32px;
  background: #fff;
  color: #2d8cf0;
  border: none;
  font-weight: 600;
}
.hero-btn:hover {
  background: #f0f7ff;
  color: #1a6ed0;
}
.hero-deco {
  position: absolute;
  right: 0;
  bottom: 0;
  width: 400px;
  height: 200px;
  opacity: 0.6;
}

/* ========== 通用 Section ========== */
.section { margin-bottom: 24px; }
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: #1d2b3a;
  margin: 0;
}
.section-title .el-icon { color: #2d8cf0; }

/* ========== 公告 ========== */
.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.announcement-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  cursor: pointer;
  transition: all 0.25s;
  border: 1px solid #ebeef5;
}
.announcement-card:hover {
  box-shadow: 0 4px 16px rgba(45, 140, 240, 0.1);
  border-color: #2d8cf0;
  transform: translateY(-1px);
}
.announcement-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}
.ann-icon { color: #e6a23c; font-size: 18px; flex-shrink: 0; }
.ann-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  flex: 1;
}
.ann-date { color: #909399; font-size: 13px; flex-shrink: 0; }
.ann-summary { color: #909399; font-size: 14px; margin: 0; line-height: 1.6; }

/* ========== 产品网格 ========== */
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #ebeef5;
}
.product-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  transform: translateY(-4px);
}
.product-img-wrap {
  width: 100%;
  height: 180px;
  overflow: hidden;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}
.product-img { width: 100%; height: 100%; }
.product-img-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f0f7ff, #e8f0fe);
}
.product-info { padding: 14px 16px; }
.product-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.product-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}
.product-style { font-size: 12px; color: #909399; }
.product-bottom {
  display: flex;
  align-items: baseline;
  gap: 2px;
}
.product-price { font-size: 20px; font-weight: 700; color: #e6393d; }
.product-price-label { font-size: 12px; color: #909399; }

/* ========== 特色服务 ========== */
.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.feature-card {
  background: #fff;
  border-radius: 12px;
  padding: 28px 20px;
  text-align: center;
  border: 1px solid #ebeef5;
  transition: all 0.25s;
}
.feature-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  transform: translateY(-2px);
}
.feature-icon-wrap {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
}
.feature-card h4 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 8px;
}
.feature-card p {
  font-size: 13px;
  color: #909399;
  margin: 0;
  line-height: 1.5;
}

/* ========== 公告弹窗 ========== */
.ann-detail-meta {
  color: #909399;
  font-size: 13px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}
.ann-detail-content {
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
  font-size: 15px;
}

@media (max-width: 1024px) {
  .product-grid { grid-template-columns: repeat(3, 1fr); }
  .features-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 640px) {
  .product-grid { grid-template-columns: repeat(2, 1fr); }
  .hero-banner { padding: 36px 24px; }
  .hero-title { font-size: 24px; }
}
</style>
