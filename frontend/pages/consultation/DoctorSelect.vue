<template>
  <view class="page">
    <view class="card section">
      <text class="title">选择科室</text>
      <view class="dept-list">
        <view 
          class="dept-item" 
          v-for="dept in departments" 
          :key="dept.id"
          :class="selectedDept === dept.id ? 'active' : ''"
          @click="selectDept(dept.id)"
        >
          {{ dept.name }}
        </view>
      </view>
    </view>

    <view class="card section" v-if="selectedDept">
      <text class="title">选择医生</text>
      <view class="doctor-list">
        <view 
          class="doctor-card" 
          v-for="doctor in filteredDoctors" 
          :key="doctor.id"
          @click="selectDoctor(doctor)"
        >
          <view class="doctor-avatar">👨‍⚕️</view>
          <view class="doctor-info">
            <text class="doctor-name">{{ doctor.name }}</text>
            <text class="doctor-title">{{ doctor.title }}</text>
            <text class="doctor-status">
              <text :class="doctor.online ? 'status-online' : 'status-offline'">●</text>
              {{ doctor.online ? '在线' : '离线' }}
            </text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      selectedDept: null,
      departments: [
        { id: 1, name: '内科' },
        { id: 2, name: '外科' },
        { id: 3, name: '儿科' },
        { id: 4, name: '妇产科' },
        { id: 5, name: '骨科' }
      ],
      doctors: [
        { id: 11, name: '王晨', title: '主任医师', deptId: 1, online: true },
        { id: 12, name: '李明', title: '副主任医师', deptId: 1, online: false },
        { id: 13, name: '张芳', title: '主治医师', deptId: 1, online: true },
        { id: 21, name: '陈锋', title: '主任医师', deptId: 2, online: true },
        { id: 22, name: '刘洋', title: '副主任医师', deptId: 2, online: true },
        { id: 31, name: '刘彤', title: '主任医师', deptId: 3, online: false },
        { id: 32, name: '何静', title: '主治医师', deptId: 3, online: true },
        { id: 33, name: '张弛', title: '副主任医师', deptId: 3, online: true },
        { id: 41, name: '赵敏', title: '主任医师', deptId: 4, online: true },
        { id: 42, name: '孙丽', title: '副主任医师', deptId: 4, online: false },
        { id: 51, name: '周强', title: '主任医师', deptId: 5, online: true },
        { id: 52, name: '吴刚', title: '副主任医师', deptId: 5, online: true }
      ]
    }
  },
  computed: {
    filteredDoctors() {
      if (!this.selectedDept) return []
      return this.doctors.filter(d => d.deptId === this.selectedDept)
    }
  },
  methods: {
    selectDept(deptId) {
      this.selectedDept = deptId
    },
    selectDoctor(doctor) {
      if (!doctor.online) {
        uni.showToast({ title: '该医生当前不在线', icon: 'none' })
        return
      }
      uni.navigateTo({
        url: `/pages/consultation/ChatRoom?doctorId=${doctor.id}&doctorName=${encodeURIComponent(doctor.name)}&doctorTitle=${encodeURIComponent(doctor.title)}`
      })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
  background: #F5F5F5;
}
.section {
  padding: 16px;
  margin-bottom: 16px;
}
.title {
  font-size: 16px;
  font-weight: 600;
  display: block;
  margin-bottom: 12px;
}
.dept-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.dept-item {
  padding: 8px 16px;
  background: #F7FBFF;
  border-radius: 20px;
  font-size: 14px;
  border: 1px solid transparent;
  cursor: pointer;
}
.dept-item.active {
  background: #E6F4FF;
  border-color: #2F7EF7;
  color: #2F7EF7;
}
.doctor-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.doctor-card {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #F7FBFF;
  border-radius: 8px;
  cursor: pointer;
}
.doctor-card:active {
  background: #E6F4FF;
}
.doctor-avatar {
  font-size: 48px;
  margin-right: 12px;
}
.doctor-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.doctor-name {
  font-size: 16px;
  font-weight: 600;
}
.doctor-title {
  font-size: 12px;
  color: #999;
}
.doctor-status {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}
.status-online {
  color: #52c41a;
}
.status-offline {
  color: #999;
}
</style>
