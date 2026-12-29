<template>
  <!-- 全宽 Hero 手绘纸飞机入场飞行层（仅初次加载/刷新触发一次，落地后无缝交接给卡片左上角静态纸飞机） -->
  <div v-if="overlayVisible" class="hero-plane-overlay" aria-hidden="true">
    <svg
      class="flight-svg"
      :viewBox="`0 0 ${canvasW} ${canvasH}`"
      :width="canvasW"
      :height="canvasH"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
    >
      <defs>
        <!-- 用纯白实线遮罩控制虚线显现与左向右消散，避免虚线本身爬行闪烁 -->
        <mask :id="maskId" maskUnits="userSpaceOnUse">
          <path
            ref="maskPathRef"
            :d="pathD"
            stroke="#FFFFFF"
            stroke-width="10"
            stroke-linecap="round"
            fill="none"
            :stroke-dasharray="maskDashArray"
            :stroke-dashoffset="maskDashOffset"
          />
        </mask>
      </defs>

      <!-- 手绘蓝墨虚线航迹 -->
      <path
        ref="flightPathRef"
        :d="pathD"
        stroke="#1677FF"
        :stroke-opacity="trailOpacity"
        stroke-width="1.65"
        stroke-dasharray="5 6.5"
        stroke-linecap="round"
        fill="none"
        :mask="`url(#${maskId})`"
      />

      <!-- 飞行中的手绘折纸飞机（严格沿切线转向与景深呼吸缩放） -->
      <g
        v-if="showFlyingPlane"
        :transform="`translate(${planeX.toFixed(2)}, ${planeY.toFixed(2)}) rotate(${planeAngle.toFixed(2)}) scale(${planeScale.toFixed(3)}) translate(-19, -15)`"
        class="flying-plane-group"
      >
        <!-- 下翼（柔和冰白纸面） -->
        <path
          d="M35.5 14.5 L11.4 14.4 L4.4 24.2 C3.8 25.0 4.5 26.0 5.4 25.6 L14.8 22.6 L11.4 14.4 Z"
          fill="#F4F9FF"
          stroke="#1677FF"
          stroke-width="1.65"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
        <!-- 机腹折痕（晴空浅蓝阴影，增强折纸立体感） -->
        <path
          d="M35.5 14.5 L11.4 14.4 L14.8 22.6 L19.8 17.5 Z"
          fill="#CFE4FF"
          stroke="#1677FF"
          stroke-width="1.5"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
        <!-- 上翼（纯净白纸面 + 手绘蓝墨勾线） -->
        <path
          d="M35.5 14.5 L2.6 3.6 C1.7 3.3 1.2 4.2 1.9 4.9 L11.4 14.4 L35.5 14.5 Z"
          fill="#FFFFFF"
          stroke="#1677FF"
          stroke-width="1.65"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
        <!-- 纸面细微手绘折线笔触 -->
        <path
          d="M9.4 8.3 L24.2 12.2"
          stroke="#1677FF"
          stroke-opacity="0.28"
          stroke-width="1.15"
          stroke-linecap="round"
        />
      </g>
    </svg>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'

const props = defineProps({
  heroEl: { type: Object, default: null },
  memoEl: { type: Object, default: null }
})

const emit = defineEmits([
  'flight-start',
  'subline-progress',
  'highlight-progress',
  'highlight-lift',
  'landed',
  'trail-done'
])

const maskId = `plane-trail-mask-${Math.random().toString(36).slice(2, 8)}`
const overlayVisible = ref(false)
const showFlyingPlane = ref(false)
const canvasW = ref(1200)
const canvasH = ref(420)
const pathD = ref('')
const trailOpacity = ref(0.48)
const maskDashArray = ref('1000 1000')
const maskDashOffset = ref(1000)

const planeX = ref(-40)
const planeY = ref(200)
const planeAngle = ref(0)
const planeScale = ref(0.86)

const flightPathRef = ref(null)
const maskPathRef = ref(null)

let rafId = null
let startTimer = null
let dissipateTimer = null
let hasTriggered = false

const LANDING_ANGLE = -18 // 与停驻角标姿态严格一致（零跳变交接）

const clamp = (v, min, max) => Math.max(min, Math.min(max, v))

