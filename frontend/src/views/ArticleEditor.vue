<template>
  <div class="editor-page">
    <div class="editor-header">
      <router-link to="/articles" class="back-link">
        <el-icon><ArrowLeft /></el-icon>
      </router-link>
      <h2>{{ isEdit ? '编辑文章' : '写文章' }}</h2>
      <div class="editor-actions">
        <el-button :loading="saving" round @click="handleSave(0)">保存草稿</el-button>
        <el-button type="primary" :loading="saving" round @click="handleSave(1)">
          <el-icon><Upload /></el-icon> 发布
        </el-button>
      </div>
    </div>

    <div class="editor-body">
      <!-- Meta -->
      <div class="meta-bar">
        <input v-model="form.title" placeholder="文章标题..." class="title-input" maxlength="200" />
        <div class="meta-row">
          <el-select v-model="form.category" placeholder="分类" clearable class="meta-select">
            <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
          </el-select>
          <input v-model="tagsInput" placeholder="标签（逗号分隔）" class="tags-input" />
        </div>
      </div>

      <!-- Editor + Preview -->
      <div class="editor-workspace">
        <div class="pane pane-editor">
          <div class="pane-toolbar">
            <span class="pane-label">Markdown</span>
            <button class="tool-btn" title="加粗" @click="wrapText('**')"><strong>B</strong></button>
            <button class="tool-btn" title="代码" @click="wrapText('`')">&lt;/&gt;</button>
            <button class="tool-btn" title="链接" @click="insertLink()">🔗</button>
          </div>
          <textarea
            ref="editorRef"
            v-model="form.content"
            class="editor-area"
            placeholder="开始写作... 支持 Markdown 语法&#10;&#10;# 标题&#10;**加粗** *斜体* &#10;- 列表&#10;&#10;&#96;&#96;&#96;javascript&#10;console.log('hello')&#10;&#96;&#96;&#96;"
            @keydown.tab.prevent="insertTab"
          ></textarea>
        </div>
        <div class="pane pane-preview">
          <div class="pane-toolbar">
            <span class="pane-label">预览</span>
          </div>
          <div class="preview-content markdown-body" v-html="previewHtml"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArticle, createArticle, updateArticle } from '../api/article'
import { marked } from 'marked'
import hljs from 'highlight.js'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Upload } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const editorRef = ref(null)
const saving = ref(false)
const tagsInput = ref('')
const isEdit = computed(() => !!route.params.id)
const categories = ['前端', '后端', 'AI', 'DevOps', '杂谈']

const form = reactive({ title: '', content: '', summary: '', category: '', status: 0 })

marked.setOptions({
  highlight(code, lang) {
    if (lang && hljs.getLanguage(lang)) return hljs.highlight(code, { language: lang }).value
    return hljs.highlightAuto(code).value
  }
})

const previewHtml = computed(() => form.content ? marked(form.content) : '<p style="color:#94a3b8;text-align:center;padding-top:40px">在左侧输入 Markdown 预览</p>')

onMounted(async () => {
  if (isEdit.value) {
    try {
      const r = await getArticle(route.params.id)
      const a = r.data
      form.title = a.title; form.content = a.content; form.summary = a.summary || ''
      form.category = a.category || ''
      try { const t = JSON.parse(a.tags || '[]'); tagsInput.value = Array.isArray(t) ? t.join(', ') : '' } catch { tagsInput.value = a.tags || '' }
    } catch { ElMessage.error('加载失败'); router.push('/articles') }
  }
})

function wrapText(wrapper) {
  const el = editorRef.value
  const start = el.selectionStart; const end = el.selectionEnd
  const text = form.content
  const selected = text.substring(start, end)
  form.content = text.substring(0, start) + wrapper + selected + wrapper + text.substring(end)
  nextTick(() => { el.focus(); el.setSelectionRange(start + wrapper.length, end + wrapper.length) })
}

function insertTab() {
  const el = editorRef.value
  const start = el.selectionStart
  form.content = form.content.substring(0, start) + '  ' + form.content.substring(el.selectionEnd)
  nextTick(() => { el.focus(); el.setSelectionRange(start + 2, start + 2) })
}

