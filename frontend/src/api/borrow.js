import request from '../utils/request'

export const borrowBook = (bookId) => {
  return request({
    url: `/borrow/${bookId}`,
    method: 'post'
  })
}

export const returnBook = (id) => {
  return request({
    url: `/borrow/${id}/return`,
    method: 'put'
  })
}

export const getMyBorrows = (params) => {
  return request({
    url: '/borrow/my-borrows',
    method: 'get',
    params
  })
}

export const getBorrowList = (params) => {
  return request({
    url: '/borrow/list',
    method: 'get',
    params
  })
}

export const reserveBook = (bookId) => {
  return request({
    url: `/borrow/reservation/${bookId}`,
    method: 'post'
  })
}

export const getMyReservations = (params) => {
  return request({
    url: '/borrow/reservation/my-reservations',
    method: 'get',
    params
  })
}

export const cancelReservation = (id) => {
  return request({
    url: `/borrow/reservation/${id}/cancel`,
    method: 'put'
  })
}