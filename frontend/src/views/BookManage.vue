<template>
  <div class="book-manage-container">
    <div class="header">
      <h2>图书管理</h2>
      <el-button type="primary" @click="showAddDialog">添加图书</el-button>
    </div>

    <el-table :data="books" style="width: 100%" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="封面" width="100">
        <template #default="scope">
          <img :src="scope.row.cover" style="width: 50px; height: 75px; object-fit: cover" v-if="scope.row.cover"/>
          <span v-else>无</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="书名" />
      <el-table-column prop="author" label="作者" />
      <el-table-column prop="isbn" label="ISBN" />
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button type="primary" size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="书名">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="form.author" />
        </el-form-item>
        <el-form-item label="ISBN">
          <el-input v-model="form.isbn" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="封面URL">
          <el-input v-model="form.cover" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { bookApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const books = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('添加图书')
const isEdit = ref(false)
const form = reactive({
    id: null,
    title: '',
    author: '',
    isbn: '',
    stock: 0,
    cover: '',
    description: ''
})

const fetchBooks = async () => {
    try {
        books.value = await bookApi.getAllBooks()
    } catch (e) {}
}

const showAddDialog = () => {
    isEdit.value = false
    dialogTitle.value = '添加图书'
    Object.assign(form, { id: null, title: '', author: '', isbn: '', stock: 0, cover: '', description: '' })
    dialogVisible.value = true
}

const showEditDialog = (book) => {
    isEdit.value = true
    dialogTitle.value = '编辑图书'
    Object.assign(form, book)
    dialogVisible.value = true
}

const handleSubmit = async () => {
    if (!form.title || !form.author) {
        ElMessage.warning('请填写书名和作者')
        return
    }
    try {
        if (isEdit.value) {
            await bookApi.updateBook(form.id, form)
            ElMessage.success('更新成功')
        } else {
            await bookApi.addBook(form)
            ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        fetchBooks()
    } catch (e) {}
}

const handleDelete = (book) => {
    ElMessageBox.confirm('确定要删除这本书吗？', '提示', { type: 'warning' })
        .then(async () => {
            try {
                await bookApi.deleteBook(book.id)
                ElMessage.success('删除成功')
                fetchBooks()
            } catch (e) {}
        })
        .catch(() => {})
}

onMounted(() => {
    fetchBooks()
})
</script>

<style scoped>
.book-manage-container {
  padding: 20px;
}
.header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}
</style>
