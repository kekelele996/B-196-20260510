import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
    baseURL: '/api',
    timeout: 5000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// Interceptor
api.interceptors.response.use(
    response => {
        const res = response.data
        if (res.code === 200) {
            return res.data
        } else {
            ElMessage.error(res.message || 'Error')
            return Promise.reject(new Error(res.message || 'Error'))
        }
    },
    error => {
        ElMessage.error(error.message || 'Network Error')
        return Promise.reject(error)
    }
)

export default api

export const userApi = {
    login: (data) => api.post('/auth/login', data),
    register: (data) => api.post('/auth/register', data),
    logout: () => api.post('/auth/logout'),
    getProfile: () => api.get('/users/profile'),
    updateProfile: (data) => api.put('/users/profile', data),
    updatePassword: (data) => api.put('/users/password', data),
    
    // Admin
    getAllUsers: () => api.get('/admin/users'),
    addUser: (data) => api.post('/admin/users', data),
    updateUser: (id, data) => api.put(`/admin/users/${id}`, data),
    resetPassword: (id) => api.post(`/admin/users/${id}/reset-password`),
    toggleStatus: (id) => api.post(`/admin/users/${id}/toggle-status`)
}

export const bookApi = {
    getAllBooks: () => api.get('/books'),
    getBook: (id) => api.get(`/books/${id}`),
    addBook: (data) => api.post('/books', data),
    updateBook: (id, data) => api.put(`/books/${id}`, data),
    deleteBook: (id) => api.delete(`/books/${id}`)
}

export const borrowApi = {
    borrowBook: (bookId) => api.post(`/borrow/${bookId}`),
    returnBook: (borrowId) => api.post(`/borrow/return/${borrowId}`),
    getMyBorrows: () => api.get('/borrow/my')
}
