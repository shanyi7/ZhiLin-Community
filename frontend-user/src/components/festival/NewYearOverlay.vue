<template>
  <Teleport to="body">
    <div
      v-if="visible"
      class="ny-overlay"
      :class="{ 'is-entering': entering, 'is-leaving': leaving }"
      role="status"
      aria-live="polite"
      aria-label="2027 新年快乐祝福特效"
      @click="dismiss"
    >
      <!-- 高性能 60fps 暖色多波次烟花画布（dt 时间步长 + 零 save/restore 路径批绘） -->
      <canvas ref="canvasRef" class="ny-canvas" aria-hidden="true"></canvas>

      <!-- 中央开放式浮动祝福主视觉 -->
      <div class="ny-center-stage">
        <div class="ny-halo" aria-hidden="true"></div>

        <div class="ny-eyebrow">
          <svg class="ny-star" viewBox="0 0 16 16" fill="none" aria-hidden="true">
            <path d="M8 1Q8 8 15 8Q8 8 8 15Q8 8 1 8Q8 8 8 1Z" fill="currentColor" />
          </svg>
          <span>{{ config.eyebrow }}</span>
          <svg class="ny-star" viewBox="0 0 16 16" fill="none" aria-hidden="true">
            <path d="M8 1Q8 8 15 8Q8 8 8 15Q8 8 1 8Q8 8 8 1Z" fill="currentColor" />
          </svg>
        </div>

        <div class="ny-year-wrap">
          <span class="ny-year">{{ config.year }}</span>
        </div>

        <div class="ny-headline-row">
          <span class="ny-ornament" aria-hidden="true"></span>
          <h2 class="ny-headline">{{ config.headline }}</h2>
          <span class="ny-ornament" aria-hidden="true"></span>
        </div>

        <p class="ny-subtitle">
          <span>{{ config.subtitle }}</span>
          <svg class="ny-mini-plane" viewBox="0 0 28 22" fill="none" aria-hidden="true">
            <path
              d="M26 3L2 10.5L10.5 13.8L26 3ZM10.5 13.8L12.8 20L16.2 15.6L26 3"
              stroke="currentColor"
              stroke-width="1.65"
              stroke-linecap="round"
              stroke-linejoin="round"
            />
          </svg>
        </p>
      </div>

      <button type="button" class="ny-skip-btn" @click.stop="dismiss">
        轻点跳过
      </button>
    </div>
  </Teleport>
</template>

<script setup>
import { ref, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  NEW_YEAR_2027_FESTIVAL,
  isNewYearFestivalActive,
  hasSeenFestivalThisSession,
  markFestivalSeenThisSession
} from '@/config/festival'

const config = NEW_YEAR_2027_FESTIVAL
const route = useRoute()
const userStore = useUserStore()

const visible = ref(false)
const entering = ref(false)
const leaving = ref(false)
const canvasRef = ref(null)

let rafId = null
let lastFrameTs = 0
let dismissTimer = null
let unmountTimer = null
const waveTimers = []

const MAX_ACTIVE_SPARKS = 680

// 高辨识度暖红金庆典色板（专为浅色通透底优化）
const BURST_THEMES = [
  { primary: '#DC2626', secondary: '#F59E0B', tip: '#FEF3C7', glow: '#EF4444' },
  { primary: '#FF3B5C', secondary: '#FBBF24', tip: '#FFF7ED', glow: '#FF4D5A' },
  { primary: '#EA580C', secondary: '#F59E0B', tip: '#FEF3C7', glow: '#F97316' },
  { primary: '#E11D48', secondary: '#FB923C', tip: '#FFF1F2', glow: '#F43F5E' },
  { primary: '#D97706', secondary: '#EF4444', tip: '#FEF9C3', glow: '#F59E0B' }
]

const CONFETTI_COLORS = ['#DC2626', '#FF4D5A', '#F97316', '#F59E0B', '#E11D48', '#FBBF24']

let rockets = []
let sparks = []
let glints = []
let flashes = []
let confetti = []
let embers = []
let vw = 0
let vh = 0
let ctx = null

const prefersReducedMotion = () =>
  typeof window !== 'undefined' &&
  window.matchMedia &&
  window.matchMedia('(prefers-reduced-motion: reduce)').matches

