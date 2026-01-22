<template>
  <view class="page">
    <view v-if="loading" class="loading">加载中...</view>
    <view v-else-if="prescription">
      <!-- 处方基本信息 -->
      <view class="card">
        <view class="section-title">处方信息</view>
        <view class="info-row">
          <text class="label">处方号：</text>
          <text class="value">RX{{ prescription.id }}</text>
        </view>
        <view class="info-row">
          <text class="label">开具日期：</text>
          <text class="value">{{ formatDate(prescription.createdAt) }}</text>
        </view>
        <view class="info-row">
          <text class="label">医生ID：</text>
          <text class="value">{{ prescription.doctorId }}</text>
        </view>
        <view class="info-row">
          <text class="label">诊断：</text>
          <text class="value">{{ prescription.diagnosis || '无' }}</text>
        </view>
        <view class="info-row">
          <text class="label">状态：</text>
          <text :class="['badge', getStatusClass(prescription.status)]">{{ prescription.status }}</text>
        </view>
      </view>

      <!-- 药品明细 -->
      <view class="card">
        <view class="section-title">💊 药品明细</view>
        <view v-if="items.length === 0" class="empty">暂无药品信息</view>
        <view v-else class="medicine-list">
          <view class="medicine-item" v-for="(item, index) in items" :key="item.id">
            <view class="medicine-header">
              <text class="medicine-name">{{ index + 1 }}. {{ item.medicineName }}</text>
            </view>
            <view class="medicine-details">
              <view class="detail-row">
                <text class="detail-label">用量：</text>
                <text class="detail-value">{{ item.dosage }}</text>
              </view>
              <view class="detail-row">
                <text class="detail-label">频次：</text>
                <text class="detail-value">{{ item.frequency }}</text>
              </view>
              <view class="detail-row">
                <text class="detail-label">疗程：</text>
                <text class="detail-value">{{ item.duration }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 注意事项 -->
      <view class="card notice">
        <view class="section-title">⚠️ 用药提示</view>
        <text class="notice-text">1. 请严格按照医嘱用药，不可擅自增减剂量</text>
        <text class="notice-text">2. 如出现不适症状，请及时就医</text>
        <text class="notice-text">3. 请在医生或药师指导下使用</text>
        <text class="notice-text">4. 妥善保管处方和药品</text>
      </view>
    </view>
    <view v-else class="empty-container">
      <text class="empty-text">未找到处方信息</text>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      prescriptionId: null,
      loading: true,
      prescription: null,
      items: []
    }
  },
  onLoad(options) {
    if (options.id) {
      this.prescriptionId = options.id
      this.fetchPrescriptionDetail()
    } else {
      this.loading = false
      uni.showToast({ title: '缺少处方ID', icon: 'none' })
    }
  },
  methods: {
    fetchPrescriptionDetail() {
      this.loading = true
      uni.request({
        url: `/api/prescriptions/${this.prescriptionId}`,
        method: 'GET',
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0 && data.data) {
            this.prescription = data.data.prescription
            this.items = data.data.items || []
          } else {
            uni.showToast({ title: data?.message || '获取处方失败', icon: 'none' })
          }
        },
        fail: () => {
          uni.showToast({ title: '网络异常', icon: 'none' })
        },
        complete: () => {
          this.loading = false
        }
      })
    },
    formatDate(dateStr) {
      if (!dateStr) return '未知'
      return dateStr.split('T')[0]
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
  background: #F5F5F5;
  min-height: 100vh;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #999;
}

.card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid #E6F4FF;
}

.info-row {
  display: flex;
  padding: 8px 0;
  align-items: flex-start;
}

.label {
  font-size: 14px;
  color: #666;
  width: 80px;
  flex-shrink: 0;
}

.value {
  font-size: 14px;
  color: #333;
  flex: 1;
}

.badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  display: inline-block;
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

.medicine-list {
  margin-top: 8px;
}

.medicine-item {
  background: #F8F9FA;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
}

.medicine-item:last-child {
  margin-bottom: 0;
}

.medicine-header {
  margin-bottom: 8px;
}

.medicine-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.medicine-details {
  padding-left: 16px;
}

.detail-row {
  display: flex;
  padding: 4px 0;
}

.detail-label {
  font-size: 13px;
  color: #666;
  width: 60px;
  flex-shrink: 0;
}

.detail-value {
  font-size: 13px;
  color: #333;
  flex: 1;
}

.notice {
  background: #FFF9E6;
  border-left: 4px solid #FAAD14;
}

.notice-text {
  display: block;
  font-size: 13px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 4px;
}

.empty {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.empty-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
}

.empty-text {
  font-size: 14px;
  color: #999;
}
</style>
