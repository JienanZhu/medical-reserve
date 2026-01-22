<template>
  <view class="container">
    <view class="card header">
      <text class="title">智慧医疗预约管理系统</text>
      <text class="subtitle">登录 / 注册 / 忘记密码</text>
    </view>

    <view class="card form">
      <view class="tabs">
        <text :class="['tab', mode === 'login' ? 'active' : '']" @click="mode='login'">登录</text>
        <text :class="['tab', mode === 'register' ? 'active' : '']" @click="mode='register'">注册</text>
        <text :class="['tab', mode === 'forgot' ? 'active' : '']" @click="mode='forgot'">忘记密码</text>
      </view>

      <view class="user-type" v-if="mode === 'login'">
        <view 
          :class="['type-item', userType === 'patient' ? 'active' : '']" 
          @click="userType = 'patient'"
        >
          患者
        </view>
        <view 
          :class="['type-item', userType === 'doctor' ? 'active' : '']" 
          @click="userType = 'doctor'"
        >
          医生
        </view>
      </view>

      <view class="field">
        <text class="label">手机号 / 用户名</text>
        <input class="input" v-model="form.account" placeholder="请输入手机号或用户名" />
      </view>

      <view class="field" v-if="mode !== 'forgot'">
        <text class="label">密码</text>
        <input class="input" v-model="form.password" password placeholder="请输入密码" />
      </view>

      <view class="field" v-if="mode === 'register'">
        <text class="label">邮箱</text>
        <input class="input" v-model="form.email" placeholder="可选" />
      </view>

      <view class="field" v-if="mode === 'forgot'">
        <text class="label">新密码</text>
        <input class="input" v-model="form.newPassword" password placeholder="请输入新密码" />
      </view>

      <view class="hint" v-if="errorMsg">
        <text class="error">⚠ {{ errorMsg }}</text>
      </view>

      <button class="btn-primary" :disabled="loading" @click="submit">
        {{ loading ? '处理中...' : submitText }}
      </button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      mode: 'login',
      userType: 'patient',
      loading: false,
      errorMsg: '',
      form: {
        account: '',
        password: '',
        email: '',
        newPassword: ''
      }
    }
  },
  computed: {
    submitText() {
      return this.mode === 'login' ? '登录' : this.mode === 'register' ? '注册' : '重置密码'
    }
  },
  methods: {
    submit() {
      this.errorMsg = ''
      if (!this.form.account) {
        this.errorMsg = '请输入账号或手机号'
        return
      }
      if (this.mode !== 'forgot' && !this.form.password) {
        this.errorMsg = '请输入密码'
        return
      }
      if (this.mode === 'register') {
        const phonePattern = /^1\d{10}$/
        if (!phonePattern.test(this.form.account)) {
          this.errorMsg = '请输入11位手机号作为账号'
          return
        }
      }
      if (this.mode === 'forgot' && !this.form.newPassword) {
        this.errorMsg = '请输入新密码'
        return
      }
      this.loading = true
      const url = this.mode === 'login'
        ? '/api/auth/login'
        : this.mode === 'register'
          ? '/api/auth/register'
          : '/api/auth/forgot-password'

      const payload = (() => {
        if (this.mode === 'login') {
          return { account: this.form.account, password: this.form.password }
        }
        if (this.mode === 'register') {
          return {
            username: this.form.account,
            phone: this.form.account,
            email: this.form.email,
            password: this.form.password
          }
        }
        return { phone: this.form.account, newPassword: this.form.newPassword }
      })()

      uni.request({
        url,
        method: 'POST',
        data: payload,
        success: (res) => {
          const data = res.data
          if (!data || Number(data.code) !== 0) {
            uni.showToast({ title: data?.message || '操作失败', icon: 'none' })
            return
          }

          if (this.mode === 'login') {
            const user = data.data || {}
            const userInfo = {
              id: user.id,
              username: user.username,
              phone: user.phone,
              email: user.email,
              role: user.role || 'PATIENT',
              doctorId: user.doctorId
            }
            uni.setStorageSync('tokenInfo', 'login-ok')
            uni.setStorageSync('userInfo', userInfo)
            uni.showToast({ title: '登录成功', icon: 'success', duration: 600 })
            setTimeout(() => {
              uni.reLaunch({ url: '/pages/tabbar/HomePage' })
            }, 400)
          } else if (this.mode === 'register') {
            uni.showToast({ title: '注册成功，请登录', icon: 'success' })
            this.mode = 'login'
          } else {
            uni.showToast({ title: '重置成功', icon: 'success' })
            this.mode = 'login'
          }
        },
        fail: () => uni.showToast({ title: '网络异常', icon: 'none' }),
        complete: () => (this.loading = false)
      })
    }
  }
}
</script>

<style scoped>
.container {
  padding: 20px;
}
.header {
  padding: 20px;
  margin-bottom: 16px;
}
.title {
  font-size: 20px;
  font-weight: 600;
}
.subtitle {
  font-size: 12px;
  color: #8a8a8a;
}
.form {
  padding: 20px;
}
.tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.tab {
  font-size: 14px;
  padding-bottom: 6px;
  color: #8a8a8a;
}
.tab.active {
  color: #2F7EF7;
  border-bottom: 2px solid #2F7EF7;
}
.user-type {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.type-item {
  flex: 1;
  padding: 8px;
  text-align: center;
  background: #F5F5F5;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
}
.type-item.active {
  background: #E6F4FF;
  color: #2F7EF7;
  font-weight: 600;
}
.field {
  margin-bottom: 14px;
}
.label {
  display: block;
  font-size: 12px;
  color: #6c6c6c;
  margin-bottom: 6px;
}
.hint {
  margin-bottom: 12px;
}
.error {
  color: #D4380D;
  font-size: 12px;
}
button[disabled] {
  opacity: 0.6;
}
</style>