const resizeCanvas = () => {
  const canvas = canvasRef.value
  if (!canvas) return
  // 限制最高 1.5x DPR，兼顾清晰度与高分屏流畅帧率
  const dpr = Math.min(window.devicePixelRatio || 1, 1.5)
  vw = window.innerWidth
  vh = window.innerHeight
  canvas.width = Math.floor(vw * dpr)
  canvas.height = Math.floor(vh * dpr)
  canvas.style.width = `${vw}px`
  canvas.style.height = `${vh}px`
  ctx = canvas.getContext('2d', { alpha: true })
  if (ctx) {
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
    ctx.lineCap = 'round'
    ctx.lineJoin = 'round'
  }
}

const pickTheme = (idx) =>
  BURST_THEMES[idx !== undefined ? idx % BURST_THEMES.length : Math.floor(Math.random() * BURST_THEMES.length)]

const pushSpark = (s) => {
  if (sparks.length >= MAX_ACTIVE_SPARKS) {
    sparks.shift()
  }
  sparks.push(s)
}

const addSpark = ({
  x,
  y,
  vx,
  vy,
  drag,
  gravity,
  decay,
  size,
  color,
  tipColor,
  tailScale = 5.2,
  twinkle = false,
  crackle = false
}) => {
  pushSpark({
    x,
    y,
    tailX: x,
    tailY: y,
    vx,
    vy,
    drag,
    gravity,
    alpha: 1,
    decay,
    size,
    color,
    tipColor,
    tailScale,
    twinkle,
    crackle
  })
}

const spawnMiniCrackle = (x, y, color) => {
  if (glints.length > 180) return
  for (let i = 0; i < 5; i += 1) {
    const a = (Math.PI * 2 * i) / 5 + Math.random() * 0.5
    const spd = 1.4 + Math.random() * 1.5
    glints.push({
      x,
      y,
      vx: Math.cos(a) * spd,
      vy: Math.sin(a) * spd,
      alpha: 0.95,
      decay: 0.055 + Math.random() * 0.025,
      size: 1.7 + Math.random() * 1.1,
      color
    })
  }
}

/**
 * 4 种礼花形态（单朵 44~56 束更饱满利落的流光长尾，视觉丰沛且锁稳 60fps）
 */
