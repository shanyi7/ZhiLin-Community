// 知趣社区 · 手绘线条简笔风专属表情、全端兼容经典 Emoji、颜文字与大图贴纸库

const INK = '#1E293B'
const PAPER = '#FFFDF7'
const BLUE = '#1677FF'
const BLUE_SOFT = '#DCEBFF'
const BLUSH = '#FDA4AF'
const CORAL = '#FB7185'
const YELLOW = '#FDE68A'

// 轻微有机手绘感团子轮廓（避免冰冷正圆，带手账笔触呼吸感）
const MOCHI_BODY = `<path d="M18.2 5.4 C25.6 5.1, 31.1 10.6, 30.8 18.2 C30.5 25.8, 25.3 30.8, 17.8 30.6 C10.4 30.4, 5.2 25.5, 5.4 18.0 C5.6 10.4, 10.8 5.7, 18.2 5.4 Z" fill="${PAPER}" stroke="${INK}" stroke-width="2.05" stroke-linecap="round" stroke-linejoin="round"/>`

const CHEEKS = `<path d="M8.6 20.6 C9.6 19.9, 10.8 20.0, 11.7 20.6" stroke="${BLUSH}" stroke-width="2.2" stroke-linecap="round"/><path d="M24.3 20.6 C25.2 20.0, 26.4 19.9, 27.4 20.6" stroke="${BLUSH}" stroke-width="2.2" stroke-linecap="round"/>`

const wrapSvg = (inner) =>
  `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 36 36" fill="none">${inner}</svg>`

const toSvgDataUri = (svg) => `data:image/svg+xml;utf8,${encodeURIComponent(svg)}`

