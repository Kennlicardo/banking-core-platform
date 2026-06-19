export const formatCurrency = (amount: number, currency = 'USD') =>
  new Intl.NumberFormat('en-US', { style: 'currency', currency }).format(amount)

export const formatDate = (iso: string) =>
  new Intl.DateTimeFormat('en-US', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(iso))

export const formatAccountNumber = (num: string) =>
  num.replace(/(.{4})/g, '$1 ').trim()

export const generateIdempotencyKey = () =>
  `${Date.now()}-${Math.random().toString(36).substring(2, 9)}`