const spawnBurst = (x, y, scale = 1, style = 'chrysanthemum', themeIdx) => {
  const theme = pickTheme(themeIdx)
  const density = vw < 640 ? 0.65 : 1

  flashes.push({
    x,
    y,
    radius: 24 * scale,
    maxRadius: 112 * scale,
    alpha: 0.36,
    color: theme.glow,
    ringColor: theme.secondary
  })

  if (style === 'willow') {
    const count = Math.round(44 * scale * density)
    for (let i = 0; i < count; i += 1) {
      const angle = (Math.PI * 2 * i) / count + (Math.random() - 0.5) * 0.1
      const speed = (2.8 + Math.random() * 4.4) * scale
      addSpark({
        x,
        y,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed - 0.45,
        drag: 0.962,
        gravity: 0.092,
        decay: 0.011 + Math.random() * 0.006,
        size: 2.3 + Math.random() * 1.0,
        color: i % 3 === 0 ? theme.primary : '#D97706',
        tipColor: '#FEF3C7',
        tailScale: 7.4,
        twinkle: true,
        crackle: i % 8 === 0
      })
    }
    return
  }

  if (style === 'peony') {
    const outer = Math.round(42 * scale * density)
    for (let i = 0; i < outer; i += 1) {
      const angle = (Math.PI * 2 * i) / outer + (Math.random() - 0.5) * 0.08
      const speed = (4.5 + Math.random() * 2.0) * scale
      addSpark({
        x,
        y,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed,
        drag: 0.952,
        gravity: 0.058,
        decay: 0.014 + Math.random() * 0.008,
        size: 2.5 + Math.random() * 1.1,
        color: i % 5 === 0 ? theme.secondary : theme.primary,
        tipColor: theme.tip,
        tailScale: 5.8,
        twinkle: i % 2 === 0,
        crackle: i % 7 === 0
      })
    }
    const mid = Math.round(20 * scale * density)
    for (let i = 0; i < mid; i += 1) {
      const angle = (Math.PI * 2 * i) / mid + 0.05
      const speed = (2.3 + Math.random() * 0.8) * scale
      addSpark({
        x,
        y,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed,
        drag: 0.946,
        gravity: 0.044,
        decay: 0.017 + Math.random() * 0.008,
        size: 2.1 + Math.random() * 0.8,
        color: '#F59E0B',
        tipColor: '#FEF9C3',
        tailScale: 4.8,
        twinkle: true
      })
    }
    return
  }

  if (style === 'cluster') {
    const count = Math.round(48 * scale * density)
    for (let i = 0; i < count; i += 1) {
      const angle = Math.random() * Math.PI * 2
      const speed = (2.0 + Math.random() * 5.2) * scale
      addSpark({
        x,
        y,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed,
        drag: 0.948,
        gravity: 0.065,
        decay: 0.015 + Math.random() * 0.009,
        size: 2.2 + Math.random() * 1.2,
        color: i % 3 === 0 ? '#F59E0B' : i % 3 === 1 ? '#FF3B5C' : '#DC2626',
        tipColor: '#FFFBEB',
        tailScale: 5.2,
        twinkle: true,
        crackle: i % 6 === 0
      })
    }
    return
  }

  // 默认：饱满菊花大礼花
  const outer = Math.round(46 * scale * density)
  for (let i = 0; i < outer; i += 1) {
    const angle = (Math.PI * 2 * i) / outer + (Math.random() - 0.5) * 0.1
    const speed = (3.4 + Math.random() * 3.8) * scale
    addSpark({
      x,
      y,
      vx: Math.cos(angle) * speed,
      vy: Math.sin(angle) * speed,
      drag: 0.955,
      gravity: 0.06,
      decay: 0.013 + Math.random() * 0.008,
      size: 2.4 + Math.random() * 1.1,
      color: i % 4 === 0 ? theme.secondary : theme.primary,
      tipColor: theme.tip,
      tailScale: 6.2,
      twinkle: Math.random() > 0.4,
      crackle: i % 8 === 0
    })
  }
  const inner = Math.round(16 * scale * density)
  for (let i = 0; i < inner; i += 1) {
    const angle = (Math.PI * 2 * i) / inner + Math.random() * 0.18
    const speed = (1.5 + Math.random() * 1.8) * scale
    addSpark({
      x,
      y,
      vx: Math.cos(angle) * speed,
      vy: Math.sin(angle) * speed,
      drag: 0.942,
      gravity: 0.042,
      decay: 0.018 + Math.random() * 0.009,
      size: 2.0 + Math.random() * 0.8,
      color: '#F59E0B',
      tipColor: '#FEF3C7',
      tailScale: 4.4,
      twinkle: true
    })
  }
}

const launchRocket = ({ sx, tx, ty, scale = 1, style = 'chrysanthemum', themeIdx, instant = false }) => {
  const targetX = vw * tx
  const targetY = vh * ty
  if (instant) {
    spawnBurst(targetX, targetY, scale, style, themeIdx)
    return
  }
  const startX = vw * sx
  const startY = vh * 0.98
  const durationFrames = 17 + Math.random() * 7
  const theme = pickTheme(themeIdx)
  rockets.push({
    x: startX,
    y: startY,
    vx: (targetX - startX) / durationFrames,
    vy: (targetY - startY) / durationFrames,
    remaining: durationFrames,
    scale,
    style,
    themeIdx,
    color: theme.primary
  })
}

const seedConfettiAndEmbers = () => {
  confetti = []
  embers = []
  const confettiCount = vw < 640 ? 22 : 42
  for (let i = 0; i < confettiCount; i += 1) {
    confetti.push({
      x: Math.random() * vw,
      y: -24 - Math.random() * vh * 0.55,
      vx: (Math.random() - 0.5) * 1.15,
      vy: 1.3 + Math.random() * 1.7,
      w: 6.5 + Math.random() * 5.5,
      h: 3.2 + Math.random() * 3,
      rot: Math.random() * Math.PI * 2,
      vrot: (Math.random() - 0.5) * 0.12,
      tilt: Math.random() * Math.PI * 2,
      vtilt: 0.08 + Math.random() * 0.1,
      color: CONFETTI_COLORS[i % CONFETTI_COLORS.length],
      alpha: 0.8 + Math.random() * 0.18
    })
  }

  const emberCount = vw < 640 ? 14 : 24
  for (let i = 0; i < emberCount; i += 1) {
    embers.push({
      x: vw * (0.14 + Math.random() * 0.72),
      y: vh * (0.24 + Math.random() * 0.66),
      vx: (Math.random() - 0.5) * 0.35,
      vy: -(0.4 + Math.random() * 0.65),
      size: 1.6 + Math.random() * 2.0,
      phase: Math.random() * Math.PI * 2,
      color: i % 2 === 0 ? '#F59E0B' : '#FF4D5A'
    })
  }
}

