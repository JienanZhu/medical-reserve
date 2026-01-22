<template>
  <view class="page">
    <view class="card form">
      <view class="field">
        <text class="label">姓名</text>
        <input class="input" v-model="form.name" placeholder="请输入姓名" />
      </view>
      <view class="field">
        <text class="label">关系</text>
        <input class="input" v-model="form.relationship" placeholder="本人/家属" />
      </view>
      <view class="field">
        <text class="label">手机号</text>
        <input class="input" v-model="form.phone" placeholder="请输入手机号" />
      </view>
      <view class="field">
        <text class="label">身份证号</text>
        <input class="input" v-model="form.idCard" placeholder="请输入身份证号" />
      </view>
      <view class="hint" v-if="errorMsg">
        <text class="error">⚠ {{ errorMsg }}</text>
      </view>
      <button class="btn-primary" :disabled="saving" @click="save">
        {{ saving ? '保存中...' : '保存' }}
      </button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      saving: false,
      errorMsg: '',
      form: {
        name: '',
        relationship: '',
        phone: '',
        idCard: ''
      },
      id: null
    }
  },
  onLoad(options) {
    this.id = options?.id || null
  },
  methods: {
    save() {
      this.errorMsg = ''
      if (!this.form.name) {
        this.errorMsg = '请输入姓名'
        return
      }
      this.saving = true
      const payload = {
        userId: 101,
        name: this.form.name,
        relationship: this.form.relationship || '本人',
        phone: this.form.phone,
        idCard: this.form.idCard
      }
      const url = this.id ? `/api/patients/${this.id}` : '/api/patients'
      const method = this.id ? 'PUT' : 'POST'
      uni.request({
        url,
        method,
        data: payload,
        success: (res) => {
          if (res.data && Number(res.data.code) === 0) {
            uni.showToast({ title: '保存成功', icon: 'success' })
            setTimeout(() => uni.navigateBack(), 400)
          } else {
            uni.showToast({ title: '保存失败', icon: 'none' })
          }
        },
        fail: () => uni.showToast({ title: '保存失败', icon: 'none' }),
        complete: () => (this.saving = false)
      })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 16px;
}
.form {
  padding: 16px;
}
.field {
  margin-bottom: 14px;
}
.label {
  display: block;
  font-size: 12px;
  color: #6c6c6c;
  margin-bottom: 6px;
}
.error {
  color: #D4380D;
  font-size: 12px;
}
</style>