const RAW_ZHIQU_EMOJIS = [
  {
    code: '[开心]',
    name: '开心',
    keywords: '开心 笑 快乐 高兴 happy',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <path d="M10.8 16.4 C11.8 14.3, 14.2 14.3, 15.1 16.4" stroke="${INK}" stroke-width="2.1" stroke-linecap="round"/>
      <path d="M20.9 16.4 C21.8 14.3, 24.2 14.3, 25.2 16.4" stroke="${INK}" stroke-width="2.1" stroke-linecap="round"/>
      <path d="M13.6 21.8 C15.4 25.2, 20.6 25.2, 22.4 21.8" stroke="${INK}" stroke-width="2.05" stroke-linecap="round"/>
      <path d="M29.4 7.4 Q29.4 9.6 31.6 9.6 Q29.4 9.6 29.4 11.8 Q29.4 9.6 27.2 9.6 Q29.4 9.6 29.4 7.4 Z" fill="${BLUE}"/>
    `)
  },
  {
    code: '[笑哭]',
    name: '笑哭',
    keywords: '笑哭 哈哈 破涕 搞笑 lol',
    svg: wrapSvg(`
      ${MOCHI_BODY}
      <path d="M10.2 14.6 L14.6 16.6 L10.6 18.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M25.8 14.6 L21.4 16.6 L25.4 18.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M13.2 21.5 C15.0 26.0, 21.0 26.0, 22.8 21.5 Z" fill="#FFE4E6" stroke="${INK}" stroke-width="1.95" stroke-linejoin="round"/>
      <path d="M7.6 19.2 C5.6 20.8, 5.1 22.6, 6.2 23.6 C7.3 24.5, 9.0 23.4, 8.7 21.2 Z" fill="${BLUE_SOFT}" stroke="${BLUE}" stroke-width="1.5" stroke-linejoin="round"/>
      <path d="M28.4 19.2 C30.4 20.8, 30.9 22.6, 29.8 23.6 C28.7 24.5, 27.0 23.4, 27.3 21.2 Z" fill="${BLUE_SOFT}" stroke="${BLUE}" stroke-width="1.5" stroke-linejoin="round"/>
    `)
  },
  {
    code: '[狗头]',
    name: '狗头',
    keywords: '狗头 保命 滑稽 柴犬 doge',
    svg: wrapSvg(`
      <path d="M8.6 13.5 L6.8 6.4 C8.8 6.2, 11.4 7.8, 13.4 9.6" fill="#FDE68A" stroke="${INK}" stroke-width="2.0" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M27.4 13.5 L29.2 6.4 C27.2 6.2, 24.6 7.8, 22.6 9.6" fill="#FDE68A" stroke="${INK}" stroke-width="2.0" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M18 8.2 C25.2 8.2, 30.2 13.0, 29.8 19.6 C29.4 26.4, 24.6 30.4, 18 30.4 C11.4 30.4, 6.6 26.4, 6.2 19.6 C5.8 13.0, 10.8 8.2, 18 8.2 Z" fill="#FEF3C7" stroke="${INK}" stroke-width="2.05" stroke-linejoin="round"/>
      <path d="M12.2 21.4 C13.2 18.6, 22.8 18.6, 23.8 21.4 C24.6 24.2, 22.4 28.4, 18 28.4 C13.6 28.4, 11.4 24.2, 12.2 21.4 Z" fill="${PAPER}"/>
      <ellipse cx="13.2" cy="16.4" rx="2.7" ry="1.9" fill="#FFFFFF" stroke="${INK}" stroke-width="1.5"/>
      <circle cx="14.5" cy="16.4" r="1.2" fill="${INK}"/>
      <ellipse cx="22.8" cy="16.4" rx="2.7" ry="1.9" fill="#FFFFFF" stroke="${INK}" stroke-width="1.5"/>
      <circle cx="24.1" cy="16.4" r="1.2" fill="${INK}"/>
      <ellipse cx="18" cy="21.0" rx="2.0" ry="1.3" fill="${INK}"/>
      <path d="M14.4 24.3 C16.6 25.5, 19.6 25.4, 22.4 23.7" stroke="${INK}" stroke-width="1.85" stroke-linecap="round"/>
    `)
  },
  {
    code: '[吃瓜]',
    name: '吃瓜',
    keywords: '吃瓜 围观 西瓜 看戏',
    svg: wrapSvg(`
      <path d="M18.0 5.4 C25.0 5.2, 30.2 10.2, 30.0 17.4 C29.8 23.6, 25.2 27.6, 18.0 27.6 C10.8 27.6, 6.2 23.6, 6.0 17.4 C5.8 10.2, 11.0 5.6, 18.0 5.4 Z" fill="${PAPER}" stroke="${INK}" stroke-width="2.0"/>
      <circle cx="13.2" cy="13.8" r="1.55" fill="${INK}"/>
      <circle cx="22.8" cy="13.8" r="1.55" fill="${INK}"/>
      <path d="M7.2 21.8 L28.8 21.8 C27.4 29.0, 23.0 32.0, 18.0 32.0 C13.0 32.0, 8.6 29.0, 7.2 21.8 Z" fill="${CORAL}" stroke="${INK}" stroke-width="1.95" stroke-linejoin="round"/>
      <path d="M8.6 26.6 C11.4 30.6, 14.6 32.0, 18.0 32.0 C21.4 32.0, 24.6 30.6, 27.4 26.6" stroke="#22C55E" stroke-width="2.8" stroke-linecap="round"/>
      <path d="M7.2 21.8 L28.8 21.8 C27.4 29.0, 23.0 32.0, 18.0 32.0 C13.0 32.0, 8.6 29.0, 7.2 21.8 Z" fill="none" stroke="${INK}" stroke-width="1.9" stroke-linejoin="round"/>
      <circle cx="14.2" cy="24.8" r="0.95" fill="${INK}"/>
      <circle cx="18.0" cy="25.6" r="0.95" fill="${INK}"/>
      <circle cx="21.8" cy="24.8" r="0.95" fill="${INK}"/>
    `)
  },
  {
    code: '[星星眼]',
    name: '星星眼',
    keywords: '星星眼 崇拜 哇塞 惊艳 喜欢',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <path d="M13.0 12.6 Q13.0 16.0 16.4 16.0 Q13.0 16.0 13.0 19.4 Q13.0 16.0 9.6 16.0 Q13.0 16.0 13.0 12.6 Z" fill="${BLUE}" stroke="${INK}" stroke-width="1.15" stroke-linejoin="round"/>
      <path d="M23.0 12.6 Q23.0 16.0 26.4 16.0 Q23.0 16.0 23.0 19.4 Q23.0 16.0 19.6 16.0 Q23.0 16.0 23.0 12.6 Z" fill="${BLUE}" stroke="${INK}" stroke-width="1.15" stroke-linejoin="round"/>
      <path d="M14.2 22.8 C15.6 25.4, 20.4 25.4, 21.8 22.8" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
    `)
  },
  {
    code: '[捂脸]',
    name: '捂脸',
    keywords: '捂脸 破涕 尴尬 笑死 害羞',
    svg: wrapSvg(`
      ${MOCHI_BODY}
      <path d="M21.0 14.8 C22.2 13.6, 24.4 13.8, 25.4 15.2" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <circle cx="23.2" cy="17.2" r="1.4" fill="${INK}"/>
      <path d="M19.8 22.4 C21.4 23.6, 23.6 23.2, 24.6 21.6" stroke="${INK}" stroke-width="1.85" stroke-linecap="round"/>
      <path d="M27.6 18.6 C29.2 19.8, 29.4 21.4, 28.4 22.0 C27.4 22.6, 26.2 21.5, 26.6 19.8 Z" fill="${BLUE_SOFT}" stroke="${BLUE}" stroke-width="1.4"/>
      <path d="M8.8 26.2 C7.8 22.0, 8.6 15.2, 11.4 13.4 C12.4 12.8, 13.6 13.8, 13.4 15.4 L14.4 13.2 C15.6 12.6, 16.8 13.8, 16.2 15.8 L17.4 14.2 C18.6 14.2, 19.2 15.8, 18.2 18.4 C17.4 21.0, 16.6 24.8, 14.2 26.8 Z" fill="#FFE4E6" stroke="${INK}" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round"/>
    `)
  },
  {
    code: '[比心]',
    name: '比心',
    keywords: '比心 爱心 喜欢 甜 暖心 love',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <path d="M11.0 16.4 C12.0 14.6, 14.2 14.6, 15.0 16.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M20.4 16.4 C21.2 14.6, 23.4 14.6, 24.4 16.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M14.8 22.0 C16.4 23.6, 19.0 23.6, 20.6 22.0" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M27.8 10.6 C26.6 8.6, 23.6 9.4, 24.0 12.0 C24.4 14.4, 27.8 16.6, 27.8 16.6 C27.8 16.6, 31.2 14.4, 31.6 12.0 C32.0 9.4, 29.0 8.6, 27.8 10.6 Z" fill="${CORAL}" stroke="${INK}" stroke-width="1.6" stroke-linejoin="round"/>
    `)
  },
  {
    code: '[赞]',
    name: '赞',
    keywords: '赞 点赞 牛 厉害 棒棒 666 ok',
    svg: wrapSvg(`
      <path d="M12.6 17.6 L16.2 9.4 C17.0 7.6, 19.8 7.8, 20.2 10.0 L19.8 14.6 L26.4 14.6 C28.6 14.6, 29.8 16.6, 29.0 18.8 L27.0 25.4 C26.4 27.4, 24.6 28.6, 22.4 28.6 L12.6 28.6 Z" fill="${PAPER}" stroke="${INK}" stroke-width="2.05" stroke-linecap="round" stroke-linejoin="round"/>
      <rect x="6.4" y="16.8" width="6.2" height="12.0" rx="2.4" fill="${BLUE_SOFT}" stroke="${INK}" stroke-width="2.0"/>
      <path d="M10.4 8.6 L8.6 6.4 M23.4 8.2 L25.6 6.4 M28.6 10.8 L31.2 10.0" stroke="${BLUE}" stroke-width="2.0" stroke-linecap="round"/>
    `)
  },
  {
    code: '[打call]',
    name: '打call',
    keywords: '打call 应援 加油 冲 欢呼',
    svg: wrapSvg(`
      <path d="M18.0 9.2 C23.8 9.0, 28.0 13.4, 27.8 19.4 C27.6 25.4, 23.4 29.4, 18.0 29.2 C12.6 29.0, 8.4 25.2, 8.2 19.4 C8.0 13.4, 12.2 9.4, 18.0 9.2 Z" fill="${PAPER}" stroke="${INK}" stroke-width="2.0"/>
      <path d="M12.4 17.6 C13.2 15.8, 15.2 15.8, 15.8 17.6" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M20.2 17.6 C20.8 15.8, 22.8 15.8, 23.6 17.6" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M15.0 22.0 C16.4 24.4, 19.6 24.4, 21.0 22.0" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M4.6 9.0 L9.4 17.8" stroke="${INK}" stroke-width="4.4" stroke-linecap="round"/>
      <path d="M4.6 9.0 L9.4 17.8" stroke="${YELLOW}" stroke-width="2.4" stroke-linecap="round"/>
      <path d="M31.4 9.0 L26.6 17.8" stroke="${INK}" stroke-width="4.4" stroke-linecap="round"/>
      <path d="M31.4 9.0 L26.6 17.8" stroke="${CORAL}" stroke-width="2.4" stroke-linecap="round"/>
      <path d="M18.0 3.6 L18.0 6.2 M13.4 5.2 L14.6 7.0 M22.6 5.2 L21.4 7.0" stroke="#F59E0B" stroke-width="1.9" stroke-linecap="round"/>
    `)
  },
  {
    code: '[摸鱼]',
    name: '摸鱼',
    keywords: '摸鱼 咸鱼 划水 放松 躺平',
    svg: wrapSvg(`
      <path d="M18.0 5.6 C24.6 5.4, 29.6 9.8, 29.4 16.4 C29.2 22.0, 24.8 25.8, 18.0 25.8 C11.2 25.8, 6.8 22.0, 6.6 16.4 C6.4 9.8, 11.4 5.8, 18.0 5.6 Z" fill="${PAPER}" stroke="${INK}" stroke-width="2.0"/>
      <path d="M11.6 13.8 L15.4 13.8 M20.6 13.8 L24.4 13.8" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M15.8 18.2 C17.0 19.2, 19.0 19.2, 20.2 18.2" stroke="${INK}" stroke-width="1.85" stroke-linecap="round"/>
      <path d="M8.8 26.8 C12.4 22.2, 20.8 22.2, 24.4 26.8 C20.8 31.2, 12.4 31.2, 8.8 26.8 Z" fill="${BLUE_SOFT}" stroke="${INK}" stroke-width="1.95" stroke-linejoin="round"/>
      <path d="M24.2 26.8 L29.4 23.4 L28.4 30.2 Z" fill="${BLUE_SOFT}" stroke="${INK}" stroke-width="1.9" stroke-linejoin="round"/>
      <circle cx="13.2" cy="26.2" r="1.15" fill="${INK}"/>
      <path d="M17.2 25.2 C18.2 26.2, 18.2 27.6, 17.2 28.4" stroke="${BLUE}" stroke-width="1.5" stroke-linecap="round"/>
    `)
  },
  {
    code: '[破防]',
    name: '破防',
    keywords: '破防 大哭 泪目 哭哭 委屈 cry',
    svg: wrapSvg(`
      ${MOCHI_BODY}
      <path d="M11.0 15.6 C12.2 14.4, 14.0 14.4, 15.0 15.6" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M21.0 15.6 C22.0 14.4, 23.8 14.4, 25.0 15.6" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M11.2 17.4 L11.2 28.8 M13.8 17.4 L13.8 29.2" stroke="${BLUE}" stroke-width="2.2" stroke-linecap="round"/>
      <path d="M22.2 17.4 L22.2 29.2 M24.8 17.4 L24.8 28.8" stroke="${BLUE}" stroke-width="2.2" stroke-linecap="round"/>
      <path d="M15.4 24.4 C16.8 22.0, 19.2 22.0, 20.6 24.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
    `)
  },
  {
    code: '[社死]',
    name: '社死',
    keywords: '社死 晕 尬住 灵魂出窍 尴尬',
    svg: wrapSvg(`
      ${MOCHI_BODY}
      <path d="M10.4 7.8 L10.4 11.4 M13.8 7.0 L13.8 11.0 M17.2 6.8 L17.2 10.6" stroke="${BLUE}" stroke-width="1.65" stroke-linecap="round"/>
      <path d="M11.0 15.8 C12.4 14.4, 14.8 15.2, 14.2 17.0 C13.6 18.4, 11.8 17.8, 12.6 16.4" stroke="${INK}" stroke-width="1.8" stroke-linecap="round"/>
      <path d="M21.4 15.8 C22.8 14.4, 25.2 15.2, 24.6 17.0 C24.0 18.4, 22.2 17.8, 23.0 16.4" stroke="${INK}" stroke-width="1.8" stroke-linecap="round"/>
      <path d="M13.8 23.2 C15.2 21.8, 16.8 24.4, 18.2 23.0 C19.6 21.6, 21.0 24.2, 22.4 22.8" stroke="${INK}" stroke-width="1.9" stroke-linecap="round"/>
      <path d="M28.4 10.2 C29.8 11.8, 29.8 13.6, 28.4 14.0 C27.0 14.4, 26.8 12.4, 28.4 10.2 Z" fill="${BLUE_SOFT}" stroke="${BLUE}" stroke-width="1.45"/>
    `)
  },
  {
    code: '[暗中观察]',
    name: '暗中观察',
    keywords: '暗中观察 偷看 窥屏 探头',
    svg: wrapSvg(`
      <path d="M9.0 24.4 C8.6 15.8, 12.6 10.2, 18.2 10.0 C23.8 9.8, 27.6 15.4, 27.2 24.4 Z" fill="${PAPER}" stroke="${INK}" stroke-width="2.0" stroke-linejoin="round"/>
      <ellipse cx="14.2" cy="18.2" rx="2.6" ry="2.2" fill="#FFFFFF" stroke="${INK}" stroke-width="1.6"/>
      <circle cx="15.2" cy="18.2" r="1.2" fill="${INK}"/>
      <ellipse cx="22.0" cy="18.2" rx="2.6" ry="2.2" fill="#FFFFFF" stroke="${INK}" stroke-width="1.6"/>
      <circle cx="23.0" cy="18.2" r="1.2" fill="${INK}"/>
      <path d="M5.4 24.6 L30.8 24.6 L30.8 30.2 L5.4 30.2 Z" fill="${BLUE_SOFT}" stroke="${INK}" stroke-width="2.0" stroke-linejoin="round"/>
      <path d="M11.0 24.6 C11.4 22.8, 13.4 22.8, 13.8 24.6 M22.4 24.6 C22.8 22.8, 24.8 22.8, 25.2 24.6" fill="${PAPER}" stroke="${INK}" stroke-width="1.8" stroke-linecap="round"/>
    `)
  },
  {
    code: '[贴贴]',
    name: '贴贴',
    keywords: '贴贴 蹭蹭 亲亲 可爱 闺蜜 朋友',
    svg: wrapSvg(`
      <path d="M13.2 14.2 C18.2 14.0, 21.6 17.6, 21.4 22.8 C21.2 27.8, 17.8 30.8, 13.0 30.6 C8.2 30.4, 5.2 27.2, 5.4 22.4 C5.6 17.4, 8.6 14.4, 13.2 14.2 Z" fill="${PAPER}" stroke="${INK}" stroke-width="1.95"/>
      <path d="M23.0 14.2 C27.8 14.4, 30.8 17.6, 30.6 22.6 C30.4 27.4, 27.4 30.6, 22.6 30.6 C18.2 30.6, 15.2 27.6, 15.4 22.6 C15.6 17.4, 18.6 14.0, 23.0 14.2 Z" fill="#F0F7FF" stroke="${INK}" stroke-width="1.95"/>
      <path d="M9.6 21.6 C10.4 20.2, 12.2 20.2, 13.0 21.6" stroke="${INK}" stroke-width="1.8" stroke-linecap="round"/>
      <path d="M22.8 21.6 C23.6 20.2, 25.4 20.2, 26.2 21.6" stroke="${INK}" stroke-width="1.8" stroke-linecap="round"/>
      <circle cx="15.2" cy="24.2" r="1.4" fill="${BLUSH}"/>
      <circle cx="20.6" cy="24.2" r="1.4" fill="${BLUSH}"/>
      <path d="M18.0 7.6 C16.8 5.6, 13.8 6.4, 14.2 9.0 C14.6 11.2, 18.0 13.4, 18.0 13.4 C18.0 13.4, 21.4 11.2, 21.8 9.0 C22.2 6.4, 19.2 5.6, 18.0 7.6 Z" fill="${CORAL}" stroke="${INK}" stroke-width="1.5" stroke-linejoin="round"/>
    `)
  },
  {
    code: '[疑惑]',
    name: '疑惑',
    keywords: '疑惑 问号 啥 思考 困惑 ?',
    svg: wrapSvg(`
      ${MOCHI_BODY}
      <path d="M10.8 13.4 L15.2 14.4" stroke="${INK}" stroke-width="1.9" stroke-linecap="round"/>
      <path d="M20.8 13.8 C22.0 12.4, 24.0 12.4, 25.2 13.6" stroke="${INK}" stroke-width="1.9" stroke-linecap="round"/>
      <circle cx="13.2" cy="17.2" r="1.55" fill="${INK}"/>
      <circle cx="22.8" cy="16.8" r="1.55" fill="${INK}"/>
      <path d="M15.6 23.4 C17.0 22.8, 19.2 22.4, 20.6 23.0" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M28.6 8.6 C28.6 6.8, 32.0 6.8, 32.0 8.8 C32.0 10.2, 30.2 10.6, 30.2 12.0" stroke="${BLUE}" stroke-width="2.0" stroke-linecap="round"/>
      <circle cx="30.2" cy="14.4" r="1.1" fill="${BLUE}"/>
    `)
  },
  {
    code: '[酷]',
    name: '酷',
    keywords: '酷 墨镜 帅 大佬 cool',
    svg: wrapSvg(`
      ${MOCHI_BODY}
      <path d="M8.6 15.0 L16.2 15.0 C16.6 18.6, 14.8 20.0, 12.4 20.0 C10.0 20.0, 8.2 18.4, 8.6 15.0 Z" fill="${INK}" stroke="${INK}" stroke-width="1.6" stroke-linejoin="round"/>
      <path d="M19.8 15.0 L27.4 15.0 C27.8 18.4, 26.0 20.0, 23.6 20.0 C21.2 20.0, 19.4 18.6, 19.8 15.0 Z" fill="${INK}" stroke="${INK}" stroke-width="1.6" stroke-linejoin="round"/>
      <path d="M16.2 16.2 L19.8 16.2 M6.2 15.6 L8.6 15.6 M27.4 15.6 L29.8 15.6" stroke="${INK}" stroke-width="1.9" stroke-linecap="round"/>
      <path d="M10.4 16.6 L12.2 18.2 M21.6 16.6 L23.4 18.2" stroke="#60A5FA" stroke-width="1.35" stroke-linecap="round"/>
      <path d="M14.8 23.8 C17.0 25.0, 19.8 24.6, 22.0 23.0" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
    `)
  },
  {
    code: '[发呆]',
    name: '发呆',
    keywords: '发呆 放空 呆滞 无语 懵',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <circle cx="13.2" cy="17.2" r="1.65" fill="${INK}"/>
      <circle cx="22.8" cy="17.2" r="1.65" fill="${INK}"/>
      <circle cx="18.0" cy="23.2" r="1.9" fill="#FFFFFF" stroke="${INK}" stroke-width="1.85"/>
      <circle cx="26.4" cy="7.8" r="1.15" fill="${BLUE}"/>
      <circle cx="29.4" cy="6.4" r="1.35" fill="${BLUE}"/>
      <circle cx="32.4" cy="5.2" r="1.15" fill="${BLUE}"/>
    `)
  },
  {
    code: '[加油]',
    name: '加油',
    keywords: '加油 冲鸭 努力 奋斗 考试 上岸',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <path d="M10.8 13.4 L15.2 15.0 M25.2 13.4 L20.8 15.0" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <circle cx="13.2" cy="17.4" r="1.5" fill="${INK}"/>
      <circle cx="22.8" cy="17.4" r="1.5" fill="${INK}"/>
      <path d="M14.6 22.8 C16.4 24.6, 19.6 24.6, 21.4 22.8" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M26.6 22.0 C26.6 19.4, 31.6 19.4, 31.6 22.2 C31.6 24.8, 30.8 26.8, 29.0 26.8 C27.2 26.8, 26.6 24.6, 26.6 22.0 Z" fill="${YELLOW}" stroke="${INK}" stroke-width="1.8"/>
      <path d="M28.6 15.6 L29.4 17.6 M32.0 17.2 L30.8 18.6" stroke="${CORAL}" stroke-width="1.8" stroke-linecap="round"/>
    `)
  },
  {
    code: '[撒花]',
    name: '撒花',
    keywords: '撒花 庆祝 恭喜 派对 礼花',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <path d="M11.0 16.4 C12.0 14.4, 14.2 14.4, 15.0 16.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M21.0 16.4 C21.8 14.4, 24.0 14.4, 25.0 16.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M14.4 21.8 C16.2 24.8, 19.8 24.8, 21.6 21.8" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <circle cx="6.2" cy="8.4" r="1.7" fill="${CORAL}"/>
      <circle cx="29.8" cy="8.0" r="1.7" fill="${BLUE}"/>
      <circle cx="31.2" cy="14.2" r="1.4" fill="#F59E0B"/>
      <circle cx="5.2" cy="14.8" r="1.4" fill="#10B981"/>
      <path d="M10.4 4.8 C11.8 3.6, 13.4 4.6, 13.0 6.2 M25.6 4.8 C24.2 3.6, 22.6 4.6, 23.0 6.2" stroke="${BLUE}" stroke-width="1.7" stroke-linecap="round"/>
    `)
  },
  {
    code: '[叹气]',
    name: '叹气',
    keywords: '叹气 累 疲惫 难过 算了 sigh',
    svg: wrapSvg(`
      ${MOCHI_BODY}
      <path d="M10.8 14.8 L15.2 13.6 M25.2 14.8 L20.8 13.6" stroke="${INK}" stroke-width="1.8" stroke-linecap="round"/>
      <path d="M11.2 17.6 C12.4 18.6, 14.2 18.6, 15.2 17.6" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M20.8 17.6 C21.8 18.6, 23.6 18.6, 24.8 17.6" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M15.4 23.8 C16.8 22.8, 19.2 22.8, 20.6 23.8" stroke="${INK}" stroke-width="1.9" stroke-linecap="round"/>
      <path d="M23.4 24.6 C25.4 24.6, 26.8 23.2, 28.4 23.6 C29.8 24.0, 29.8 26.0, 28.0 26.2" stroke="${BLUE}" stroke-width="1.75" stroke-linecap="round"/>
    `)
  },
  {
    code: '[生气]',
    name: '生气',
    keywords: '生气 气鼓鼓 哼 怒 炸毛 angry',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <path d="M10.6 14.0 L15.4 16.0 M25.4 14.0 L20.6 16.0" stroke="${INK}" stroke-width="2.1" stroke-linecap="round"/>
      <circle cx="13.2" cy="18.0" r="1.45" fill="${INK}"/>
      <circle cx="22.8" cy="18.0" r="1.45" fill="${INK}"/>
      <path d="M14.4 24.2 C16.2 22.2, 19.8 22.2, 21.6 24.2" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M26.6 7.8 C27.2 9.2, 28.2 9.6, 29.6 9.2 M30.4 11.4 C29.0 10.8, 28.4 11.4, 28.8 12.8" stroke="${CORAL}" stroke-width="1.8" stroke-linecap="round"/>
    `)
  },
  {
    code: '[抱抱]',
    name: '抱抱',
    keywords: '抱抱 安慰 温暖 拥抱 hug',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <path d="M11.6 15.8 C12.4 14.2, 14.4 14.2, 15.0 15.8" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M21.0 15.8 C21.6 14.2, 23.6 14.2, 24.4 15.8" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M15.4 20.6 C16.8 22.2, 19.2 22.2, 20.6 20.6" stroke="${INK}" stroke-width="1.9" stroke-linecap="round"/>
      <path d="M6.4 23.0 C8.2 21.4, 11.8 22.2, 13.4 24.6 C12.0 26.8, 8.8 26.8, 6.8 25.0" fill="${PAPER}" stroke="${INK}" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M29.6 23.0 C27.8 21.4, 24.2 22.2, 22.6 24.6 C24.0 26.8, 27.2 26.8, 29.2 25.0" fill="${PAPER}" stroke="${INK}" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"/>
    `)
  },
  {
    code: '[OK]',
    name: 'OK',
    keywords: 'ok 收到 好的 没问题 行 稳了',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <circle cx="13.0" cy="16.4" r="1.55" fill="${INK}"/>
      <path d="M20.8 16.4 C22.0 15.0, 24.0 15.0, 25.2 16.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M14.8 21.8 C16.4 23.8, 19.6 23.8, 21.2 21.8" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <circle cx="27.2" cy="25.2" r="4.6" fill="${BLUE_SOFT}" stroke="${INK}" stroke-width="1.8"/>
      <path d="M25.0 25.2 L26.6 26.8 L29.6 23.6" stroke="${BLUE}" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"/>
    `)
  },
  {
    code: '[奶茶]',
    name: '奶茶',
    keywords: '奶茶 快乐水 珍珠 干杯 喝茶 boba',
    svg: wrapSvg(`
      <path d="M19.8 5.0 L17.6 12.0" stroke="${BLUE}" stroke-width="2.4" stroke-linecap="round"/>
      <path d="M10.4 13.6 L25.6 13.6 L23.6 30.2 C23.4 31.2, 22.4 31.6, 21.2 31.6 L14.8 31.6 C13.6 31.6, 12.6 31.2, 12.4 30.2 Z" fill="#FEF3C7" stroke="${INK}" stroke-width="2.0" stroke-linejoin="round"/>
      <path d="M9.0 12.2 C9.0 11.2, 10.0 10.6, 11.2 10.6 L24.8 10.6 C26.0 10.6, 27.0 11.2, 27.0 12.2 C27.0 13.2, 26.0 13.8, 24.8 13.8 L11.2 13.8 C10.0 13.8, 9.0 13.2, 9.0 12.2 Z" fill="${PAPER}" stroke="${INK}" stroke-width="1.95"/>
      <path d="M11.6 18.6 C14.6 17.6, 21.4 19.6, 24.4 18.6" stroke="#D97706" stroke-width="1.6" stroke-linecap="round"/>
      <circle cx="15.2" cy="27.4" r="1.45" fill="${INK}"/>
      <circle cx="18.6" cy="28.2" r="1.45" fill="${INK}"/>
      <circle cx="21.4" cy="26.8" r="1.35" fill="${INK}"/>
      <circle cx="17.2" cy="24.6" r="1.25" fill="${INK}"/>
    `)
  },
  {
    code: '[咖啡]',
    name: '咖啡',
    keywords: '咖啡 续命 提神 熬夜 拿铁 coffee',
    svg: wrapSvg(`
      <path d="M13.2 8.2 C12.4 9.8, 14.2 10.8, 13.4 12.4 M18.6 7.4 C17.8 9.0, 19.6 10.0, 18.8 11.6" stroke="${BLUE}" stroke-width="1.75" stroke-linecap="round"/>
      <path d="M8.6 14.8 L23.6 14.8 L22.6 26.2 C22.2 28.8, 19.6 30.2, 16.1 30.2 C12.6 30.2, 10.0 28.8, 9.6 26.2 Z" fill="${PAPER}" stroke="${INK}" stroke-width="2.0" stroke-linejoin="round"/>
      <path d="M23.4 17.2 C27.2 17.0, 28.6 19.4, 28.0 21.8 C27.4 24.0, 25.0 24.8, 22.8 24.4" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M11.6 19.6 C14.6 18.8, 17.8 20.4, 20.6 19.6" stroke="#92400E" stroke-width="1.7" stroke-linecap="round"/>
      <path d="M7.6 31.4 L24.6 31.4" stroke="${INK}" stroke-width="1.9" stroke-linecap="round"/>
    `)
  },
  {
    code: '[纸飞机]',
    name: '纸飞机',
    keywords: '纸飞机 知趣 拾刻 灵感 寄出 传信',
    svg: wrapSvg(`
      <path d="M31.0 9.0 L13.8 18.0 L11.4 27.6 L18.2 22.4 L13.8 18.0 Z" fill="${BLUE_SOFT}" stroke="${BLUE}" stroke-width="1.95" stroke-linejoin="round"/>
      <path d="M31.0 9.0 L5.4 13.8 L13.8 18.0 L31.0 9.0 Z" fill="#FFFFFF" stroke="${BLUE}" stroke-width="1.95" stroke-linejoin="round"/>
      <path d="M31.0 9.0 L23.4 26.6 L18.2 22.4 L13.8 18.0 Z" fill="#F0F7FF" stroke="${BLUE}" stroke-width="1.95" stroke-linejoin="round"/>
      <path d="M4.6 25.8 C7.0 25.4, 8.8 24.4, 10.2 22.8" stroke="${BLUE}" stroke-width="1.65" stroke-dasharray="2.4 2.8" stroke-linecap="round"/>
    `)
  },
  {
    code: '[灵光一闪]',
    name: '灵光一闪',
    keywords: '灵光 灵感 脑洞 想法 灯泡 idea',
    svg: wrapSvg(`
      <path d="M18.0 9.0 C12.8 9.0, 9.6 12.6, 9.8 17.2 C10.0 20.6, 12.4 22.2, 13.8 24.8 L22.2 24.8 C23.6 22.2, 26.0 20.6, 26.2 17.2 C26.4 12.6, 23.2 9.0, 18.0 9.0 Z" fill="${YELLOW}" stroke="${INK}" stroke-width="2.0" stroke-linejoin="round"/>
      <path d="M14.4 28.0 L21.6 28.0 M15.6 30.8 L20.4 30.8" stroke="${INK}" stroke-width="2.0" stroke-linecap="round"/>
      <path d="M18.0 4.0 L18.0 6.2 M8.2 8.2 L9.8 9.8 M27.8 8.2 L26.2 9.8 M4.8 16.8 L7.0 16.8 M29.0 16.8 L31.2 16.8" stroke="${BLUE}" stroke-width="1.95" stroke-linecap="round"/>
    `)
  },
  {
    code: '[晚安]',
    name: '晚安',
    keywords: '晚安 睡觉 好梦 月亮 困了 sleep',
    svg: wrapSvg(`
      ${MOCHI_BODY}${CHEEKS}
      <path d="M11.0 17.4 C12.2 18.6, 14.0 18.6, 15.0 17.4" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M21.0 17.4 C22.0 18.6, 23.8 18.6, 25.0 17.4" stroke="${INK}" stroke-width="1.95" stroke-linecap="round"/>
      <path d="M16.2 22.6 C17.2 23.6, 18.8 23.6, 19.8 22.6" stroke="${INK}" stroke-width="1.85" stroke-linecap="round"/>
      <path d="M26.0 6.2 L30.4 6.2 L26.2 10.4 L30.6 10.4" stroke="${BLUE}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M21.8 4.4 L24.4 4.4 L22.0 6.8 L24.6 6.8" stroke="${BLUE}" stroke-width="1.45" stroke-linecap="round" stroke-linejoin="round"/>
    `)
  }
]

export const ZHIQU_EMOJIS = RAW_ZHIQU_EMOJIS.map((item) => ({
  ...item,
  src: toSvgDataUri(item.svg)
}))

export const ZHIQU_EMOJI_MAP = Object.fromEntries(
  ZHIQU_EMOJIS.map((item) => [item.code, item])
)

const escapeRegExp = (str) => str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')

export const ZHIQU_EMOJI_REGEX = new RegExp(
  `(${ZHIQU_EMOJIS.map((item) => escapeRegExp(item.code)).join('|')})`,
  'g'
)

/**
 * 将包含 [短码] 的纯文本安全拆分为文本段与表情段（无 v-html XSS 风险）
 */
export const parseRichTextTokens = (text) => {
  if (!text) return []
  const str = String(text)
  const parts = str.split(ZHIQU_EMOJI_REGEX)
  return parts
    .filter((part) => part !== '')
    .map((part, idx) => {
      const emoji = ZHIQU_EMOJI_MAP[part]
      if (emoji) {
        return { key: `e-${idx}-${emoji.code}`, type: 'emoji', emoji }
      }
      return { key: `t-${idx}`, type: 'text', value: part }
    })
}

// 严格剔除 Windows 10 缺字豆腐块（Unicode 13+），全端 100% 正常显示的经典 Emoji 分组
export const CLASSIC_EMOJI_GROUPS = [
  {
    id: 'faces',
    label: '表情情绪',
    items: [
      { char: '😀', keywords: '笑 开心' },
      { char: '😄', keywords: '大笑 高兴' },
      { char: '😁', keywords: '露齿笑 嘻嘻' },
      { char: '😆', keywords: '哈哈 乐' },
      { char: '😅', keywords: '汗 尴尬 笑' },
      { char: '😂', keywords: '笑哭 哈哈' },
      { char: '🤣', keywords: '笑死 满地打滚' },
      { char: '😊', keywords: '微笑 温柔' },
      { char: '😉', keywords: '眨眼 调皮' },
      { char: '🙂', keywords: '微笑 礼貌' },
      { char: '😍', keywords: '花痴 喜欢 爱' },
      { char: '🥰', keywords: '爱心 幸福 甜' },
      { char: '😘', keywords: '飞吻 亲亲' },
      { char: '😋', keywords: '好吃 美味 馋' },
      { char: '😜', keywords: '吐舌 搞怪' },
      { char: '😎', keywords: '酷 墨镜 帅' },
      { char: '🤩', keywords: '星星眼 惊艳' },
      { char: '🥳', keywords: '派对 庆祝 生日' },
      { char: '🤔', keywords: '思考 疑惑 想' },
      { char: '😮', keywords: '惊讶 哇' },
      { char: '😳', keywords: '脸红 害羞' },
      { char: '🥺', keywords: '委屈 拜托 可怜' },
      { char: '😭', keywords: '大哭 泪目' },
      { char: '😤', keywords: '哼 生气' },
      { char: '😴', keywords: '睡觉 困 晚安' },
      { char: '🤗', keywords: '拥抱 抱抱' },
      { char: '🤭', keywords: '偷笑 捂嘴' },
      { char: '🤫', keywords: '嘘 保密' }
    ]
  },
  {
    id: 'gestures',
    label: '手势心意',
    items: [
      { char: '👍', keywords: '赞 点赞 好' },
      { char: '👏', keywords: '鼓掌 棒' },
      { char: '🤝', keywords: '握手 合作 友好' },
      { char: '🙌', keywords: '欢呼 举手' },
      { char: '💪', keywords: '加油 力量 健身' },
      { char: '👌', keywords: 'ok 没问题' },
      { char: '✌️', keywords: '耶 胜利' },
      { char: '🤞', keywords: '好运 祈祷' },
      { char: '👋', keywords: '再见 你好 挥手' },
      { char: '🙏', keywords: '拜托 感谢 祈愿' },
      { char: '👀', keywords: '围观 看看 眼睛' },
      { char: '❤️', keywords: '爱心 红心 喜欢' },
      { char: '🧡', keywords: '橙心 温暖' },
      { char: '💛', keywords: '黄心 开心' },
      { char: '💙', keywords: '蓝心 知趣' },
      { char: '✨', keywords: '闪耀 星星 灵感' },
      { char: '🔥', keywords: '火 热议 爆' },
      { char: '💯', keywords: '满分 必须的' },
      { char: '🎉', keywords: '庆祝 撒花 恭喜' },
      { char: '💡', keywords: '灵感 想法 灯泡' }
    ]
  },
  {
    id: 'life',
    label: '校园美食',
    items: [
      { char: '☕', keywords: '咖啡 提神' },
      { char: '🍵', keywords: '茶 抹茶' },
      { char: '🍜', keywords: '拉面 吃面 干饭' },
      { char: '🥟', keywords: '饺子 冬至' },
      { char: '🍰', keywords: '蛋糕 甜品' },
      { char: '🍉', keywords: '西瓜 吃瓜' },
      { char: '🍓', keywords: '草莓 水果' },
      { char: '🍺', keywords: '干杯 啤酒' },
      { char: '📷', keywords: '拍照 摄影 相机' },
      { char: '🎨', keywords: '画画 手账 水彩' },
      { char: '🎸', keywords: '吉他 音乐' },
      { char: '🎧', keywords: '耳机 听歌' },
      { char: '🎮', keywords: '游戏 开黑' },
      { char: '📚', keywords: '学习 读书 校园' },
      { char: '🏀', keywords: '篮球 运动' },
      { char: '🏃', keywords: '跑步 健身' },
      { char: '🐶', keywords: '狗狗 柯基 宠物' },
      { char: '🐱', keywords: '猫咪 橘猫 吸猫' },
      { char: '🐼', keywords: '熊猫 可爱' },
      { char: '🦊', keywords: '狐狸' }
    ]
  },
  {
    id: 'nature',
    label: '光影符号',
    items: [
      { char: '🌞', keywords: '太阳 晴天 早安' },
      { char: '🌙', keywords: '月亮 晚安 夜晚' },
      { char: '⭐', keywords: '星星' },
      { char: '🌈', keywords: '彩虹 好运' },
      { char: '🌧️', keywords: '下雨 雨天' },
      { char: '❄️', keywords: '下雪 冬天 初雪' },
      { char: '🌸', keywords: '樱花 春天 花' },
      { char: '🍁', keywords: '枫叶 秋天' },
      { char: '🌿', keywords: '树叶 清新 自然' },
      { char: '🌊', keywords: '大海 海浪' },
      { char: '🚀', keywords: '火箭 起飞 冲' },
      { char: '⚡', keywords: '闪电 能量' },
      { char: '🎯', keywords: '目标 打卡' },
      { char: '📌', keywords: '置顶 图钉 标记' },
      { char: '✅', keywords: '完成 打卡 对勾' },
      { char: '🎈', keywords: '气球 快乐' }
    ]
  }
]

export const KAOMOJI_LIST = [
  { text: '(｡･ω･｡)', label: '卖萌', keywords: '卖萌 可爱 乖' },
  { text: 'ヽ(✿ﾟ▽ﾟ)ノ', label: '撒花', keywords: '撒花 开心 庆祝' },
  { text: '(≧▽≦)', label: '超开心', keywords: '开心 大笑' },
  { text: '╮(╯▽╰)╭', label: '无奈', keywords: '无奈 摊手 算了' },
  { text: '(´-ω-`)', label: '摸鱼', keywords: '摸鱼 放空 佛系' },
  { text: 'o(╥﹏╥)o', label: '泪目', keywords: '大哭 泪目 破防' },
  { text: '(ง •̀_•́)ง', label: '加油', keywords: '加油 冲鸭 努力' },
  { text: '(づ｡◕‿‿◕｡)づ', label: '抱抱', keywords: '抱抱 贴贴 温暖' },
  { text: '(=^･ω･^=)', label: '小猫', keywords: '猫 可爱' },
  { text: '(¬‿¬)', label: '滑稽', keywords: '滑稽 狗头 暗中观察' },
  { text: '(⊙_⊙;)', label: '惊呆', keywords: '惊讶 懵 社死' },
  { text: '(*^▽^*)', label: '微笑', keywords: '微笑 温柔' },
  { text: '(*ﾉωﾉ)', label: '害羞', keywords: '害羞 捂脸' },
  { text: '(๑•̀ㅂ•́)و✧', label: '稳了', keywords: '稳了 加油 冲' },
  { text: '(｡•́︿•̀｡)', label: '委屈', keywords: '委屈 难过' },
  { text: 'ヾ(≧▽≦*)o', label: '激动', keywords: '激动 开心 耶' },
  { text: '( •̀ ω •́ )✧', label: '得意', keywords: '得意 酷' },
  { text: '(:3[▓▓]', label: '晚安', keywords: '睡觉 晚安 躺平' },
  { text: '(￣▽￣)ノ', label: '打招呼', keywords: '你好 再见 挥手' },
  { text: '(╯°□°）╯︵ ┻━┻', label: '掀桌', keywords: '生气 崩溃 掀桌' }
]

