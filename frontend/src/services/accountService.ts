import api from './api'
import { Account } from '@/utils/types'

export const accountService = {
  getMyAccounts: () => api.get<Account[]>('/accounts').then(r => r.data),
  getAccount: (num: string) => api.get<Account>(`/accounts/${num}`).then(r => r.data),
  createAccount: (accountType: string, currency = 'USD') =>
    api.post<Account>('/accounts', { accountType, currency }).then(r => r.data),
}
