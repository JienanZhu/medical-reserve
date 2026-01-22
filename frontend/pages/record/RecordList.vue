<template>
  <view class="page">
    <view class="card list">
      <view class="row" v-for="(record, index) in records" :key="record.id" :class="index % 2 === 1 ? 'alt' : ''" @click="handleRowClick(record)">
        <view>
          <text class="name">{{ record.department }} · {{ record.doctor }}</text>
          <text class="text-muted">{{ record.date }} {{ record.time }}</text>
          <text class="text-muted" v-if="record.fee">费用：￥{{ (record.fee / 100).toFixed(2) }}</text>
        </view>
        <text :class="record.status === '已完成' ? 'badge-success' : 'badge-warning'">{{ record.status }}</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      records: []
    }
  },
  onShow() {
    this.fetchRecords()
  },
  methods: {
    fetchRecords() {
      uni.request({
        url: '/api/appointments?patientId=1001',
        method: 'GET',
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0 && Array.isArray(data.data)) {
            this.records = data.data.map(item => ({
              id: item.id,
              department: item.departmentName || '未知科室',
              doctor: item.doctorName || '未知医生',
              date: item.visitDate,
              time: item.timeSlot,
              status: this.formatStatus(item.status),
              statusCode: item.status,
              fee: item.fee
            }))
          } else {
            this.records = []
          }
        },
        fail: () => {
          this.records = []
          uni.showToast({ title: '获取记录失败', icon: 'none' })
        }
      })
    },
    formatStatus(status) {
      const statusMap = {
        'CREATED': '待支付',
        'PAID': '已支付',
        'BOOKED': '已预约',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消'
      }
      return statusMap[status] || status
    },
    handleRowClick(record) {
      if (record.statusCode === 'CREATED') {
        uni.navigateTo({
          url: `/pages/outpatient/OutpatientPayment?appointmentId=${record.id}&amount=${record.fee}&department=${encodeURIComponent(record.department)}&doctor=${encodeURIComponent(record.doctor)}&date=${record.date}&time=${record.time}`
        })
      }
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
}
.row:active {
  background: #E6F4FF;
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
