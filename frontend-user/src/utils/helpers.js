// @/utils/helpers.js

/**
 * 时间格式化工具函数
 * @param {Date|number|string} input - 时间输入（支持时间戳、Date对象、ISO字符串）
 * @param {boolean} [showFullTime=false] - 是否显示完整时间
 * @returns {string} 格式化后的时间字符串
 */
export const formatTime = (input, showFullTime = false) => {
  if (input === null || input === undefined || input === '') return "无效时间";
  // 仅对不带 T/Z 的普通空格日期字符串做斜杠兼容，避免破坏标准 ISO-8601 字符串
  const normalized =
    typeof input === "string" && !input.includes("T") && !input.includes("Z")
      ? input.replace(/-/g, "/")
      : input;
  const date = new Date(normalized);

  if (isNaN(date)) return "无效时间";

  const now = new Date();
  const diff = now - date;

  // 时间间隔计算
  const minute = 60 * 1000;
  const hour = 60 * minute;
  const day = 24 * hour;

  // 相对时间判断
  if (diff < minute) {
    return "刚刚";
  } else if (diff < hour) {
    return `${Math.floor(diff / minute)}分钟前`;
  } else if (diff < day && !showFullTime) {
    return `${Math.floor(diff / hour)}小时前`;
  }

  // 完整显示模式：包含时分秒
  if (showFullTime) {
    const dateFormatter = new Intl.DateTimeFormat("zh-CN", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      hour12: false,
    });
    return dateFormatter.format(date);
  }

  // 简洁模式下：比较年份
  if (now.getFullYear() === date.getFullYear()) {
    // 同一年：MM-DD
    return date
      .toLocaleDateString("zh-CN", {
        month: "2-digit",
        day: "2-digit",
      })
      .replace(/\//g, "-");
  } else {
    // 跨年：YYYY-MM-DD
    return date
      .toLocaleDateString("zh-CN", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
      })
      .replace(/\//g, "-");
  }
};

/**
 * 数字缩写格式化
 * @param {number} num - 需要格式化的数字
 * @returns {string} 格式化后的字符串
 */
export const abbreviateNumber = (num) => {
  const value = Number(num);
  if (!Number.isFinite(value)) return "0";
  if (value < 1000) return value.toString();
  const units = ["K", "W", "M"]; // 千、万、百万
  const decimal = value < 10000 ? 1 : 0; // 万以下保留1位小数

  return value >= 1000000
    ? `${(value / 1000000).toFixed(decimal)}${units[2]}`
    : value >= 10000
    ? `${(value / 10000).toFixed(decimal)}${units[1]}`
    : `${(value / 1000).toFixed(decimal)}${units[0]}`;
};

/**
 * 防抖函数
 * @param {Function} func - 目标函数
 * @param {number} wait - 等待时间（毫秒）
 * @param {boolean} immediate - 是否立即执行
 */
export const debounce = (func, wait = 300, immediate = false) => {
  let timeout;
  return function (...args) {
    const context = this;
    const later = () => {
      timeout = null;
      if (!immediate) func.apply(context, args);
    };
    const callNow = immediate && !timeout;
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);
    if (callNow) func.apply(context, args);
  };
};

/**
 * 异步加载脚本
 * @param {string} url - 脚本URL
 * @returns {Promise<void>}
 */
export const loadScript = (url) => {
  return new Promise((resolve, reject) => {
    const script = document.createElement("script");
    script.src = url;
    script.onload = () => resolve();
    script.onerror = (err) => reject(err);
    document.head.appendChild(script);
  });
};
// 添加数字格式化方法
export const formatNumber = (num) => {
  const value = Number(num);
  if (!Number.isFinite(value)) return "0";
  if (value >= 1000000) {
    return (value / 1000000).toFixed(1) + "M";
  }
  if (value >= 1000) {
    return (value / 1000).toFixed(1) + "K";
  }
  return value.toString();
};
// 使用示例：
// import { formatTime, debounce } from '@/utils/helpers'
