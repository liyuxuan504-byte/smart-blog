<template>
  <div class="detail" v-loading="loading">
    <article class="article" v-if="article">
      <!-- Back -->
      <router-link to="/articles" class="back-link">
        <el-icon><ArrowLeft /></el-icon> 返回首页
      </router-link>

      <!-- Header -->
      <header class="article-header">
        <div class="header-meta">
          <span class="meta-category" v-if="article.category">{{ article.category }}</span>
          <span class="meta-date">{{ formatFull(article.createdAt) }}</span>
          <span class="meta-views"><el-icon><View /></el-icon> {{ article.viewCount }} 阅读</span>
        </div>
        <h1 class="article-title">{{ article.title }}</h1>
        <div class="article-tags" v-if="parseTags(article.tags).length">
          <span v-for="tag in parseTags(article.tags)" :key="tag" class="tag">#{{ tag }}</span>
        </div>
      </header>

      <!-- Content -->
      <div class="article-body markdown-body" v-html="renderedContent"></div>

      <!-- Divider -->
      <div class="article-divider">
        <span>— EOF —</span>
      </div>

      <!-- Comments -->
      <section class="comments-section">
        <h3 class="comments-title">评论 <span class="count">{{ comments.length }}</span></h3>

        <div class="comment-box" v-if="userStore.isLoggedIn()">
          <el-input
            v-model="commentText"
            type="textarea"
            :rows="3"
            placeholder="说点什么..."
            resize="none"
            class="comment-textarea"
          />
          <div class="comment-box-footer">
            <span class="hint">{{ commentText.length }}/500</span>
            <el-button type="primary" :loading="commentLoading" round @click="handleComment">
              发表评论
            </el-button>
          </div>
        </div>
        <div class="comment-login-hint" v-else>
          <el-button round class="btn-primary" @click="$router.push('/login')">登录后参与评论</el-button>
        </div>

        <div class="comments-list" v-if="comments.length">
          <div v-for="c in comments" :key="c.id" class="comment">
            <div class="comment-avatar">{{ (c.username || '匿')[0] }}</div>
            <div class="comment-main">
              <div class="comment-meta">
                <strong>{{ c.username || '匿名用户' }}</strong>
                <time>{{ formatFull(c.createdAt) }}</time>
              </div>
              <p class="comment-text">{{ c.content }}</p>
            </div>
            <el-button
              v-if="userStore.userId == c.userId"
              link
              type="danger"
              size="small"
              @click="handleDeleteComment(c.id)"
            >删除</el-button>
          </div>
        </div>
      </section>
    </article>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../store/user'
import { getArticle } from '../api/article'
import { getComments, createComment, deleteComment } from '../api/comment'
import { marked } from 'marked'
import hljs from 'highlight.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, View } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const article = ref(null)
const comments = ref([])
const commentText = ref('')
const commentLoading = ref(false)

marked.setOptions({
  highlight(code, lang) {
    if (lang && hljs.getLanguage(lang)) return hljs.highlight(code, { language: lang }).value
    return hljs.highlightAuto(code).value
  }
})

const renderedContent = computed(() => article.value?.content ? marked(article.value.content) : '')

onMounted(() => { loadArticle(); loadComments() })

async function loadArticle() {
  loading.value = true
  try { const r = await getArticle(route.params.id); article.value = r.data } finally { loading.value = false }
}

async function loadComments() {
  try { const r = await getComments(route.params.id); comments.value = r.data || [] } catch { comments.value = [] }
}

async function handleComment() {
  if (!commentText.value.trim()) return ElMessage.warning('请输入评论内容')
  commentLoading.value = true
  try { await createComment(route.params.id, { content: commentText.value }); commentText.value = ''; loadComments() }
  finally { commentLoading.value = false }
}

async function handleDeleteComment(id) {
  try {
    await ElMessageBox.confirm('删除这条评论？', '提示', { type: 'warning' })
    await deleteComment(route.params.id, id); loadComments()
  } catch {}
}

function parseTags(t) {
  if (!t) return []
  try { const p = JSON.parse(t); return Array.isArray(p) ? p : [] } catch { return [] }
}