const renderFrame = (nowTs) => {
  if (!ctx || !visible.value) return

  // 基于真实时间差 dt（以 60fps 16.667ms 为 1.0 基准），杜绝帧率波动导致的拖沓慢动作
  const dt = lastFrameTs ? Math.min((nowTs - lastFrameTs) / 16.667, 2.2) : 1
  lastFrameTs = nowTs

  ctx.clearRect(0, 0, vw, vh)
  const globalFade = leaving.value ? 0.52 : 1

  // 1) 上升微光粒（无 save/restore）
  for (let i = 0; i < embers.length; i += 1) {
    const e = embers[i]
    e.x += (e.vx + Math.sin(e.phase) * 0.25) * dt
    e.y += e.vy * dt
    e.phase += 0.06 * dt
    ctx.globalAlpha = (0.35 + 0.45 * Math.abs(Math.sin(e.phase))) * globalFade
    ctx.fillStyle = e.color
    ctx.beginPath()
    ctx.arc(e.x, e.y, e.size, 0, Math.PI * 2)
    ctx.fill()
  }

  // 2) 立体翻飞暖红金彩屑（直接用旋转 cos/sin 绘多边形，比 save/translate/rotate/scale 更快）
  for (let i = 0; i < confetti.length; i += 1) {
    const c = confetti[i]
    c.x += (c.vx + Math.sin(c.tilt) * 0.45) * dt
    c.y += c.vy * dt
    c.rot += c.vrot * dt
    c.tilt += c.vtilt * dt
    if (c.y > vh * 0.88) {
      c.alpha = Math.max(0, c.alpha - 0.028 * dt)
    }
    if (c.alpha <= 0.01) continue

    const halfW = c.w * 0.5
    const halfH = c.h * 0.5 * Math.max(0.24, Math.abs(Math.cos(c.tilt)))
    const cos = Math.cos(c.rot)
    const sin = Math.sin(c.rot)
    const wx = halfW * cos
    const wy = halfW * sin
    const hx = -halfH * sin
    const hy = halfH * cos

    ctx.globalAlpha = c.alpha * globalFade
    ctx.fillStyle = c.color
    ctx.beginPath()
    ctx.moveTo(c.x - wx - hx, c.y - wy - hy)
    ctx.lineTo(c.x + wx - hx, c.y + wy - hy)
    ctx.lineTo(c.x + wx + hx, c.y + wy + hy)
    ctx.lineTo(c.x - wx + hx, c.y - wy + hy)
    ctx.closePath()
    ctx.fill()
  }

  // 3) 升空烟花流光（单条长尾线段，极速无卡顿）
  for (let i = rockets.length - 1; i >= 0; i -= 1) {
    const r = rockets[i]
    r.x += r.vx * dt
    r.y += r.vy * dt
    r.remaining -= dt

    const tailX = r.x - r.vx * 5.2
    const tailY = r.y - r.vy * 5.2
    ctx.globalAlpha = 0.85 * globalFade
    ctx.strokeStyle = r.color
    ctx.lineWidth = 2.6
    ctx.beginPath()
    ctx.moveTo(tailX, tailY)
    ctx.lineTo(r.x, r.y)
    ctx.stroke()

    ctx.fillStyle = '#F59E0B'
    ctx.beginPath()
    ctx.arc(r.x, r.y, 2.2, 0, Math.PI * 2)
    ctx.fill()

    if (r.remaining <= 0) {
      spawnBurst(r.x, r.y, r.scale, r.style, r.themeIdx)
      rockets.splice(i, 1)
    }
  }

  // 4) 绽放柔和暖光晕与细扩散圈（零 createRadialGradient，双层轻圆极速渲染）
  for (let i = flashes.length - 1; i >= 0; i -= 1) {
    const f = flashes[i]
    ctx.fillStyle = f.color
    ctx.globalAlpha = f.alpha * 0.24 * globalFade
    ctx.beginPath()
    ctx.arc(f.x, f.y, f.radius, 0, Math.PI * 2)
    ctx.fill()

    ctx.globalAlpha = f.alpha * 0.42 * globalFade
    ctx.beginPath()
    ctx.arc(f.x, f.y, f.radius * 0.45, 0, Math.PI * 2)
    ctx.fill()

    ctx.strokeStyle = f.ringColor
    ctx.lineWidth = 1.4
    ctx.globalAlpha = f.alpha * 0.48 * globalFade
    ctx.beginPath()
    ctx.arc(f.x, f.y, f.radius * 0.85, 0, Math.PI * 2)
    ctx.stroke()

    f.radius += (f.maxRadius - f.radius) * Math.min(1, 0.2 * dt)
    f.alpha -= 0.036 * dt
    if (f.alpha <= 0.01) {
      flashes.splice(i, 1)
    }
  }

  // 5) 长拖尾细丝烟花与耀眼星头（每颗火花仅 1 次路径 + 1 次星点，开销直降 25 倍）
  for (let i = sparks.length - 1; i >= 0; i -= 1) {
    const s = sparks[i]
    const dragPow = Math.pow(s.drag, dt)
    s.vx *= dragPow
    s.vy = s.vy * dragPow + s.gravity * dt
    s.x += s.vx * dt
    s.y += s.vy * dt
    s.alpha -= s.decay * dt

    if (s.alpha <= 0.02) {
      if (s.crackle && !leaving.value) {
        spawnMiniCrackle(s.x, s.y, s.color)
      }
      sparks.splice(i, 1)
      continue
    }

    // 用实时速度向量反推平滑长尾，天然顺滑且零数组分配
    const tailX = s.x - s.vx * s.tailScale
    const tailY = s.y - s.vy * s.tailScale
    const midX = (s.x + tailX) * 0.5
    const midY = (s.y + tailY) * 0.5

    const flicker = s.twinkle && s.alpha < 0.48 ? (Math.random() > 0.32 ? 1 : 0.38) : 1
    const baseAlpha = Math.max(0, s.alpha * flicker * globalFade)

    // 后半段细柔尾迹
    ctx.strokeStyle = s.color
    ctx.lineWidth = Math.max(1.0, s.size * 0.58)
    ctx.globalAlpha = baseAlpha * 0.45
    ctx.beginPath()
    ctx.moveTo(tailX, tailY)
    ctx.lineTo(midX, midY)
    ctx.stroke()

    // 前半段饱满亮芒
    ctx.lineWidth = s.size
    ctx.globalAlpha = baseAlpha * 0.94
    ctx.beginPath()
    ctx.moveTo(midX, midY)
    ctx.lineTo(s.x, s.y)
    ctx.stroke()

    // 亮金/暖白星头
    if (s.alpha > 0.3) {
      ctx.fillStyle = s.alpha > 0.55 ? s.tipColor : s.color
      ctx.globalAlpha = Math.min(1, baseAlpha * 1.1)
      ctx.beginPath()
      ctx.arc(s.x, s.y, s.size * 0.68, 0, Math.PI * 2)
      ctx.fill()
    }
  }

  // 6) 二次噼啪星雨闪粒
  for (let i = glints.length - 1; i >= 0; i -= 1) {
    const g = glints[i]
    g.x += g.vx * dt
    g.y += g.vy * dt
    g.vy += 0.045 * dt
    g.alpha -= g.decay * dt
    if (g.alpha <= 0.02) {
      glints.splice(i, 1)
      continue
    }
    ctx.globalAlpha = g.alpha * globalFade
    ctx.fillStyle = g.color
    ctx.beginPath()
    ctx.arc(g.x, g.y, g.size, 0, Math.PI * 2)
    ctx.fill()
  }

  ctx.globalAlpha = 1
  rafId = window.requestAnimationFrame(renderFrame)
}

