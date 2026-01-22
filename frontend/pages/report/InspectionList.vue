<template>
  <view class="page">
    <view class="card list">
      <view class="row" v-for="(item, index) in reports" :key="item.id" :class="index % 2 === 1 ? 'alt' : ''">
        <view>
          <text class="name">{{ item.type }}</text>
          <text class="text-muted">{{ item.date }} · {{ item.summary }}</text>
        </view>
        <text class="badge-success">已出报告</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      reports: []
    }
  },
  onShow() {
    this.fetchReports()
  },
  methods: {
    fetchReports() {
      uni.request({
        url: '/api/reports?patientId=1001',
        method: 'GET',
        success: (res) => {
          const data = res.data
             if (data && Number(data.code) === 0 && Array.isArray(data.data)) {
            this.reports = data.data.map(r => ({
              id: r.id,
              type: r.reportType,
              date: (r.createdAt || '').split('T')[0],
              summary: r.summary
            }))
          } else {
            this.reports = []
          }
        },
        fail: () => {
          this.reports = []
          uni.showToast({ title: '获取报告失败', icon: 'none' })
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
