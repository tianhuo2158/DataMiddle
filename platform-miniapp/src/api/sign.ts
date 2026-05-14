import request from '../utils/request'

// 今日签到
export const signToday = () =>
  request({ url: '/mall/sign/today', method: 'POST' })

// 是否已签到
export const hasSignedToday = () =>
  request({ url: '/mall/sign/has-signed', showLoading: false })

// 月度签到日历
export const getSignCalendar = (year?: number, month?: number) => {
  let url = '/mall/sign/calendar'
  if (year && month) url += `?year=${year}&month=${month}`
  return request({ url })
}

// 连续签到天数
export const getContinuousDays = () =>
  request({ url: '/mall/sign/continuous-days', showLoading: false })
