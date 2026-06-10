<template>
  <div class="container" style="max-width: 400px; margin-top: 100px;">
    <div class="card">
      <h2>登录</h2>
      <div v-if="error" class="alert alert-danger">{{ error }}</div>
      <form @submit.prevent="login">
        <div class="field">
          <label>用户名</label>
          <input v-model="username" required />
        </div>
        <div class="field">
          <label>密码</label>
          <input v-model="password" type="password" required />
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%;">登录</button>
      </form>
      <p style="text-align:center; margin-top:1rem;">
        没有账号？<router-link to="/register">立即注册</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { authApi } from '../api'

export default {
  setup(props, { emit }) {
    const username = ref('')
    const password = ref('')
    const error = ref('')

    const login = async () => {
      try {
        await authApi.login(username.value, password.value)
        emit('login-success')
        window.location.href = '/'
      } catch {
        error.value = '用户名或密码不正确'
      }
    }

    return { username, password, error, login }
  }
}
</script>

<style scoped>
.card { background: white; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,.1); padding: 2rem; }
.field { margin-bottom: 1rem; }
.field label { display: block; margin-bottom: 0.3rem; font-size: 0.9rem; color: #555; }
.field input { width: 100%; padding: 0.5rem; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }
.alert { background: #f8d7da; color: #721c24; padding: 0.5rem 1rem; border-radius: 4px; margin-bottom: 1rem; }
.btn-primary { padding: 0.6rem; border: none; cursor: pointer; }
</style>
