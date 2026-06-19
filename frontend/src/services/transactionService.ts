import api from './api'
import { PagedResponse, Transaction } from '@/utils/types'

export const transactionService = {
  transfer: (payload: {
    fromAccountNumber: string
    toAccountNumber: string
    amount: number
    description?: string
    idempotencyKey?: string
  }) => api.post<Transaction>('/transactions/transfer', payload).then(r => r.data),

  getHistory: (accountId: string, page = 0, size = 20) =>
    api
      .get<PagedResponse<Transaction>>(
        `/transactions/account/${accountId}?page=${page}&size=${size}`
      )
      .then(r => r.data),
}