async function handleSave(status) {
  if (!form.title.trim()) return ElMessage.warning('请输入标题')
  if (!form.content.trim()) return ElMessage.warning('请输入内容')
  saving.value = true
  try {
    const data = {
      title: form.title, content: form.content,
      summary: form.summary || form.content.replace(/[#*`\n]/g, '').substring(0, 150),
      category: form.category || null,
      tags: tagsInput.value ? JSON.stringify(tagsInput.value.split(',').map(t => t.trim()).filter(Boolean)) : null,
      status
    }
    if (isEdit.value) { await updateArticle(route.params.id, data); ElMessage.success('更新成功') }
    else { const r = await createArticle(data); ElMessage.success(status ? '发布成功' : '已存草稿'); router.replace(`/editor/${r.data.id}`) }
  } finally { saving.value = false }
}
</script>

<style scoped>
.editor-page {
  max-width: 1200px;
  margin: -12px auto 0;
}

/* Header */
.editor-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  margin-bottom: 8px;
}
.editor-header h2 {
  font-size: 18px;
  font-weight: 700;
  flex: 1;
}
.back-link {
  width: 36px; height: 36px;
  display: flex; align-items: center; justify-content: center;
  border-radius: 50%;
  transition: background 0.2s;
  color: var(--text-secondary);
}
.back-link:hover { background: var(--bg); }
.editor-actions { display: flex; gap: 8px; }

/* Meta */
.meta-bar { margin-bottom: 16px; }
.title-input {
  width: 100%;
  padding: 16px 0;
  border: none;
  font-size: 28px;
  font-weight: 700;
  font-family: inherit;
  outline: none;
  color: var(--text);
  background: transparent;
}
.title-input::placeholder { color: var(--text-muted); }
.meta-row { display: flex; gap: 12px; }
.meta-select { width: 140px; }
.tags-input {
  flex: 1;
  padding: 8px 14px;
  border: 1px solid var(--border);
  border-radius: 8px;
  font-size: 14px;
  font-family: inherit;
  outline: none;
  color: var(--text);
}
.tags-input:focus { border-color: var(--primary); }
.tags-input::placeholder { color: var(--text-muted); }

/* Workspace */
.editor-workspace {
  display: flex;
  border: 1px solid var(--border);
  border-radius: var(--radius);
  overflow: hidden;
  min-height: 520px;
  background: var(--bg-card);
}
.pane { flex: 1; display: flex; flex-direction: column; }
.pane-editor { border-right: 1px solid var(--border); }
.pane-toolbar {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background: #f8fafc;
  border-bottom: 1px solid var(--border);
}
.pane-label { font-size: 12px; font-weight: 600; color: var(--text-muted); text-transform: uppercase; letter-spacing: 1px; margin-right: 8px; }
.tool-btn {
  width: 28px; height: 28px;
  border: 1px solid var(--border);
  border-radius: 6px;
  background: white;
  font-size: 12px;
  cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  color: var(--text-secondary);
}
.tool-btn:hover { background: var(--bg); border-color: var(--text-muted); }

.editor-area {
  flex: 1;
  border: none;
  outline: none;
  resize: none;
  padding: 20px;
  font-family: 'Fira Code', 'Consolas', 'Menlo', monospace;
  font-size: 14px;
  line-height: 1.8;
  color: var(--text);
  background: transparent;
}
.editor-area::placeholder { color: var(--text-muted); }

.preview-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  font-size: 16px;
  line-height: 1.8;
  color: var(--text);
}
.preview-content :deep(h1) { font-size: 26px; margin: 20px 0 12px; }
.preview-content :deep(h2) { font-size: 20px; margin: 18px 0 10px; padding-bottom: 6px; border-bottom: 1px solid var(--border); }
.preview-content :deep(pre) { background: #1e293b; color: #e2e8f0; padding: 16px; border-radius: 8px; overflow-x: auto; line-height: 1.5; margin: 14px 0; }
.preview-content :deep(code) { background: #f1f5f9; padding: 2px 6px; border-radius: 4px; font-size: 0.9em; }
.preview-content :deep(pre code) { background: none; padding: 0; }
.preview-content :deep(blockquote) { border-left: 3px solid var(--primary-light); padding: 6px 16px; color: var(--text-secondary); margin: 12px 0; }
</style>