const cleanup = () => {
  if (rafId) {
    window.cancelAnimationFrame(rafId)
    rafId = null
  }
  lastFrameTs = 0
  clearTimeout(dismissTimer)
  clearTimeout(unmountTimer)
  while (waveTimers.length) {
    clearTimeout(waveTimers.pop())
  }
  window.removeEventListener('resize', resizeCanvas)
  rockets = []
  sparks = []
  glints = []
  flashes = []
  confetti = []
  embers = []
}

const dismiss = () => {
  if (!visible.value || leaving.value) return
  leaving.value = true
  clearTimeout(dismissTimer)
  unmountTimer = setTimeout(() => {
    visible.value = false
    leaving.value = false
    entering.value = false
    cleanup()
  }, config.fadeOutMs)
}

const startShow = () => {
  visible.value = true
  leaving.value = false
  lastFrameTs = 0

  nextTick(() => {
    requestAnimationFrame(() => {
      entering.value = true
    })

    if (!prefersReducedMotion()) {
      resizeCanvas()
      window.addEventListener('resize', resizeCanvas)
      seedConfettiAndEmbers()

      // 18 朵多波次丰沛礼花编排（开场零延迟瞬发 3 朵 + 连续高潮齐射 + 垂柳金雨收尾）
      const schedule = [
        { delay: 30, tx: 0.19, ty: 0.24, scale: 1.15, style: 'chrysanthemum', themeIdx: 0, instant: true },
        { delay: 100, tx: 0.81, ty: 0.22, scale: 1.15, style: 'peony', themeIdx: 1, instant: true },
        { delay: 190, tx: 0.5, ty: 0.16, scale: 1.28, style: 'willow', themeIdx: 4, instant: true },

        { delay: 120, sx: 0.12, tx: 0.14, ty: 0.42, scale: 0.98, style: 'cluster', themeIdx: 2 },
        { delay: 220, sx: 0.88, tx: 0.86, ty: 0.4, scale: 1.0, style: 'chrysanthemum', themeIdx: 3 },
        { delay: 380, sx: 0.34, tx: 0.31, ty: 0.2, scale: 1.08, style: 'peony', themeIdx: 0 },
        { delay: 460, sx: 0.68, tx: 0.7, ty: 0.19, scale: 1.1, style: 'chrysanthemum', themeIdx: 1 },

        { delay: 780, sx: 0.22, tx: 0.24, ty: 0.3, scale: 1.18, style: 'willow', themeIdx: 4 },
        { delay: 860, sx: 0.78, tx: 0.76, ty: 0.29, scale: 1.18, style: 'peony', themeIdx: 0 },
        { delay: 980, sx: 0.5, tx: 0.48, ty: 0.17, scale: 1.32, style: 'chrysanthemum', themeIdx: 1 },
        { delay: 1160, sx: 0.14, tx: 0.16, ty: 0.54, scale: 0.92, style: 'cluster', themeIdx: 3 },
        { delay: 1250, sx: 0.86, tx: 0.84, ty: 0.52, scale: 0.94, style: 'cluster', themeIdx: 2 },

        { delay: 1580, sx: 0.36, tx: 0.33, ty: 0.24, scale: 1.12, style: 'peony', themeIdx: 0 },
        { delay: 1680, sx: 0.64, tx: 0.67, ty: 0.23, scale: 1.14, style: 'willow', themeIdx: 4 },
        { delay: 1920, sx: 0.2, tx: 0.22, ty: 0.36, scale: 1.05, style: 'chrysanthemum', themeIdx: 1 },
        { delay: 2040, sx: 0.8, tx: 0.78, ty: 0.35, scale: 1.06, style: 'chrysanthemum', themeIdx: 2 },
        { delay: 2300, sx: 0.52, tx: 0.52, ty: 0.19, scale: 1.25, style: 'willow', themeIdx: 0 },
        { delay: 2450, sx: 0.42, tx: 0.39, ty: 0.28, scale: 1.0, style: 'cluster', themeIdx: 3 }
      ]

      schedule.forEach((item) => {
        const id = setTimeout(() => {
          if (visible.value && !leaving.value) {
            launchRocket(item)
          }
        }, item.delay)
        waveTimers.push(id)
      })

      rafId = window.requestAnimationFrame(renderFrame)
    }

    const totalMs = prefersReducedMotion() ? 2200 : config.durationMs
    dismissTimer = setTimeout(dismiss, totalMs)
  })
}

