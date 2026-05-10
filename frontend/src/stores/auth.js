import { defineStore } from 'pinia'
import api from '../api'

export const useAuthStore = defineStore('auth', {
    state: () => ({
        user: null
    }),
    actions: {
        async login(form) {
            const user = await api.post('/auth/login', form)
            this.user = user
            return user
        },
        async register(form) {
            const user = await api.post('/auth/register', form)
            // this.user = user // Optional: auto login after register
            return user
        },
        async logout() {
            await api.post('/auth/logout')
            this.user = null
        },
        async fetchUser() {
            try {
                const user = await api.get('/auth/current')
                this.user = user
            } catch (e) {
                this.user = null
            }
        }
    }
})
