<template>
  <view class="page">
    <view class="card header">
      <text class="title">就诊人列表</text>
      <button class="btn-primary" @click="goEdit()">新增就诊人</button>
    </view>

    <view class="card list">
      <view class="row" v-for="(item, index) in patients" :key="item.id" :class="index % 2 === 1 ? 'alt' : ''">
        <view>
          <text class="name">{{ item.name }}</text>
          <text class="text-muted">{{ item.relationship }} · {{ item.phone }}</text>
        </view>
        <button class="btn-text" @click="goEdit(item.id)">编辑</button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      patients: []
    }
  },
  onShow() {
    this.fetchPatients()
  },
  methods: {
    fetchPatients() {
      uni.request({
        url: '/api/patients?userId=101',
        method: 'GET',
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0 && Array.isArray(data.data)) {
            this.patients = data.data
          } else {
            this.patients = []
          }
        },
        fail: () => {
          this.patients = []
          uni.showToast({ title: '获取就诊人失败', icon: 'none' })
        }
      })
    },
    goEdit(id) {
      const url = id ? `/pages/patient/PatientEdit?id=${id}` : '/pages/patient/PatientEdit'
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
}
.header {
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.title {
  font-size: 18px;
  font-weight: 600;
}
.list {
  padding: 0;
}
.row {
  padding: 14px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.row.alt {
  background: #F8F9FA;
}
.name {
  display: block;
  font-size: 14px;
  font-weight: 600;
}
.btn-text {
  background: transparent;
  color: #2F7EF7;
  font-size: 12px;
}
</style>