onMounted(() => {
  const forcePreview = route.query.previewNewYear === '1'
  const accountKey = userStore.userInfo?.userId || userStore.userInfo?.chatNumber || 'user'

  if (forcePreview) {
    startShow()
    return
  }

  if (!isNewYearFestivalActive()) return
  if (hasSeenFestivalThisSession(accountKey)) return

  markFestivalSeenThisSession(accountKey)
  startShow()
})

onBeforeUnmount(cleanup)
</script>

<style scoped>
.ny-overlay {
  position: fixed;
  inset: 0;
  z-index: 3000;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 248, 244, 0.24);
  cursor: pointer;
  user-select: none;
  opacity: 0;
  will-change: opacity;
  transition: opacity 0.36s ease;
}

.ny-overlay.is-entering {
  opacity: 1;
}

.ny-overlay.is-leaving {
  opacity: 0;
  transition: opacity 0.78s cubic-bezier(0.4, 0, 0.2, 1);
}

.ny-canvas {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.ny-center-stage {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 28px 42px;
  transform: translateY(18px) scale(0.92);
  opacity: 0;
  will-change: transform, opacity;
  transition: transform 0.62s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.5s ease;
}

.ny-overlay.is-entering .ny-center-stage {
  transform: translateY(0) scale(1);
  opacity: 1;
}

.ny-overlay.is-leaving .ny-center-stage {
  transform: translateY(-22px) scale(0.98);
  opacity: 0;
  transition: transform 0.72s cubic-bezier(0.4, 0, 0.2, 1), opacity 0.68s ease;
}

.ny-halo {
  position: absolute;
  inset: -44px -72px;
  z-index: -1;
  border-radius: 50%;
  background: radial-gradient(
    ellipse at center,
    rgba(255, 246, 241, 0.94) 0%,
    rgba(255, 241, 235, 0.74) 44%,
    rgba(255, 248, 245, 0) 74%
  );
  pointer-events: none;
}

.ny-eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 14px;
  border-radius: 99px;
  background: rgba(229, 57, 53, 0.11);
  border: 1px solid rgba(229, 57, 53, 0.24);
  color: #cf2e2a;
  font-size: 12.5px;
  font-weight: 700;
  letter-spacing: 0.12em;
  margin-bottom: 10px;
}

