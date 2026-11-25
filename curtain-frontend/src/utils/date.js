/**
 * 全局时间格式化工具
 * 统一处理系统中所有时间格式
 */

/**
 * 格式化时间为指定格式
 * @param {string|Date|number} time - 时间值（字符串、Date对象或时间戳）
 * @param {string} format - 格式模板，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!time) return ''
  
  let date
  if (typeof time === 'string') {
    // 处理字符串格式的时间
    date = new Date(time.replace(/-/g, '/'))
  } else if (typeof time === 'number') {
    // 处理时间戳
    date = new Date(time)
  } else if (time instanceof Date) {
    date = time
  } else {
    return ''
  }

  // 检查日期是否有效
  if (isNaN(date.getTime())) return ''

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 格式化为日期（不含时间）
 * @param {string|Date|number} time - 时间值
 * @returns {string} 格式化后的日期字符串
 */
export function formatDate(time) {
  return formatTime(time, 'YYYY-MM-DD')
}

/**
 * 获取相对时间描述（如：3分钟前、2小时前）
 * @param {string|Date|number} time - 时间值
 * @returns {string} 相对时间描述
 */
export function timeAgo(time) {
  if (!time) return ''
  const date = new Date(typeof time === 'string' ? time.replace(/-/g, '/') : time)
  const now = new Date()
  const diff = (now - date) / 1000

  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  if (diff < 2592000) return Math.floor(diff / 86400) + '天前'
  return formatDate(time)
}