// 舒缓从容的滑翔缓动：近匀速清风滑行，中段回环略带滞空失重感，尾段柔和减速着陆
const flightEase = (t) => {
  const x = clamp(t, 0, 1)
  const sineEase = 0.5 - 0.5 * Math.cos(Math.PI * x)
  // 52% 均匀滑行 + 48% 柔和起止，杜绝前段一闪而过
  let p = 0.52 * x + 0.48 * sineEase
  // 临近落地最后 18% 增加轻微缓冲停靠感
  if (x > 0.82) {
    const u = (x - 0.82) / 0.18
    p += 0.012 * Math.sin(u * Math.PI)
  }
  return clamp(p, 0, 1)
}

const easeInOutCubic = (t) =>
  t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2

// 基于左侧标题与右侧便签真实 DOM 坐标构建「左缘轻风飞入 -> 紧贴『讲给同频的人听』下方掠过 ->
// 顺势轻扬划出『有趣日常』蓝笔下划线 -> 留白走廊从容小回环 -> 精准停靠『拾刻』左上角」曲线
const buildFlightGeometry = (heroRect, memoRect) => {
  const w = Math.max(1, Math.round(heroRect.width))
  const h = Math.max(1, Math.round(heroRect.height))
  canvasW.value = w
  canvasH.value = h

  // 停驻纸飞机中心锚点：严丝合缝对齐 .memo-plane-perch
  const endX = memoRect.left - heroRect.left + 4
  const endY = memoRect.top - heroRect.top - 1

  const sublineEl = props.heroEl?.querySelector?.('.title-subline')
  const heroSubEl = props.heroEl?.querySelector?.('.hero-sub')
  const hlEl = props.heroEl?.querySelector?.('.blue-highlight')

  const sublineRect = sublineEl?.getBoundingClientRect?.()
  const heroSubRect = heroSubEl?.getBoundingClientRect?.()
  const hlRect = hlEl?.getBoundingClientRect?.()

  // 「讲给同频的人听」与下方导语之间的 31px 纯净留白走廊中心 Y
  const ribbonY =
    sublineRect && heroSubRect
      ? (sublineRect.bottom + heroSubRect.top) / 2 - heroRect.top
      : clamp(endY + 165, 180, h * 0.52)

  const sublineLeft = sublineRect ? sublineRect.left - heroRect.left : 88
  const l2Right = sublineRect ? sublineRect.right - heroRect.left : endX * 0.55

  const hlLeft = hlRect ? hlRect.left - heroRect.left : l2Right - 75
  const hlRight = hlRect ? hlRect.right - heroRect.left : l2Right + 92
  const hlBottom = hlRect ? hlRect.bottom - heroRect.top : ribbonY - 56

  // 回环位于「有趣日常」右侧与「拾刻」便签左侧之间的晴空走廊
  const rx = 35
  const ry = 29
  const k = 0.55228
  const loopCx = clamp((hlRight + endX) / 2 + 6, hlRight + 58, endX - 66)
  const bY = clamp(hlBottom + 8, 122, ribbonY - 26)
  const loopCy = bY - ry
  const bX = loopCx

  // 起点从画布左侧中段轻轻飞入，紧贴「讲给同频的人听」下方开阔留白水平起伏滑翔
  const startX = -28
  const startY = ribbonY + 14
  const passLine2X = l2Right + 8
  const passLine2Y = ribbonY - 4

  // 最终落角段按 -18° 反推控制点，保证机头优雅微扬、零跳变接管
  const rad = (LANDING_ANGLE * Math.PI) / 180
  const approachLen = Math.max(44, (endX - bX) * 0.56)
  const c2x = endX - Math.cos(rad) * approachLen
  const c2y = endY - Math.sin(rad) * approachLen

  const f = (n) => n.toFixed(1)
  const d = [
    `M ${f(startX)} ${f(startY)}`,
    // 第1段：舒缓微澜掠过「讲给同频的人听」正下方开阔留白（零文字遮挡）
    `C ${f(sublineLeft + 24)} ${f(ribbonY - 6)}, ${f(sublineLeft + (l2Right - sublineLeft) * 0.62)} ${f(ribbonY + 7)}, ${f(passLine2X)} ${f(passLine2Y)}`,
    // 第2段：绕过「听」字丝滑扬起，顺着「有趣日常」下划线方向一气呵成滑入回环底切线
    `C ${f(passLine2X + 58)} ${f(passLine2Y - 14)}, ${f(Math.max(hlRight - 10, bX - 110))} ${f(bY)}, ${f(bX)} ${f(bY)}`,
    // 第3段：开阔走廊中段轻盈逆时针手绘小回环（底 -> 右 -> 顶 -> 左 -> 底）
    `C ${f(bX + rx * k)} ${f(bY)}, ${f(loopCx + rx)} ${f(loopCy + ry * k)}, ${f(loopCx + rx)} ${f(loopCy)}`,
    `C ${f(loopCx + rx)} ${f(loopCy - ry * k)}, ${f(loopCx + rx * k)} ${f(loopCy - ry)}, ${f(loopCx)} ${f(loopCy - ry)}`,
    `C ${f(loopCx - rx * k)} ${f(loopCy - ry)}, ${f(loopCx - rx)} ${f(loopCy - ry * k)}, ${f(loopCx - rx)} ${f(loopCy)}`,
    `C ${f(loopCx - rx)} ${f(loopCy + ry * k)}, ${f(bX - rx * k)} ${f(bY)}, ${f(bX)} ${f(bY)}`,
    // 第4段：从回环轻盈昂首跃出，平滑减速落至「拾刻 · 热议」左上角
    `C ${f(bX + Math.max(40, (endX - bX) * 0.46))} ${f(bY)}, ${f(c2x)} ${f(c2y)}, ${f(endX)} ${f(endY)}`
  ].join(' ')

  return {
    d,
    anchors: { sublineLeft, l2Right, hlLeft, hlRight }
  }
}

