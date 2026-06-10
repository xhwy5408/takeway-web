<template>
  <div id="app">
    <nav class="navbar">
      <router-link to="/" class="brand">外卖点评</router-link>
      <div>
        <template v-if="!user.authenticated">
          <router-link to="/login" class="btn">登录</router-link>
          <router-link to="/register" class="btn btn-primary">注册</router-link>
        </template>
        <template v-else>
          <span>欢迎，{{ user.username }}</span>
          <button @click="logout" class="btn btn-danger">退出</button>
        </template>
      </div>
    </nav>
    <router-view :user="user" @login-success="fetchUser" />
  </div>
</template>

<script>
import { reactive, onMounted } from 'vue'
import { userApi, authApi } from './api'

export default {
  name: 'App',
  setup() {
    const user = reactive({ authenticated: false, username: '', id: null, role: '' })

    const fetchUser = async () => {
      try {
        const res = await userApi.getCurrent()
        Object.assign(user, res.data)
      } catch {
        user.authenticated = false
      }
    }

    const logout = async () => {
      await authApi.logout()
      user.authenticated = false
      window.location.href = '/'
    }

    onMounted(fetchUser)

    return { user, fetchUser, logout }
  }
}
</script>

<style>
body { font-family: 'Segoe UI', sans-serif; margin: 0; background: #f8f9fa; }
.navbar { display: flex; justify-content: space-between; align-items: center;
  padding: 0.8rem 2rem; background: white; box-shadow: 0 1px 3px rgba(0,0,0,.1); }
.brand { font-weight: bold; font-size: 1.2rem; color: #333; text-decoration: none; }
.btn { padding: 0.4rem 1rem; border: 1px solid #ddd; border-radius: 4px;
  cursor: pointer; text-decoration: none; color: #333; background: white; margin-left: 0.5rem; }
.btn-primary { background: #0d6efd; color: white; border-color: #0d6efd; }
.btn-danger { background: #dc3545; color: white; border-color: #dc3545; }
.container { max-width: 900px; margin: 2rem auto; padding: 0 1rem; }
</style>
