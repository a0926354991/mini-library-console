import { computed, reactive } from 'vue'
import type { BookItem, PostBooksRequestDTO } from '@/models/library'
import { ApiError } from '@/services/apiClient'
import * as libraryService from '@/services/libraryService'
import { mapBusinessErrorMessage } from '@/utils/errorMessageMapper'

interface ActionFeedback {
  type: 'success' | 'error'
  message: string
}

interface LibraryState {
  books: BookItem[]
  isLoading: boolean
  globalErrorMessage: string
  addBookFeedback: ActionFeedback | null
  borrowFeedback: ActionFeedback | null
  returnFeedback: ActionFeedback | null
}

const state = reactive<LibraryState>({
  books: [],
  isLoading: false,
  globalErrorMessage: '',
  addBookFeedback: null,
  borrowFeedback: null,
  returnFeedback: null,
})

function setBooks(nextBooks: BookItem[]): void {
  state.books = nextBooks
}

async function loadBooks(): Promise<void> {
  state.isLoading = true
  state.globalErrorMessage = ''

  try {
    const response = await libraryService.getBooks()
    setBooks(response.data?.books ?? [])
  } catch (error) {
    state.globalErrorMessage = resolveErrorMessage(error)
  } finally {
    state.isLoading = false
  }
}

async function addBook(requestDTO: PostBooksRequestDTO): Promise<void> {
  state.addBookFeedback = null

  try {
    const response = await libraryService.createBook(requestDTO)
    setBooks([...state.books, response.data!.book])
    state.addBookFeedback = {
      type: 'success',
      message: '書籍已加入館藏。',
    }
  } catch (error) {
    state.addBookFeedback = {
      type: 'error',
      message: resolveErrorMessage(error),
    }
  }
}

async function borrowBook(bookId: string, borrowerName: string): Promise<void> {
  state.borrowFeedback = null

  try {
    const response = await libraryService.borrowBook(bookId, { borrowerName })
    replaceBook(response.data!.book)
    state.borrowFeedback = {
      type: 'success',
      message: `《${response.data!.book.title}》已借給 ${borrowerName}。`,
    }
  } catch (error) {
    state.borrowFeedback = {
      type: 'error',
      message: resolveErrorMessage(error),
    }
  }
}

async function returnBook(recordId: string): Promise<void> {
  state.returnFeedback = null

  try {
    const response = await libraryService.returnBook(recordId)
    replaceBook(response.data!.book)
    state.returnFeedback = {
      type: 'success',
      message: `《${response.data!.book.title}》已完成歸還。`,
    }
  } catch (error) {
    state.returnFeedback = {
      type: 'error',
      message: resolveErrorMessage(error),
    }
  }
}

function clearBorrowFeedback(): void {
  state.borrowFeedback = null
}

function clearReturnFeedback(): void {
  state.returnFeedback = null
}

function clearAddBookFeedback(): void {
  state.addBookFeedback = null
}

function replaceBook(updatedBook: BookItem): void {
  state.books = state.books.map((bookItem) =>
    bookItem.bookId === updatedBook.bookId ? updatedBook : bookItem,
  )
}

function resolveErrorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    return mapBusinessErrorMessage(error.code, error.message)
  }

  return '系統忙碌中，請稍後再試。'
}

export const libraryStore = {
  state,
  getters: {
    totalBooks: computed(() => state.books.length),
    borrowedBooks: computed(
      () => state.books.filter((bookItem) => bookItem.status === 'BORROWED').length,
    ),
  },
  actions: {
    loadBooks,
    addBook,
    borrowBook,
    returnBook,
    clearBorrowFeedback,
    clearReturnFeedback,
    clearAddBookFeedback,
  },
}
