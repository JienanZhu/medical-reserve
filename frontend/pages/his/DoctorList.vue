<template>
  <view class="page">
    <view class="card list">
      <view class="row" v-for="(doctor, index) in doctors" :key="doctor.id" :class="index % 2 === 1 ? 'alt' : ''">
        <view>
          <text class="name">{{ doctor.name }}</text>
          <text class="text-muted">{{ doctor.title }} · {{ doctor.specialty }}</text>
        </view>
        <button class="btn-primary" @click="goSchedule(doctor.id)">可预约</button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      doctors: [],
      departmentId: null
    }
  },
  onLoad(options) {
    this.departmentId = options?.departmentId || null
    this.fetchDoctors()
  },
  methods: {
    fetchDoctors() {
      const url = this.departmentId ? `/api/doctors?departmentId=${this.departmentId}` : '/api/doctors'
      uni.request({
        url,
        method: 'GET',
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0 && Array.isArray(data.data)) {
            this.doctors = data.data
          } else {
            this.doctors = []
            uni.showToast({ title: '医生数据为空', icon: 'none' })
          }
        },
        fail: () => {
          uni.showToast({ title: '获取医生失败', icon: 'none' })
        }
      })
    },
    goSchedule(id) {
      uni.navigateTo({ url: `/pages/his/Schedule?doctorId=${id}` })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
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
</style>
