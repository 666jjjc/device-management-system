<template>
  <div class="not-found">
    <div class="code">404</div>
    <h2>页面走丢了</h2>
    <p>你访问的页面不存在，或者没有访问权限。</p>
    <el-button type="primary" @click="$router.push('/dashboard/index')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: radial-gradient(circle at 50% 30%, #12356f, #071631);
  color: #fff;
}

.code {
  font-size: 110px;
  font-weight: 800;
  line-height: 1;
  background: linear-gradient(90deg, #38bdf8, #5eead4);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

h2 {
  margin: 20px 0 8px;
}

p {
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 24px;
}
</style>
