<template>
  <div class="home">
    <!-- Hero Banner -->
    <div class="hero" v-if="!keyword">
      <h1 class="hero-title">探索思想，分享知识</h1>
      <p class="hero-sub">记录技术见解、生活感悟，与更多人一起成长</p>
    </div>

    <!-- Search + Filter -->
    <div class="controls">
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <input
          v-model="keyword"
          placeholder="搜索文章..."
          class="search-input"
          @keyup.enter="handleSearch"
          @input="debounceSearch"
        />
        <el-icon v-if="keyword" class="clear-icon" @click="keyword='';loadArticles()">
          <CircleClose />
        </el-icon>
      </div>
      <div class="category-chips">
        <button :class="['chip', { active: !category }]" @click="category='';loadArticles()">全部</button>
        <button :class="['chip', { active: category === '前端' }]" @click="setCategory('前端')">前端</button>
        <button :class="['chip', { active: category === '后端' }]" @click="setCategory('后端')">后端</button>
        <button :class="['chip', { active: category === 'AI' }]" @click="setCategory('AI')">AI</button>
        <button :class="['chip', { active: category === 'DevOps' }]" @click="setCategory('DevOps')">DevOps</button>
        <button :class="['chip', { active: category === '杂谈' }]" @click="setCategory('杂谈')">杂谈</button>
      </div>
    </div>

    <!-- Articles Grid -->
    <div v-loading="loading" class="articles-grid">
      <template v-if="articles.length > 0">
        <article
          v-for="(article, i) in articles"
          :key="article.id"
          class="card"
          :style="{ animationDelay: i * 50 + 'ms' }"
          @click="$router.push(`/articles/${article.id}`)"
        >
          <div class="card-cover" :class="'cover-' + (i % 4)">
            <span class="cover-icon">{{ categoryIcons[article.category] || '📄' }}</span>
          </div>
          <div class="card-body">
            <div class="card-meta-top">
              <span class="card-category" v-if="article.category">{{ article.category }}</span>
              <span class="card-status-draft" v-if="article.status === 0">草稿</span>
            </div>
            <h3 class="card-title">{{ article.title }}</h3>
            <p class="card-summary">{{ article.summary || article.content?.replace(/[#*`\n]/g,'').substring(0, 120) }}</p>
            <div class="card-footer">
              <span class="card-date">
                <el-icon><Clock /></el-icon> {{ formatDate(article.createdAt) }}
              </span>
              <span class="card-views">
                <el-icon><View /></el-icon> {{ article.viewCount }}
              </span>
            </div>
          </div>
        </article>
      </template>
      <div v-else-if="!loading" class="empty-state">
        <div class="empty-icon">📭</div>
        <h3>暂无文章</h3>
        <p>成为第一个分享的人吧</p>
        <el-button v-if="userStore.isLoggedIn()" class="btn-primary" style="margin-top:16px" @click="$router.push('/editor')">
          写文章
        </el-button>
      </div>
    </div>

    <!-- Pagination -->
    <div class="pagination-wrap" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        background
        @current-change="loadArticles"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getArticles, searchArticles } from '../api/article'
import { useUserStore } from '../store/user'
import { Search, Clock, View, CircleClose } from '@element-plus/icons-vue'

const userStore = useUserStore()
const articles = ref([])
const loading = ref(false)
const keyword = ref('')
const category = ref('')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

let searchTimer = null

const categoryIcons = {
  '前端': '🎨',
  '后端': '⚙️',
  'AI': '🤖',
  'DevOps': '🚀',
  '杂谈': '💭'
}

onMounted(() => loadArticles())

watch(keyword, (v) => { if (!v) loadArticles() })

function setCategory(cat) {
  category.value = category.value === cat ? '' : cat
  currentPage.value = 1
  loadArticles()
}

function debounceSearch() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(handleSearch, 400)
}

async function loadArticles() {
  loading.value = true
  try {
    const res = await getArticles({
      page: currentPage.value,
      size: pageSize.value,
      category: category.value || undefined
    })
    articles.value = res.data.records || []
    total.value = res.data.total || 0
  } catch { articles.value = [] } finally { loading.value = false }
}

async function handleSearch() {
  if (!keyword.value.trim()) { loadArticles(); return }
  loading.value = true
  try {
    const res = await searchArticles(keyword.value)
    articles.value = res.data || []
  } catch { articles.value = [] } finally { loading.value = false }
}

function formatDate(d) {
  if (!d) return ''
  const date = new Date(d)
  const now = new Date()
  const diff = now - date
  if (diff < 86400000) return '今天'
  if (diff < 172800000) return '昨天'
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}
</script>

<style scoped>
.home { max-width: 1200px; margin: 0 auto; }

/* ---- Hero ---- */
.hero {
  text-align: center;
  padding: 48px 0 40px;
}
.hero-title {
  font-size: 36px;
  font-weight: 800;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-light) 50%, var(--accent) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 12px;
}
.hero-sub {
  font-size: 16px;
  color: var(--text-secondary);
}

/* ---- Controls ---- */
.controls {
  margin-bottom: 28px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: center;
}
.search-box {
  position: relative;
  width: 100%;
  max-width: 480px;
}
.search-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-muted);
  font-size: 18px;
}
.search-input {
  width: 100%;
  padding: 12px 44px 12px 48px;
  border: 1px solid var(--border);
  border-radius: 12px;
  font-size: 15px;
  font-family: inherit;
  background: var(--bg-card);
  outline: none;
  transition: all 0.2s;
  color: var(--text);
}
.search-input:focus { border-color: var(--primary); box-shadow: 0 0 0 3px rgba(99,102,241,0.1); }
.search-input::placeholder { color: var(--text-muted); }
.clear-icon {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-muted);
  cursor: pointer;
  font-size: 18px;
}
.clear-icon:hover { color: var(--text-secondary); }

.category-chips {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: center;
}
.chip {
  padding: 6px 16px;
  border-radius: 20px;
  border: 1px solid var(--border);
  background: var(--bg-card);
  font-size: 13px;
  font-family: inherit;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}
.chip:hover { border-color: var(--primary-light); color: var(--primary); }
.chip.active {
  background: var(--primary);
  border-color: var(--primary);
  color: white;
}

/* ---- Grid ---- */
.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}

.card {
  background: var(--bg-card);
  border-radius: var(--radius);
  border: 1px solid var(--border);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s;
  animation: fadeUp 0.4s ease backwards;
}
.card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

.card-cover {
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
}
.cover-0 { background: linear-gradient(135deg, #eef2ff, #e0e7ff); }
.cover-1 { background: linear-gradient(135deg, #fef3c7, #fde68a); }
.cover-2 { background: linear-gradient(135deg, #d1fae5, #a7f3d0); }
.cover-3 { background: linear-gradient(135deg, #fce7f3, #fbcfe8); }

.card-body {
  padding: 20px;
}
.card-meta-top {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 8px;
}
.card-category {
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: var(--primary);
  background: #eef2ff;
  padding: 2px 8px;
  border-radius: 4px;
}
.card-status-draft {
  font-size: 11px;
  color: var(--accent);
  background: #fef3c7;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 600;
}
.card-title {
  font-size: 18px;
  font-weight: 600;
  line-height: 1.4;
  color: var(--text);
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.card-summary {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.card-footer {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: var(--text-muted);
  align-items: center;
}
.card-footer span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* ---- Empty ---- */
.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 20px;
}
.empty-icon { font-size: 48px; margin-bottom: 16px; }
.empty-state h3 { font-size: 20px; font-weight: 600; margin-bottom: 8px; }
.empty-state p { color: var(--text-muted); }

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
