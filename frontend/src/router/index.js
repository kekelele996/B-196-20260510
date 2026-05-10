import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Layout from '../views/Layout.vue'
import Home from '../views/Home.vue'
import Profile from '../views/Profile.vue'
import UserManage from '../views/UserManage.vue'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: Login
    },
    {
        path: '/register',
        name: 'Register',
        component: Register
    },
    {
        path: '/',
        component: Layout,
        children: [
            {
                path: '',
                name: 'Home',
                component: Home
            },
            {
                path: 'profile',
                name: 'Profile',
                component: Profile
            },
            {
                path: 'admin/users',
                name: 'UserManage',
                component: UserManage,
                meta: { requiresAdmin: true }
            },
            {
                path: 'books',
                name: 'BookManage',
                component: () => import('../views/BookManage.vue')
            },
            {
                path: 'my-borrows',
                name: 'MyBorrows',
                component: () => import('../views/MyBorrows.vue')
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach(async (to, from, next) => {
    const authStore = useAuthStore()
    
    // Attempt to fetch user if not present (page refresh)
    if (!authStore.user && to.path !== '/login' && to.path !== '/register') {
        try {
            await authStore.fetchUser()
        } catch (e) {
            // ignore
        }
    }

    if (to.path !== '/login' && to.path !== '/register' && !authStore.user) {
        next('/login')
    } else if (to.meta.requiresAdmin && authStore.user?.role !== 'ADMIN') {
        next('/')
    } else {
        next()
    }
})

export default router
