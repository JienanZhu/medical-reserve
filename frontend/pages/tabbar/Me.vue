<template>
  <view class="page">
    <view class="card profile">
      <view class="avatar">{{ isDoctor ? '👨‍⚕️' : '👤' }}</view>
      <view>
        <text class="name">{{ username }}</text>
        <text class="text-muted">{{ isDoctor ? '医生账号' : '患者账号' }}</text>
      </view>
    </view>

    <view class="card menu">
      <!-- 患者菜单 -->
      <template v-if="!isDoctor">
        <view class="menu-item" @click="go('/pages/record/RecordList')">
          <text>就诊记录</text>
          <text class="arrow">›</text>
        </view>
        <view class="menu-item" @click="go('/pages/patient/PatientList')">
          <text>就诊人管理</text>
          <text class="arrow">›</text>
        </view>
      </template>

      <!-- 医生菜单 -->
      <template v-if="isDoctor">
        <view class="menu-item" @click="go('/pages/doctor/ScheduleManage')">
          <text>📅 排班管理</text>
          <text class="arrow">›</text>
        </view>
      </template>

      <view class="menu-item">
        <text>系统设置</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item" @click="logout">
        <text style="color: #FF4D4F">退出登录</text>
        <text class="arrow">›</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      username: '游客',
      isDoctor: false
    }
  },
  onShow() {
    this.loadUserInfo()
  },
  methods: {
    loadUserInfo() {
      const userInfo = uni.getStorageSync('userInfo')
      if (userInfo) {
        this.username = userInfo.username || '用户'
        this.isDoctor = userInfo.role === 'DOCTOR'
      }
    },
    go(path) {
      uni.navigateTo({ url: path })
    },
    logout() {
      uni.showModal({
        title: '确认退出',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            uni.removeStorageSync('token')
            uni.removeStorageSync('userInfo')
            uni.reLaunch({ url: '/pages/login/Login' })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
}
.profile {
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.avatar {
  width: 48px;
  height: 48px;
  border-radius: 24px;
  background: #F0F9FF;
  display: flex;
  align-items: center;
  justify-content: center;
}
.name {
  font-size: 18px;
  font-weight: 600;
  display: block;
  margin-bottom: 4px;
}
.menu {
  padding: 6px 16px;
}
.menu-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #F2F4F7;
  font-size: 14px;
}
.arrow {
  color: #8a8a8a;
}
</style>
