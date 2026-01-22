<template>
  <view class="page">
    <view class="card info">
      <text class="title">{{ info?.name || '智慧医疗中心' }}</text>
      <text class="text-muted">地址：{{ info?.address || '上海市示例路 88 号' }}</text>
      <text class="text-muted">电话：{{ info?.phone || '400-800-1234' }}</text>
    </view>

    <view class="card section">
      <text class="section-title">医院概况</text>
      <text class="section-text">{{ info?.intro || '三甲综合医院，集医疗、教学、科研于一体，为市民提供高品质医疗服务。' }}</text>
    </view>

    <view class="card section">
      <text class="section-title">服务特色</text>
      <view class="tag" v-for="(item, idx) in (info?.features || '智慧挂号,一站式缴费,检查检验报告,电子处方').split(',')" :key="idx">{{ item }}</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      info: null
    }
  },
  onShow() {
    this.fetchInfo()
  },
  methods: {
    fetchInfo() {
      uni.request({
        url: '/api/hospital',
        method: 'GET',
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0) {
            this.info = data.data
          }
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
.info {
  padding: 16px;
  margin-bottom: 16px;
}
.title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}
.section {
  padding: 16px;
  margin-bottom: 16px;
}
.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
}
.section-text {
  font-size: 14px;
  line-height: 1.5;
  color: #4a4a4a;
}
.tag {
  display: inline-block;
  background: #F0F9FF;
  color: #2F7EF7;
  padding: 6px 10px;
  border-radius: 12px;
  font-size: 12px;
  margin-right: 8px;
  margin-bottom: 8px;
}
</style>
