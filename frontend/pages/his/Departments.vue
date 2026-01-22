<template>
  <view class="page">
    <view class="card search">
      <input class="input" v-model="keyword" placeholder="搜索科室" />
    </view>

    <view class="card list">
      <view class="row" v-for="(dept, index) in filtered" :key="dept.id" :class="index % 2 === 1 ? 'alt' : ''" @click="goDoctor(dept.id)">
        <view>
          <text class="name">{{ dept.name }}</text>
          <text class="text-muted">{{ dept.category }}</text>
        </view>
        <text class="arrow">›</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      keyword: '',
      departments: []
    }
  },
  onShow() {
    this.fetchDepartments()
  },
  computed: {
    filtered() {
      if (!this.keyword) return this.departments
      return this.departments.filter(d => d.name.includes(this.keyword))
    }
  },
  methods: {
    fetchDepartments() {
      uni.request({
        url: '/api/departments',
        method: 'GET',
        success: (res) => {
          const data = res.data
          if (data && Number(data.code) === 0 && Array.isArray(data.data)) {
            this.departments = data.data
          } else {
            this.departments = []
            uni.showToast({ title: '暂无科室数据', icon: 'none' })
          }
        },
        fail: () => uni.showToast({ title: '获取科室失败', icon: 'none' })
      })
    },
    goDoctor(id) {
      uni.navigateTo({ url: `/pages/his/DoctorList?departmentId=${id}` })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
}
.search {
  padding: 12px;
  margin-bottom: 16px;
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
.arrow {
  color: #8a8a8a;
}
</style>
