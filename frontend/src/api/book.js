import request from '../utils/request'

export const getBookList = (params) => {
  return request({
    url: '/book/list',
    method: 'get',
    params
  })
}

export const getBookDetail = (id) => {
  return request({
    url: `/book/${id}`,
    method: 'get'
  })
}

export const addBook = (data) => {
  return request({
    url: '/book',
    method: 'post',
    data
  })
}

export const updateBook = (id, data) => {
  return request({
    url: `/book/${id}`,
    method: 'put',
    data
  })
}

export const deleteBook = (id) => {
  return request({
    url: `/book/${id}`,
    method: 'delete'
  })
}

export const uploadCover = (id, file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `/book/${id}/upload-cover`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const searchBooks = (params) => {
  return request({
    url: '/book/search',
    method: 'get',
    params
  })
}

export const exportBooks = (params) => {
  return request({
    url: '/book/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}