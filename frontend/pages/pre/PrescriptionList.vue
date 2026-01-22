<template>
  <view class="page">
    <view class="card list">
      <view 
        class="row" 
        v-for="(item, index) in prescriptions" 
        :key="item.id" 
        :class="index % 2 === 1 ? 'alt' : ''"
        @click="viewDetail(item.id)"
      >
        <view>
          <text class="name">处方号 {{ item.code }}</text>
          <text class="text-muted">{{ item.date }} · 医生ID: {{ item.doctor }}</text>
        </view>
        <view class="right-section">
          <text :class="['badge', getStatusClass(item.status)]">{{ item.status }}</text>
          <text class="arrow">›</text>
        </view>
      </view>
      <view v-if="prescriptions.length === 0" class="empty">暂无处方记录</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      prescriptions: []
    }
  },
  onShow() {
    this.fetchPrescriptions()
  },
  methods: {
    fetchPrescriptions() {
      uni.request({
        url: '/api/prescriptions?patientId=1001',
        method: 'GET',
        success: (res) => {
          const data = res.data
             if (data && Number(data.code) === 0 && Array.isArray(data.data)) {
            this.prescriptions = data.data.map(p => ({
              id: p.id,
              code: `RX${p.id}`,
              date: (p.createdAt || '').split('T')[0],
              doctor: p.doctorId,
              status: p.status
            }))
          } else {
            this.prescriptions = []
          }
        },
        fail: () => {
          this.prescriptions = []
          uni.showToast({ title: '获取处方失败', icon: 'none' })
        }
      })
    },
    viewDetail(id) {
      uni.navigateTo({
        url: `/pages/pre/PrescriptionDetail?id=${id}`
      })
    },
    getStatusClass(status) {
      const statusMap = {
        'ACTIVE': 'badge-success',
        'COMPLETED': 'badge-info',
        'CANCELLED': 'badge-danger'
      }
      return statusMap[status] || 'badge-default'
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
  cursor: pointer;
  transition: background-color 0.2s;
}
.row:active {
  background: #F0F9FF;
}
.row.alt {
  background: #F8F9FA;
}
.row.alt:active {
  background: #E6F4FF;
}
.name {
  display: block;
  font-size: 14px;
  font-weight: 600;
}
.right-section {
  display: flex;
  align-items: center;
  gap: 8px;
}
.badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}
.badge-success {
  background: #E6F7E6;
  color: #52C41A;
}
.badge-info {
  background: #E6F4FF;
  color: #1890FF;
}
.badge-danger {
  background: #FFF1F0;
  color: #FF4D4F;
}
.badge-default {
  background: #F5F5F5;
  color: #999;
}
.arrow {
  font-size: 24px;
  color: #BFBFBF;
  font-weight: 300;
}
.empty {
  text-align: center;
  padding: 40px;
  color: #999;
  font-size: 14px;
}
</style>
