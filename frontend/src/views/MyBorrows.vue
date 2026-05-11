<template>
  <div class="my-borrows-container">
    <h2>我的借阅</h2>
    <el-table :data="borrowList" style="width: 100%" stripe>
      <el-table-column prop="book.title" label="图书名称" />
      <el-table-column prop="book.author" label="作者" />
      <el-table-column prop="borrowDate" label="借阅时间" />
      <el-table-column prop="returnDate" label="归还时间">
        <template #default="scope">
          {{ scope.row.returnDate || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'BORROWED' ? 'warning' : 'success'">
            {{ scope.row.status === 'BORROWED' ? '借阅中' : '已归还' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button 
            type="primary" 
            size="small" 
            v-if="scope.row.status === 'BORROWED'"
            :loading="returningIds.has(scope.row.id)"
            :disabled="returningIds.has(scope.row.id)"
            @click="handleReturn(scope.row)"
          >归还</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { borrowApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const borrowList = ref([])
const returningIds = ref(new Set())

const fetchBorrows = async () => {
    try {
        borrowList.value = await borrowApi.getMyBorrows()
    } catch (e) {
        // error
    }
}

const handleReturn = (record) => {
    if (returningIds.value.has(record.id)) {
        return
    }
    
    ElMessageBox.confirm(
        `确定要归还《${record.book.title}》吗？`,
        '提示',
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'info',
        }
    )
    .then(async () => {
        returningIds.value.add(record.id)
        try {
            await borrowApi.returnBook(record.id)
            ElMessage.success('归还成功')
            fetchBorrows()
        } catch (e) {
            fetchBorrows()
        } finally {
            returningIds.value.delete(record.id)
        }
    })
    .catch(() => {})
}

onMounted(() => {
    fetchBorrows()
})
</script>

<style scoped>
.my-borrows-container {
  padding: 20px;
}
</style>
