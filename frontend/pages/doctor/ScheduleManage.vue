<template>
  <view class="page">
    <view class="header">
      <text class="title">医生排班管理</text>
      <button class="add-btn" @click="showAddDialog = true">+ 新增排班</button>
    </view>

    <view class="card schedule-list">
      <view class="schedule-item" v-for="schedule in schedules" :key="schedule.id">
        <view class="schedule-info">
          <text class="date">📅 {{ schedule.date }}</text>
          <text class="time">⏰ {{ schedule.timeSlot }}</text>
          <text class="quota">👥 配额: {{ schedule.quota }} / 剩余: {{ schedule.remaining }}</text>
        </view>
        <view class="actions">
          <button class="btn-edit" @click="editSchedule(schedule)">编辑</button>
          <button class="btn-delete" @click="deleteSchedule(schedule.id)">删除</button>
        </view>
      </view>
      <view v-if="schedules.length === 0" class="empty">暂无排班记录</view>
    </view>

    <!-- 添加/编辑对话框 -->
    <view v-if="showAddDialog || editingSchedule" class="dialog-mask" @click="closeDialog">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text class="dialog-title">{{ editingSchedule ? '编辑排班' : '新增排班' }}</text>
          <text class="close-btn" @click="closeDialog">✕</text>
        </view>
        <view class="dialog-body">
          <view class="form-item">
            <text class="label">日期</text>
            <picker mode="date" :value="formData.date" @change="onDateChange" :start="minDate">
              <view class="picker date-picker">
                <text v-if="formData.date">{{ formData.date }}</text>
                <text v-else class="placeholder">请选择日期</text>
                <text class="picker-icon">📅</text>
              </view>
            </picker>
          </view>
          <view class="form-item">
            <text class="label">时间段</text>
            <picker mode="selector" :range="timeSlots" @change="onTimeSlotChange">
              <view class="picker time-picker">
                <text v-if="formData.timeSlot">{{ formData.timeSlot }}</text>
                <text v-else class="placeholder">请选择时间段</text>
                <text class="picker-icon">⏰</text>
              </view>
            </picker>
          </view>
          <view class="form-item">
            <text class="label">配额</text>
            <input class="input" type="number" v-model.number="formData.quota" placeholder="请输入配额" />
          </view>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="closeDialog">取消</button>
          <button class="btn-confirm" @click="submitSchedule">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      doctorId: null,
      schedules: [],
      showAddDialog: false,
      editingSchedule: null,
      formData: {
        date: '',
        timeSlot: '',
        quota: 10
      },
      timeSlots: ['上午 09:00-11:30', '下午 14:00-16:30', '晚上 18:00-20:00'],
      minDate: ''
    }
  },
  computed: {
    formattedDate() {
      return this.formData.date || '请选择日期'
    }
  },
  onLoad() {
    // 设置最小日期为今天
    this.minDate = this.getMinDate()
    
    // 从登录信息获取医生ID
    const userInfo = uni.getStorageSync('userInfo')
    if (userInfo && userInfo.doctorId) {
      this.doctorId = userInfo.doctorId
      this.fetchSchedules()
    } else {
      uni.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => {
        uni.redirectTo({ url: '/pages/login/Login' })
      }, 1500)
    }
  },
  methods: {
    getMinDate() {
      const today = new Date()
      const year = today.getFullYear()
      const month = String(today.getMonth() + 1).padStart(2, '0')
      const day = String(today.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    fetchSchedules() {
      uni.request({
        url: `/api/doctors/schedules?doctorId=${this.doctorId}`,
        method: 'GET',
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0 && Array.isArray(data.data)) {
            this.schedules = data.data
          } else {
            this.schedules = []
          }
        },
        fail: () => {
          uni.showToast({ title: '获取排班失败', icon: 'none' })
        }
      })
    },
    onDateChange(e) {
      this.formData.date = e.detail.value
    },
    onTimeSlotChange(e) {
      this.formData.timeSlot = this.timeSlots[e.detail.value]
    },
    editSchedule(schedule) {
      this.editingSchedule = schedule
      this.formData = {
        date: schedule.date,
        timeSlot: schedule.timeSlot,
        quota: schedule.quota
      }
    },
    submitSchedule() {
      if (!this.formData.date || !this.formData.timeSlot || !this.formData.quota) {
        uni.showToast({ title: '请填写完整信息', icon: 'none' })
        return
      }

      const isEdit = !!this.editingSchedule
      const url = isEdit 
        ? `/api/doctors/schedules/${this.editingSchedule.id}`
        : '/api/doctors/schedules'
      const method = isEdit ? 'PUT' : 'POST'

      uni.request({
        url,
        method,
        data: {
          doctorId: this.doctorId,
          date: this.formData.date,
          timeSlot: this.formData.timeSlot,
          quota: this.formData.quota
        },
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0) {
            uni.showToast({ title: isEdit ? '修改成功' : '添加成功', icon: 'success' })
            this.closeDialog()
            this.fetchSchedules()
          } else {
            uni.showToast({ title: data.message || '操作失败', icon: 'none' })
          }
        },
        fail: () => {
          uni.showToast({ title: '请求失败', icon: 'none' })
        }
      })
    },
    deleteSchedule(id) {
      uni.showModal({
        title: '确认删除',
        content: '确定要删除这条排班记录吗？',
        success: (res) => {
          if (res.confirm) {
            uni.request({
              url: `/api/doctors/schedules/${id}`,
              method: 'DELETE',
              success: (res) => {
                const data = res.data
                if (data && Number(data.code) === 0) {
                  uni.showToast({ title: '删除成功', icon: 'success' })
                  this.fetchSchedules()
                } else {
                  uni.showToast({ title: '删除失败', icon: 'none' })
                }
              },
              fail: () => {
                uni.showToast({ title: '请求失败', icon: 'none' })
              }
            })
          }
        }
      })
    },
    closeDialog() {
      this.showAddDialog = false
      this.editingSchedule = null
      this.formData = { date: '', timeSlot: '', quota: 10 }
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
  background: #F5F5F5;
  min-height: 100vh;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.title {
  font-size: 20px;
  font-weight: 600;
}
.add-btn {
  padding: 8px 16px;
  background: #2F7EF7;
  color: #fff;
  border-radius: 20px;
  font-size: 14px;
  border: none;
}
.schedule-list {
  padding: 0;
}
.schedule-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}
.schedule-item:last-child {
  border-bottom: none;
}
.schedule-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.date, .time, .quota {
  font-size: 14px;
}
.date {
  font-weight: 600;
}
.actions {
  display: flex;
  gap: 8px;
}
.btn-edit, .btn-delete {
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 4px;
  border: none;
}
.btn-edit {
  background: #E6F4FF;
  color: #2F7EF7;
}
.btn-delete {
  background: #FFF1F0;
  color: #FF4D4F;
}
.empty {
  text-align: center;
  padding: 40px;
  color: #999;
}
.dialog-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}
.dialog {
  width: 80%;
  max-width: 400px;
  background: #fff;
  border-radius: 12px;
  overflow: visible;
  z-index: 1000;
  position: relative;
}
.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}
.dialog-title {
  font-size: 16px;
  font-weight: 600;
}
.close-btn {
  font-size: 20px;
  color: #999;
  cursor: pointer;
}
.dialog-body {
  padding: 16px;
}
.form-item {
  margin-bottom: 16px;
}
.label {
  display: block;
  font-size: 14px;
  margin-bottom: 8px;
  color: #666;
}
.input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}
.picker {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background: #f5f5f5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  box-sizing: border-box;
}
.picker .placeholder {
  color: #999;
}
.picker-icon {
  font-size: 16px;
}
.date-picker, .time-picker {
  transition: background-color 0.2s;
}
.date-picker:active, .time-picker:active {
  background: #ebebeb;
}
.dialog-footer {
  display: flex;
  gap: 12px;
  padding: 16px;
  border-top: 1px solid #f0f0f0;
}
.btn-cancel, .btn-confirm {
  flex: 1;
  padding: 10px;
  border-radius: 4px;
  font-size: 14px;
  border: none;
}
.btn-cancel {
  background: #f5f5f5;
  color: #666;
}
.btn-confirm {
  background: #2F7EF7;
  color: #fff;
}
</style>
