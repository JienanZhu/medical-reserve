<template>
  <view class="page">
    <view class="card section">
      <text class="title">预约挂号</text>
      <text class="text-muted">请选择就诊日期与时间段</text>
    </view>

    <view class="card section">
      <view class="slot" v-for="slot in slots" :key="slot.id" :class="slot.id === selected ? 'active' : ''" @click="selected = slot.id">
        <view>
          <text class="name">{{ slot.date }} {{ slot.time }}</text>
          <text class="text-muted">剩余号源：{{ slot.remaining }}</text>
        </view>
        <text class="badge-success" v-if="slot.remaining > 0">可预约</text>
        <text class="badge-warning" v-else>已约满</text>
      </view>
    </view>

    <button class="btn-primary" :disabled="!selected" @click="submit">确认挂号</button>
  </view>
</template>

<script>
export default {
  data() {
    return {
      selected: null,
      doctorId: null,
      departmentId: null,
      slots: []
    }
  },
  onLoad(options) {
    this.doctorId = options?.doctorId || null
    this.departmentId = options?.departmentId || null
    this.fetchSchedules()
  },
  methods: {
    fetchSchedules() {
      if (!this.doctorId) return
      uni.request({
        url: `/api/doctors/schedules?doctorId=${this.doctorId}`,
        method: 'GET',
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0 && Array.isArray(data.data)) {
            this.slots = data.data.map(s => ({
              id: s.id,
              date: s.date,
              time: s.timeSlot,
              remaining: s.remaining
            }))
          } else {
            this.slots = []
          }
        },
        fail: () => {
          uni.showToast({ title: '获取排班失败', icon: 'none' })
        }
      })
    },
    submit() {
      const record = this.slots.find(s => s.id === this.selected)
      if (!record) {
        uni.showToast({ title: '请选择时间段', icon: 'none' })
        return
      }

      const payload = {
        patientId: 1001,
        departmentId: this.departmentId || 1,
        doctorId: Number(this.doctorId),
        scheduleId: record.id,
        visitDate: record.date,
        timeSlot: record.time,
        status: 'BOOKED',
        fee: 3000
      }

      uni.request({
        url: '/api/appointments',
        method: 'POST',
        data: payload,
        success: (res) => {
          if (res.data && Number(res.data.code) === 0) {
            uni.showToast({ title: '挂号成功', icon: 'success', duration: 800 })
            setTimeout(() => {
              uni.redirectTo({ url: '/pages/record/RecordList' })
            }, 500)
          } else {
            uni.showToast({ title: '挂号失败', icon: 'none' })
          }
        },
        fail: () => uni.showToast({ title: '挂号失败', icon: 'none' })
      })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
}
.section {
  padding: 16px;
  margin-bottom: 16px;
}
.title {
  font-size: 18px;
  font-weight: 600;
}
.slot {
  padding: 12px;
  border-radius: 8px;
  background: #F7FBFF;
  margin-bottom: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.slot.active {
  border: 1px solid #2F7EF7;
}
.name {
  font-size: 14px;
  font-weight: 600;
}
button[disabled] {
  opacity: 0.6;
}
</style>