// 私信专属：8 款手绘线条简笔风大图贴纸（由后端 /uploads/presets/stickers/ 提供静态资源）
export const ZHIQU_STICKERS = [
  { id: 'sticker-01', name: '收到！', keywords: '收到 ok 好的 稳了', url: '/uploads/presets/stickers/sticker-01.png' },
  { id: 'sticker-02', name: '太赞啦', keywords: '赞 厉害 棒 666', url: '/uploads/presets/stickers/sticker-02.png' },
  { id: 'sticker-03', name: '在摸鱼', keywords: '摸鱼 咸鱼 划水 躺平', url: '/uploads/presets/stickers/sticker-03.png' },
  { id: 'sticker-04', name: '一起吃瓜', keywords: '吃瓜 围观 西瓜', url: '/uploads/presets/stickers/sticker-04.png' },
  { id: 'sticker-05', name: '抱抱你', keywords: '抱抱 安慰 温暖', url: '/uploads/presets/stickers/sticker-05.png' },
  { id: 'sticker-06', name: '冲鸭！', keywords: '冲 加油 努力 纸飞机', url: '/uploads/presets/stickers/sticker-06.png' },
  { id: 'sticker-07', name: '贴贴~', keywords: '贴贴 比心 可爱', url: '/uploads/presets/stickers/sticker-07.png' },
  { id: 'sticker-08', name: '晚安好梦', keywords: '晚安 睡觉 月亮', url: '/uploads/presets/stickers/sticker-08.png' }
]

/**
 * 在 textarea/input 的当前光标位置插入表情文本，并返回更新后的字符串与新光标位置
 */
export const insertTextAtCursor = (inputRefOrEl, currentValue, snippet) => {
  const text = currentValue || ''
  const el = inputRefOrEl?.textarea || inputRefOrEl?.input || inputRefOrEl?.$el?.querySelector?.('textarea, input') || inputRefOrEl
  if (el && typeof el.selectionStart === 'number' && typeof el.selectionEnd === 'number') {
    const start = el.selectionStart
    const end = el.selectionEnd
    const nextValue = `${text.slice(0, start)}${snippet}${text.slice(end)}`
    const nextCursor = start + snippet.length
    return { value: nextValue, cursor: nextCursor, el }
  }
  const nextValue = `${text}${snippet}`
  return { value: nextValue, cursor: nextValue.length, el }
}