const finishImmediately = () => {
  overlayVisible.value = false
  showFlyingPlane.value = false
  emit('highlight-progress', 1)
  emit('landed', { instant: true })
  emit('trail-done')
}

const startFlightOnce = async () => {
  if (hasTriggered) return
  hasTriggered = true

  // 窄屏（单栏上下堆叠）或系统偏好减弱动态效果：跳过长途飞行，下划线与停驻纸飞机直接完整显示
  const reduceMotion =
    typeof window !== 'undefined' &&
    window.matchMedia &&
    window.matchMedia('(prefers-reduced-motion: reduce)').matches
  if (reduceMotion || window.innerWidth < 960 || !props.heroEl || !props.memoEl) {
    finishImmediately()
    return
  }

  const heroRect = props.heroEl.getBoundingClientRect()
  const memoRect = props.memoEl.getBoundingClientRect()
  if (heroRect.width < 880 || memoRect.left - heroRect.left < heroRect.width * 0.38) {
    finishImmediately()
    return
  }

  const { d, anchors } = buildFlightGeometry(heroRect, memoRect)
  pathD.value = d
  overlayVisible.value = true
  await nextTick()

  const pathEl = flightPathRef.value
  if (!pathEl) {
    finishImmediately()
    return
  }

  const totalLen = pathEl.getTotalLength()
  if (!totalLen || totalLen < 120) {
    finishImmediately()
    return
  }

  // 沿轨道快速采样一次，找到「掠过讲给同频的人听」与「划出有趣日常下划线」的精确里程区间
  let subStartDist = totalLen * 0.08
  let subEndDist = totalLen * 0.34
  let hlStartDist = totalLen * 0.24
  let hlEndDist = totalLen * 0.48
  const SAMPLES = 160
  let foundSubStart = false
  let foundSubEnd = false
  let foundHlStart = false
  let foundHlEnd = false
  for (let i = 0; i <= SAMPLES; i++) {
    const dist = (totalLen * i) / SAMPLES
    const pt = pathEl.getPointAtLength(dist)
    // 仅匹配前 62% 路程（避免回环重复经过相同 x 坐标）
    if (dist > totalLen * 0.62) break
    if (!foundSubStart && pt.x >= anchors.sublineLeft - 8) {
      subStartDist = dist
      foundSubStart = true
    }
    if (!foundSubEnd && pt.x >= anchors.l2Right + 10) {
      subEndDist = dist
      foundSubEnd = true
    }
    if (!foundHlStart && pt.x >= anchors.hlLeft - 14) {
      hlStartDist = dist
      foundHlStart = true
    }
    if (!foundHlEnd && pt.x >= anchors.hlRight + 16) {
      hlEndDist = dist
      foundHlEnd = true
    }
  }
  if (subEndDist <= subStartDist + 10) subEndDist = subStartDist + totalLen * 0.2
  if (hlEndDist <= hlStartDist + 10) hlEndDist = hlStartDist + totalLen * 0.16

  // 初始化遮罩为完全隐藏，通知首页启动眉标星芒呼应并准备由纸飞机亲手绘出蓝笔下划线
  maskDashArray.value = `${totalLen.toFixed(1)} ${(totalLen + 40).toFixed(1)}`
  maskDashOffset.value = totalLen
  trailOpacity.value = 0.48
  showFlyingPlane.value = true
  emit('flight-start')

  let hlLiftTriggered = false
  const FLIGHT_MS = 3250 // 舒缓从容的 3.25 秒滑翔节奏，清晰看清每一处文字联动与中段小回环
  const t0 = performance.now()

  const tickFlight = (now) => {
    const raw = clamp((now - t0) / FLIGHT_MS, 0, 1)
    const p = flightEase(raw)
    const dist = totalLen * p

    const pt = pathEl.getPointAtLength(dist)
    const ptA = pathEl.getPointAtLength(Math.max(0, dist - 2.4))
    const ptB = pathEl.getPointAtLength(Math.min(totalLen, dist + 2.4))
    let deg = (Math.atan2(ptB.y - ptA.y, ptB.x - ptA.x) * 180) / Math.PI

    // 最后 5% 路程与落地姿态（-18°）平滑对齐，保证交接零抖动
    if (raw > 0.94) {
      const blend = (raw - 0.94) / 0.06
      let diff = LANDING_ANGLE - deg
      while (diff > 180) diff -= 360
      while (diff < -180) diff += 360
      deg += diff * blend
    }

    planeX.value = pt.x
    planeY.value = pt.y
    planeAngle.value = deg

    // 柔和景深呼吸缩放：起飞 0.85x -> 回环处微近 1.08x -> 落角回归 1.00x
    planeScale.value = 0.85 + 0.15 * raw + 0.09 * Math.sin(raw * Math.PI)

    // 联动 1：「讲给同频的人听」微风晴空光晕随飞机同步拂过
    const subProg = clamp((dist - subStartDist) / (subEndDist - subStartDist), 0, 1)
    emit('subline-progress', subProg)

    // 联动 2：「有趣日常」蓝笔弧线下划线随飞机掠过实时从左向右一笔绘出 + 字块顺风轻扬
    const hlProg = clamp((dist - hlStartDist) / (hlEndDist - hlStartDist), 0, 1)
    emit('highlight-progress', hlProg)
    if (!hlLiftTriggered && hlProg >= 0.18) {
      hlLiftTriggered = true
      emit('highlight-lift')
    }

    // 实时紧贴机尾 10px 后方画出蓝墨虚线尾迹
    const trailDist = Math.max(0, dist - 10)
    maskDashOffset.value = Math.max(0, totalLen - trailDist)

    if (raw < 1) {
      rafId = requestAnimationFrame(tickFlight)
    } else {
      // 确保下划线 100% 完整落笔
      emit('subline-progress', 1)
      emit('highlight-progress', 1)
      showFlyingPlane.value = false
      emit('landed', { instant: false })

      // 停留 580ms 欣赏完整文字联动航迹余韵，再从左至右丝滑消散退场
      dissipateTimer = setTimeout(() => {
        const FADE_MS = 950
        const fadeStart = performance.now()
        const tickFade = (nowFade) => {
          const fp = clamp((nowFade - fadeStart) / FADE_MS, 0, 1)
          const fe = easeInOutCubic(fp)
          maskDashOffset.value = -totalLen * fe
          trailOpacity.value = 0.48 * (1 - fe * 0.92)
          if (fp < 1) {
            rafId = requestAnimationFrame(tickFade)
          } else {
            overlayVisible.value = false
            emit('trail-done')
          }
        }
        rafId = requestAnimationFrame(tickFade)
      }, 580)
    }
  }

  rafId = requestAnimationFrame(tickFlight)
}

onMounted(() => {
  // 页面初次加载 / 刷新后稍缓 420ms，待首屏便签与图文稳定呈现后从容起飞（仅此一次）
  startTimer = setTimeout(() => {
    startFlightOnce()
  }, 420)
})

onBeforeUnmount(() => {
  if (startTimer) clearTimeout(startTimer)
  if (dissipateTimer) clearTimeout(dissipateTimer)
  if (rafId) cancelAnimationFrame(rafId)
})
</script>

<style scoped>
.hero-plane-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 5;
  overflow: visible;
}

.flight-svg {
  display: block;
  width: 100%;
  height: 100%;
  overflow: visible;
}

.flying-plane-group {
  filter: drop-shadow(0 4px 8px rgba(22, 119, 255, 0.22));
}
</style>
