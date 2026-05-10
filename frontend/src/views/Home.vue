<template>
  <div class="home-container">
    <div class="header-actions">
      <h2>图书大厅</h2>
      <el-input
        v-model="searchQuery"
        placeholder="搜索图书..."
        prefix-icon="Search"
        style="width: 300px"
        clearable
      />
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="book in filteredBooks" :key="book.id" class="book-col">
        <el-card :body-style="{ padding: '0px' }" class="book-card" shadow="hover">
          <div class="book-cover">
            <el-icon :size="60" color="#909399" v-if="!book.cover"><Reading /></el-icon>
            <img v-else :src="book.cover" class="image" />
          </div>
          <div style="padding: 14px">
            <div class="book-title" :title="book.title">{{ book.title }}</div>
            <div class="book-author">{{ book.author }}</div>
            <div class="book-info">
              <span>ISBN: {{ book.isbn }}</span>
              <span>库存: {{ book.stock }}</span>
            </div>
            <div class="bottom">
              <el-button 
                type="primary" 
                size="small" 
                :disabled="book.stock <= 0 || borrowingId === book.id"
                :loading="borrowingId === book.id"
                @click="handleBorrow(book)"
              >
                {{ borrowingId === book.id ? '借阅中...' : (book.stock > 0 ? '借阅' : '暂无库存') }}
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { bookApi, borrowApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Reading } from '@element-plus/icons-vue'

const books = ref([])
const searchQuery = ref('')
const borrowingId = ref(null)

const filteredBooks = computed(() => {
    if (!searchQuery.value) return books.value
    const query = searchQuery.value.toLowerCase()
    return books.value.filter(book => 
        book.title.toLowerCase().includes(query) || 
        book.author.toLowerCase().includes(query) ||
        book.isbn.includes(query)
    )
})

const fetchBooks = async () => {
    try {
        books.value = await bookApi.getAllBooks()
    } catch (e) {
        // error
    }
}

const handleBorrow = (book) => {
    if (borrowingId.value) return
    
    ElMessageBox.confirm(
        `确定要借阅《${book.title}》吗？`,
        '提示',
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'info',
        }
    )
    .then(async () => {
        borrowingId.value = book.id
        try {
            await borrowApi.borrowBook(book.id)
            ElMessage.success('借阅成功')
        } catch (e) {
            // error
        } finally {
            await fetchBooks() // Refresh stock regardless of success or failure
            borrowingId.value = null
        }
    })
    .catch(() => {})
}

onMounted(() => {
    fetchBooks()
})
</script>

<style scoped>
.home-container {
  padding: 20px;
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.book-col {
  margin-bottom: 20px;
}

.book-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.book-cover {
  height: 200px;
  background-color: #f5f7fa;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.book-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.book-author {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.book-info {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
  margin-bottom: 10px;
}

.bottom {
  display: flex;
  justify-content: flex-end;
  margin-top: auto;
}
</style>
