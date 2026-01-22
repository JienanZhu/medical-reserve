<template>
  <view class="page">
    <view class="card banner">
      <text class="banner-title">就诊导航</text>
      <text class="banner-sub">挂号、缴费、报告一站式服务</text>
    </view>

    <view class="card carousel">
      <swiper class="swiper" :indicator-dots="true" :autoplay="true" :interval="3000" :duration="500">
        <swiper-item v-for="(item, idx) in banners" :key="idx">
          <image class="banner-img" :src="item" mode="aspectFill" />
        </swiper-item>
      </swiper>
    </view>

    <view class="card grid">
      <view class="grid-item" v-for="item in services" :key="item.name" @click="go(item.path)">
        <view class="icon">{{ item.icon }}</view>
        <text>{{ item.name }}</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      services: [
        { name: '在线问诊', icon: '💬', path: '/pages/consultation/DoctorSelect' },
        { name: '预约挂号', icon: '🏥', path: '/pages/his/Departments' },
        { name: '门诊缴费', icon: '💳', path: '/pages/outpatient/OutpatientPayment' },
        { name: '预约记录', icon: '📋', path: '/pages/record/RecordList' },
        { name: '电子处方', icon: '💊', path: '/pages/pre/PrescriptionList' },
        { name: '检查检验', icon: '🧪', path: '/pages/report/InspectionList' }
      ],
      banners: ['/longfeng.jpg', '/tuandui.jpg']
    }
  },
  methods: {
    go(path) {
      uni.navigateTo({ url: path })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
}
.banner {
  padding: 16px;
  margin-bottom: 16px;
  background: linear-gradient(135deg, #E6F4FF, #F0F9FF);
}
.banner-title {
  font-size: 20px;
  font-weight: 600;
}
.banner-sub {
  font-size: 12px;
  color: #6c6c6c;
}
.carousel {
  padding: 16px;
  margin-bottom: 16px;
  text-align: center;
}
.swiper {
  width: 100%;
  height: 160px;
  border-radius: 10px;
  overflow: hidden;
}
.banner-img {
  width: 100%;
  height: 100%;
}
.grid {
  padding: 16px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.grid-item {
  background: #F7FBFF;
  border-radius: 8px;
  padding: 12px;
  text-align: center;
  font-size: 12px;
}
.icon {
  font-size: 22px;
  margin-bottom: 6px;
}
</style>
