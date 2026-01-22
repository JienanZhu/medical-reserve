<template>
  <view class="page">
    <view class="card section">
      <text class="title">门诊缴费</text>
      <text class="text-muted">支持微信支付 / 医保支付</text>
    </view>

    <view class="card section" v-if="appointmentInfo">
      <view class="info-row">
        <text class="label">就诊科室：</text>
        <text>{{ appointmentInfo.department }}</text>
      </view>
      <view class="info-row">
        <text class="label">就诊医生：</text>
        <text>{{ appointmentInfo.doctor }}</text>
      </view>
      <view class="info-row">
        <text class="label">就诊时间：</text>
        <text>{{ appointmentInfo.date }} {{ appointmentInfo.time }}</text>
      </view>
    </view>

    <view class="card section">
      <view class="bill">
        <text>预约ID：{{ appointmentId }}</text>
        <text class="amount">￥{{ displayAmount }}</text>
      </view>
      <view class="options">
        <view class="option" :class="payChannel === 'wechat' ? 'active' : ''" @click="payChannel = 'wechat'">微信支付</view>
        <view class="option" :class="payChannel === 'insurance' ? 'active' : ''" @click="payChannel = 'insurance'">医保支付</view>
      </view>
    </view>

    <button class="btn-primary" :disabled="loading || !appointmentId" @click="submit">
      {{ loading ? '支付中...' : '立即支付' }}
    </button>
  </view>
</template>

<script>
export default {
  data() {
    return {
      appointmentId: null,
      amount: 0,
      appointmentInfo: null,
      payChannel: 'wechat',
      loading: false
    }
  },
  computed: {
    displayAmount() {
      return (this.amount / 100).toFixed(2)
    }
  },
  onLoad(options) {
    if (options.appointmentId) {
      this.appointmentId = options.appointmentId
      this.amount = parseInt(options.amount) || 0
      this.appointmentInfo = {
        department: decodeURIComponent(options.department || ''),
        doctor: decodeURIComponent(options.doctor || ''),
        date: options.date || '',
        time: options.time || ''
      }
    } else {
      uni.showToast({ title: '缺少预约信息', icon: 'none' })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    }
  },
  methods: {
    submit() {
      if (!this.appointmentId) {
        uni.showToast({ title: '预约信息错误', icon: 'none' })
        return
      }

      this.loading = true
      
      // Create payment order
      uni.request({
        url: '/api/payments',
        method: 'POST',
        data: {
          appointmentId: parseInt(this.appointmentId),
          amount: this.amount,
          payChannel: this.payChannel
        },
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0) {
            // Update appointment status to BOOKED
            uni.request({
              url: `/api/appointments/status?id=${this.appointmentId}&status=BOOKED`,
              method: 'PUT',
              success: (statusRes) => {
                this.loading = false
                const statusData = statusRes.data
                if (statusData && Number(statusData.code) === 0) {
                  uni.showToast({ title: '支付成功', icon: 'success' })
                  setTimeout(() => {
                    uni.navigateBack()
                  }, 1500)
                } else {
                  uni.showToast({ title: '状态更新失败', icon: 'none' })
                }
              },
              fail: () => {
                this.loading = false
                uni.showToast({ title: '状态更新失败', icon: 'none' })
              }
            })
          } else {
            this.loading = false
            uni.showToast({ title: data.message || '支付失败', icon: 'none' })
          }
        },
        fail: () => {
          this.loading = false
          uni.showToast({ title: '支付请求失败', icon: 'none' })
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
.section {
  padding: 16px;
  margin-bottom: 16px;
}
.title {
  font-size: 18px;
  font-weight: 600;
}
.info-row {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
}
.info-row .label {
  color: #999;
  width: 80px;
}
.bill {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.amount {
  font-size: 18px;
  color: #D4380D;
}
.options {
  display: flex;
  gap: 12px;
}
.option {
  flex: 1;
  text-align: center;
  padding: 10px;
  border-radius: 8px;
  background: #F7FBFF;
}
.option.active {
  border: 1px solid #2F7EF7;
  color: #2F7EF7;
}
button[disabled] {
  opacity: 0.6;
}
</style>