function formatFull(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('zh-CN', { year:'numeric', month:'long', day:'numeric', hour:'2-digit', minute:'2-digit' })
}
</script>

<style scoped>
.detail { max-width: 780px; margin: 0 auto; }

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--text-muted);
  font-size: 14px;
  margin-bottom: 24px;
  transition: color 0.2s;
}
.back-link:hover { color: var(--primary); }

/* Header */
.article-header { margin-bottom: 32px; }
.header-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  font-size: 13px;
}
.meta-category {
  font-weight: 600;
  color: var(--primary);
  background: #eef2ff;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
}
.meta-date { color: var(--text-muted); }
.meta-views { color: var(--text-muted); display: flex; align-items: center; gap: 4px; }

.article-title {
  font-size: 34px;
  font-weight: 800;
  line-height: 1.3;
  letter-spacing: -0.5px;
  color: var(--text);
  margin-bottom: 16px;
}
.article-tags { display: flex; gap: 10px; flex-wrap: wrap; }
.tag {
  font-size: 13px;
  color: var(--primary);
  font-weight: 500;
}

/* Body */
.article-body {
  font-size: 17px;
  line-height: 1.85;
  color: var(--text);
  word-break: break-word;
}
.article-body :deep(h1) { font-size: 28px; font-weight: 700; margin: 40px 0 16px; }
.article-body :deep(h2) { font-size: 22px; font-weight: 700; margin: 36px 0 14px; padding-bottom: 8px; border-bottom: 1px solid var(--border); }
.article-body :deep(h3) { font-size: 18px; font-weight: 600; margin: 28px 0 12px; }
.article-body :deep(p) { margin-bottom: 18px; }
.article-body :deep(ul), .article-body :deep(ol) { padding-left: 24px; margin-bottom: 18px; }
.article-body :deep(li) { margin-bottom: 6px; }
.article-body :deep(blockquote) {
  border-left: 4px solid var(--primary-light);
  padding: 8px 20px;
  margin: 20px 0;
  background: #f8fafc;
  border-radius: 0 8px 8px 0;
  color: var(--text-secondary);
}
.article-body :deep(code) {
  background: #f1f5f9;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.9em;
  font-family: 'Fira Code', 'Consolas', monospace;
}
.article-body :deep(pre) {
  background: #1e293b;
  color: #e2e8f0;
  padding: 20px;
  border-radius: 10px;
  overflow-x: auto;
  margin: 20px 0;
  line-height: 1.6;
}
.article-body :deep(pre code) { background: none; padding: 0; color: inherit; }
.article-body :deep(a) { color: var(--primary); text-decoration: underline; }
.article-body :deep(img) { max-width: 100%; border-radius: 8px; margin: 16px 0; }

/* Divider */
.article-divider {
  text-align: center;
  margin: 48px 0 32px;
  color: var(--text-muted);
  font-size: 13px;
  letter-spacing: 4px;
}

/* Comments */
.comments-title { font-size: 20px; font-weight: 700; margin-bottom: 20px; }
.count { color: var(--text-muted); font-weight: 400; }

.comment-box {
  background: var(--bg);
  border-radius: var(--radius);
  padding: 16px;
  margin-bottom: 24px;
}
.comment-textarea :deep(.el-textarea__inner) {
  border-radius: 8px;
  border-color: var(--border);
  font-family: inherit;
}
.comment-textarea :deep(.el-textarea__inner:focus) { border-color: var(--primary); }
.comment-box-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}
.hint { font-size: 12px; color: var(--text-muted); }

.comment-login-hint { text-align: center; padding: 24px; }

.comment {
  display: flex;
  gap: 14px;
  padding: 20px 0;
  border-bottom: 1px solid var(--border);
  align-items: flex-start;
}
.comment-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 16px;
  flex-shrink: 0;
}
.comment-main { flex: 1; min-width: 0; }
.comment-meta {
  display: flex;
  gap: 12px;
  align-items: baseline;
  margin-bottom: 6px;
}
.comment-meta strong { font-size: 14px; color: var(--text); }
.comment-meta time { font-size: 12px; color: var(--text-muted); }
.comment-text { font-size: 15px; line-height: 1.7; color: var(--text-secondary); white-space: pre-wrap; }
</style>
