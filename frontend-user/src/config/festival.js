/**
 * 节日临时惊喜特效配置（独立可开关，过有效期自动静默下线）
 */
export const NEW_YEAR_2027_FESTIVAL = {
  id: 'newyear_2027',
  enabled: true,
  // 2027 元旦首周（2027-01-01 00:00:00 ~ 2027-01-07 23:59:59, UTC+8）
  startTime: '2027-01-01T00:00:00+08:00',
  endTime: '2027-01-07T23:59:59+08:00',
  durationMs: 4600,
  fadeOutMs: 800,
  year: '2027',
  headline: '新年快乐',
  eyebrow: '2027 · 拾光启新',
  subtitle: '愿新岁常欢愉，万事皆胜意'
}

const SESSION_KEY_PREFIX = `zhiqu_festival_${NEW_YEAR_2027_FESTIVAL.id}_seen_`

export const isNewYearFestivalActive = (now = new Date()) => {
  if (!NEW_YEAR_2027_FESTIVAL.enabled) return false
  const ts = now.getTime()
  const start = new Date(NEW_YEAR_2027_FESTIVAL.startTime).getTime()
  const end = new Date(NEW_YEAR_2027_FESTIVAL.endTime).getTime()
  if (Number.isNaN(start) || Number.isNaN(end)) return false
  return ts >= start && ts <= end
}

const resolveKey = (accountKey) => `${SESSION_KEY_PREFIX}${accountKey || 'guest'}`

export const hasSeenFestivalThisSession = (accountKey) => {
  try {
    return sessionStorage.getItem(resolveKey(accountKey)) === '1'
  } catch {
    return false
  }
}

export const markFestivalSeenThisSession = (accountKey) => {
  try {
    sessionStorage.setItem(resolveKey(accountKey), '1')
  } catch {
    // 忽略隐私模式 storage 限制
  }
}

export const clearFestivalSessionFlags = () => {
  try {
    const keysToRemove = []
    for (let i = 0; i < sessionStorage.length; i += 1) {
      const key = sessionStorage.key(i)
      if (key && key.startsWith(SESSION_KEY_PREFIX)) {
        keysToRemove.push(key)
      }
    }
    keysToRemove.forEach((k) => sessionStorage.removeItem(k))
  } catch {
    // ignore
  }
}
