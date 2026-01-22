<script>
export default {
  onLaunch() {
    console.log('智慧医疗预约管理系统启动')
  }
}
</script>

<style>
page {
  background-color: #E6F4FF;
  font-family: "Microsoft YaHei", "Noto Sans SC", sans-serif;
  color: #2b2b2b;
}

.card {
  background: #FFFFFF;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.text-muted {
  color: #8a8a8a;
  font-size: 12px;
}

.btn-primary {
  background: #3A8DFF;
  color: #ffffff;
  border-radius: 8px;
  padding: 10px 16px;
}

.btn-primary:active {
  opacity: 0.8;
}

.input {
  background: #F7FBFF;
  border: 1px solid #D6E9FF;
  border-radius: 8px;
  padding: 10px 12px;
}

.input:focus {
  border-color: #3A8DFF;
}

.badge-success {
  background: #F0F9FF;
  color: #2F7EF7;
  border-radius: 12px;
  padding: 2px 8px;
  font-size: 12px;
}

.badge-warning {
  background: #FFF1F0;
  color: #D4380D;
  border-radius: 12px;
  padding: 2px 8px;
  font-size: 12px;
}

.skeleton {
  background: linear-gradient(90deg, #F5F7FA 25%, #EDEFF2 37%, #F5F7FA 63%);
  background-size: 400% 100%;
  animation: skeleton-loading 1.2s ease-in-out infinite;
  border-radius: 8px;
}

@keyframes skeleton-loading {
  0% { background-position: 100% 50%; }
  100% { background-position: 0 50%; }
}
</style>
