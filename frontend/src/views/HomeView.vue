<template>
  <div class="container">
    <h1>外卖点评</h1>

    <!-- 写评价 -->
    <div v-if="user?.authenticated" class="card">
      <h3>写评价</h3>
      <form @submit.prevent="submitReview">
        <input v-model="form.name" placeholder="餐厅名字" required />
        <select v-model.number="form.score">
          <option v-for="s in 5" :key="s" :value="s">{{ s }}星</option>
        </select>
        <input v-model="form.content" placeholder="评价内容..." required />
        <button type="submit" class="btn btn-primary">发布评价</button>
      </form>
    </div>

    <!-- 搜索 + 排序 -->
    <div class="toolbar">
      <input v-model="keyword" placeholder="搜索餐厅..." @keyup.enter="search" />
      <button @click="search">搜索</button>
      <div class="sorts">
        <button :class="{ active: orderBy === 'idDesc' }" @click="setSort('idDesc')">最新</button>
        <button :class="{ active: orderBy === 'scoreDesc' }" @click="setSort('scoreDesc')">评分最高</button>
        <button :class="{ active: orderBy === 'idAsc' }" @click="setSort('idAsc')">最早</button>
      </div>
    </div>

    <!-- 评价列表 -->
    <div class="grid">
      <div v-for="r in reviews" :key="r.id" class="card review-card">
        <h3>{{ r.restaurantName }}</h3>
        <p class="author">{{ r.username || '匿名用户' }}</p>
        <p class="stars">{{ '★'.repeat(r.score) }}{{ '☆'.repeat(5 - r.score) }}</p>
        <p>{{ r.content }}</p>

        <!-- AI 分析结果 -->
        <div v-if="r.sentiment || r.tags || r.aiSummary" class="ai-analysis">
          <p v-if="r.aiSummary" class="ai-summary">🤖 {{ r.aiSummary }}</p>
          <div class="ai-meta">
            <span v-if="r.sentiment" class="sentiment-badge" :class="sentimentClass(r.sentiment)">
              {{ r.sentiment }}
            </span>
            <span v-if="r.tags" class="tag-list">
              <span v-for="tag in parseTags(r.tags)" :key="tag" class="tag-chip">{{ tag }}</span>
            </span>
          </div>
        </div>

        <small>{{ formatDate(r.createdAt) }}</small>
        <div v-if="user?.id === r.userId" class="actions">
          <button @click="deleteReview(r.id)">删除</button>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <button :disabled="currentPage <= 1" @click="goPage(currentPage - 1)">上一页</button>
      <span>第 {{ currentPage }} / {{ totalPages }} 页</span>
      <button :disabled="currentPage >= totalPages" @click="goPage(currentPage + 1)">下一页</button>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { reviewApi } from '../api'

export default {
  props: ['user'],
  setup(props) {
    const reviews = ref([])
    const keyword = ref('')
    const orderBy = ref('idDesc')
    const currentPage = ref(1)
    const totalPages = ref(1)
    const form = reactive({ name: '', score: 5, content: '' })

    const loadReviews = async () => {
      const res = await reviewApi.list({ keyword: keyword.value, orderBy: orderBy.value, page: currentPage.value })
      reviews.value = res.data.data
      totalPages.value = res.data.totalPages
    }

    const search = () => { currentPage.value = 1; loadReviews() }
    const setSort = (sort) => { orderBy.value = sort; search() }
    const goPage = (p) => { currentPage.value = p; loadReviews() }

    const submitReview = async () => {
      await reviewApi.create(form)
      form.name = ''; form.content = ''; form.score = 5
      search()
    }

    const deleteReview = async (id) => {
      await reviewApi.delete(id)
      loadReviews()
    }

    const formatDate = (d) => d ? new Date(d).toLocaleString('zh-CN') : ''

    // AI 分析相关辅助方法
    const parseTags = (tags) => {
      if (!tags) return []
      return tags.split(',').map(t => t.trim()).filter(Boolean)
    }

    const sentimentClass = (sentiment) => {
      if (!sentiment) return ''
      if (sentiment.includes('正面')) return 'sentiment-positive'
      if (sentiment.includes('负面')) return 'sentiment-negative'
      return 'sentiment-neutral'
    }

    onMounted(loadReviews)

    return { reviews, keyword, orderBy, currentPage, totalPages, form,
             loadReviews, search, setSort, goPage, submitReview, deleteReview,
             formatDate, parseTags, sentimentClass }
  }
}
</script>

<style scoped>
h1 { text-align: center; margin-bottom: 2rem; }
.card { background: white; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,.1); padding: 1.2rem; margin-bottom: 1rem; }
.card h3 { margin: 0 0 0.5rem; }
.toolbar { display: flex; gap: 0.5rem; margin-bottom: 1.5rem; flex-wrap: wrap; }
.toolbar input { flex: 1; min-width: 200px; padding: 0.5rem; border: 1px solid #ddd; border-radius: 4px; }
.sorts button { padding: 0.4rem 0.8rem; border: 1px solid #ddd; background: white; cursor: pointer; }
.sorts button.active { background: #0d6efd; color: white; border-color: #0d6efd; }
.author { color: #888; font-size: 0.85rem; }
.stars { color: #f0ad4e; }
.actions { text-align: right; margin-top: 0.5rem; }
.actions button { padding: 0.3rem 0.8rem; border: 1px solid #dc3545; color: #dc3545; background: white; border-radius: 4px; cursor: pointer; }
.pagination { display: flex; justify-content: center; gap: 1rem; align-items: center; margin-top: 2rem; }
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 1rem; }

/* AI 分析 */
.ai-analysis {
  margin-top: 0.8rem;
  padding-top: 0.8rem;
  border-top: 1px dashed #e0e0e0;
}
.ai-summary {
  font-size: 0.85rem;
  color: #666;
  font-style: italic;
  margin: 0 0 0.5rem;
}
.ai-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.4rem;
  align-items: center;
}
.sentiment-badge {
  display: inline-block;
  padding: 0.15rem 0.6rem;
  border-radius: 10px;
  font-size: 0.75rem;
  font-weight: 600;
}
.sentiment-positive { background: #d4edda; color: #155724; }
.sentiment-neutral  { background: #e2e3e5; color: #383d41; }
.sentiment-negative { background: #f8d7da; color: #721c24; }
.tag-chip {
  display: inline-block;
  padding: 0.1rem 0.5rem;
  border-radius: 8px;
  font-size: 0.75rem;
  background: #e8f0fe;
  color: #1967d2;
}
</style>
