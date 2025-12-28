import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as bookApi from '../api/book'
import * as categoryApi from '../api/category'

export const useBookStore = defineStore('book', () => {
  const books = ref([])
  const categories = ref([])
  const total = ref(0)
  const currentBook = ref(null)

  async function fetchBooks(params = {}) {
    try {
      const response = await bookApi.getBookList(params)
      books.value = response.data.records
      total.value = response.data.total
      return response
    } catch (error) {
      throw error
    }
  }

  async function fetchBookDetail(id) {
    try {
      const response = await bookApi.getBookDetail(id)
      currentBook.value = response.data
      return response
    } catch (error) {
      throw error
    }
  }

  async function addBook(data) {
    try {
      const response = await bookApi.addBook(data)
      return response
    } catch (error) {
      throw error
    }
  }

  async function updateBook(id, data) {
    try {
      const response = await bookApi.updateBook(id, data)
      return response
    } catch (error) {
      throw error
    }
  }

  async function deleteBook(id) {
    try {
      const response = await bookApi.deleteBook(id)
      return response
    } catch (error) {
      throw error
    }
  }

  async function uploadCover(id, file) {
    try {
      const response = await bookApi.uploadCover(id, file)
      return response
    } catch (error) {
      throw error
    }
  }

  async function searchBooks(keyword, params = {}) {
    try {
      const response = await bookApi.searchBooks({ keyword, ...params })
      books.value = response.data.records
      total.value = response.data.total
      return response
    } catch (error) {
      throw error
    }
  }

  async function fetchCategories() {
    try {
      const response = await categoryApi.getCategoryList()
      categories.value = response.data
      return response
    } catch (error) {
      throw error
    }
  }

  function clearCurrentBook() {
    currentBook.value = null
  }

  return {
    books,
    categories,
    total,
    currentBook,
    fetchBooks,
    fetchBookDetail,
    addBook,
    updateBook,
    deleteBook,
    uploadCover,
    searchBooks,
    fetchCategories,
    clearCurrentBook
  }
})