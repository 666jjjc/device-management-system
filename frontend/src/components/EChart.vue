<template>
  <div ref="chartRef" class="echart" :style="{ height }"></div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  option: { type: Object, default: () => ({}) },
  height: { type: String, default: '300px' }
})

const chartRef = ref(null)
let chart = null

const resize = () => chart && chart.resize()

onMounted(() => {
  chart = echarts.init(chartRef.value)
  if (props.option) chart.setOption(props.option)
  window.addEventListener('resize', resize)
})

watch(
  () => props.option,
  (value) => {
    if (chart && value) chart.setOption(value, true)
  },
  { deep: true }
)

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.echart {
  width: 100%;
}
</style>
