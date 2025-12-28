import request from '../utils/request'

export const getOverview = () => {
  return request({
    url: '/statistics/overview',
    method: 'get'
  })
}

export const getPopularBooks = () => {
  return request({
    url: '/statistics/popular-books',
    method: 'get'
  })
}

export const getBorrowRanking = () => {
  return request({
    url: '/statistics/borrow-ranking',
    method: 'get'
  })
}

export const getUserActivity = () => {
  return request({
    url: '/statistics/user-activity',
    method: 'get'
  })
}