.ny-star {
  width: 11px;
  height: 11px;
  color: #f59e0b;
  animation: nyStarPulse 1.5s ease-in-out infinite;
}

.ny-year-wrap {
  line-height: 1;
  margin-bottom: 8px;
}

.ny-year {
  display: inline-block;
  font-family: var(--zl-font-latin, 'Inter', 'Segoe UI', sans-serif);
  font-size: clamp(64px, 9.5vw, 102px);
  font-weight: 900;
  letter-spacing: 0.04em;
  color: #dc2626;
  text-shadow:
    0 3px 0 rgba(245, 158, 11, 0.3),
    0 12px 28px rgba(229, 57, 53, 0.24);
  animation: nyGentleFloat 2.8s ease-in-out infinite;
}

.ny-headline-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.ny-ornament {
  width: 30px;
  height: 1.5px;
  background: rgba(245, 158, 11, 0.72);
  border-radius: 2px;
}

.ny-headline {
  margin: 0;
  font-family: 'STKaiti', 'KaiTi', 'Songti SC', 'Noto Serif SC', serif;
  font-size: clamp(30px, 4.4vw, 44px);
  font-weight: 700;
  letter-spacing: 0.22em;
  padding-left: 0.22em;
  color: #b91c1c;
  text-shadow: 0 2px 14px rgba(255, 255, 255, 0.92);
}

.ny-subtitle {
  margin: 12px 0 0;
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: #7c4a42;
}

.ny-mini-plane {
  width: 17px;
  height: 14px;
  color: #ea580c;
  transform: rotate(-8deg);
  flex-shrink: 0;
}

.ny-skip-btn {
  position: fixed;
  right: 26px;
  bottom: 24px;
  z-index: 3;
  border: 1px solid rgba(185, 28, 28, 0.2);
  background: rgba(255, 253, 250, 0.92);
  color: #8c5a52;
  font-size: 12px;
  font-weight: 600;
  padding: 5px 12px;
  border-radius: 99px;
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s, border-color 0.15s;
}

.ny-skip-btn:hover {
  background: #ffffff;
  border-color: rgba(229, 57, 53, 0.45);
  color: #cf2e2a;
}

@keyframes nyGentleFloat {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-4px);
  }
}

@keyframes nyStarPulse {
  0%,
  100% {
    opacity: 0.72;
    transform: scale(0.92);
  }
  50% {
    opacity: 1;
    transform: scale(1.16);
  }
}

@media (max-width: 640px) {
  .ny-center-stage {
    padding: 20px 24px;
  }
  .ny-ornament {
    width: 18px;
  }
  .ny-skip-btn {
    right: 16px;
    bottom: 16px;
  }
}
</style>
