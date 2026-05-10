<template>
  <div class="user-manage-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="title">用户管理</span>
            <el-tag type="info" size="small" style="margin-left: 10px">共 {{ users.length }} 位用户</el-tag>
          </div>
          <el-button type="primary" icon="Plus" @click="showAddDialog = true">添加用户</el-button>
        </div>
      </template>
      
      <el-table 
        :data="users" 
        style="width: 100%" 
        v-loading="loading"
        stripe
        border
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="role" label="角色" width="100" align="center">
            <template #default="scope">
                <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'primary'" effect="light">
                  {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                </el-tag>
            </template>
        </el-table-column>
        <el-table-column prop="enabled" label="状态" width="100" align="center">
            <template #default="scope">
                <el-switch
                  v-model="scope.row.enabled"
                  :active-value="true"
                  :inactive-value="false"
                  active-color="#13ce66"
                  inactive-color="#ff4949"
                  @change="handleToggleStatus(scope.row)"
                />
            </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" min-width="180" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="handleResetPassword(scope.row)">重置密码</el-button>
          </template>
        </el-table-column>
        
        <template #empty>
          <el-empty description="暂无用户数据" />
        </template>
      </el-table>
    </el-card>

    <!-- Add User Dialog -->
    <el-dialog v-model="showAddDialog" title="添加用户" width="400px" destroy-on-close>
      <el-form :model="addForm" label-width="80px" :rules="rules" ref="addFormRef">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="初始密码" prop="password">
          <el-input v-model="addForm.password" placeholder="请输入初始密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="addForm.nickname" placeholder="请输入昵称"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddDialog = false">取消</el-button>
          <el-button type="primary" @click="addUser" :loading="actionLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Edit User Dialog -->
    <el-dialog v-model="showEditDialog" title="编辑用户" width="400px" destroy-on-close>
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="角色">
           <el-select v-model="editForm.role" placeholder="请选择角色">
             <el-option label="普通用户" value="USER" />
             <el-option label="管理员" value="ADMIN" />
           </el-select>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="updateUser" :loading="actionLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const users = ref([])
const loading = ref(false)
const actionLoading = ref(false)
const showAddDialog = ref(false)
const showEditDialog = ref(false)
const addFormRef = ref(null)

const addForm = reactive({
    username: '',
    password: '',
    nickname: ''
})

const editForm = reactive({
    id: null,
    nickname: '',
    phone: '',
    email: '',
    role: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入初始密码', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

onMounted(() => {
    fetchUsers()
})

const fetchUsers = async () => {
    loading.value = true
    try {
        const data = await api.get('/admin/users')
        users.value = data || []
    } catch (e) {
        console.error(e)
        ElMessage.error('获取用户列表失败，请重试')
    } finally {
        loading.value = false
    }
}

const addUser = async () => {
    if (!addFormRef.value) return
    await addFormRef.value.validate(async (valid) => {
      if (valid) {
        actionLoading.value = true
        try {
            await api.post('/admin/users', { ...addForm, confirmPassword: addForm.password })
            ElMessage.success('用户添加成功')
            showAddDialog.value = false
            addForm.username = ''
            addForm.password = ''
            addForm.nickname = ''
            fetchUsers()
        } catch (e) {
            ElMessage.error(e.response?.data?.message || '添加失败')
        } finally {
            actionLoading.value = false
        }
      }
    })
}

const handleEdit = (row) => {
    editForm.id = row.id
    editForm.nickname = row.nickname
    editForm.phone = row.phone
    editForm.email = row.email
    editForm.role = row.role
    showEditDialog.value = true
}

const updateUser = async () => {
    actionLoading.value = true
    try {
        await api.put(`/admin/users/${editForm.id}`, editForm)
        ElMessage.success('用户更新成功')
        showEditDialog.value = false
        fetchUsers()
    } catch (e) {
        ElMessage.error('更新失败')
    } finally {
        actionLoading.value = false
    }
}

const handleResetPassword = (row) => {
    ElMessageBox.confirm(
        `确定重置用户 ${row.username} 的密码为 123456 吗?`,
        '警告',
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
        }
    ).then(async () => {
        try {
            await api.put(`/admin/users/${row.id}/password-reset`)
            ElMessage.success('密码重置成功')
        } catch (e) {
            ElMessage.error('重置失败')
        }
    })
}

const handleToggleStatus = async (row) => {
    // 乐观更新
    try {
        await api.put(`/admin/users/${row.id}/status`)
        ElMessage.success('状态更新成功')
    } catch (e) {
        row.enabled = !row.enabled // Revert
        ElMessage.error('操作失败')
    }
}
</script>

<style scoped>
.user-manage-container {
  /* padding: 20px; handled by main */
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-left {
  display: flex;
  align-items: center;
}
.title {
  font-size: 16px;
  font-weight: bold;
}
</style>
