import request from '../utils/request'

export const addComment = (data) => {
  return request({
    url: '/comment',
    method: 'post',
    data
  })
}

export const getCommentsByBookId = (bookId) => {
  return request({
    url: `/comment/book/${bookId}`,
    method: 'get'
  })
}

export const deleteComment = (id) => {
  return request({
    url: `/comment/${id}`,
    method: 'delete'
  })
}