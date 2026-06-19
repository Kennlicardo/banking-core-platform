import { useState } from 'react'
import { useParams } from 'react-router-dom'
import { useQuery } from 'react-query'
import { ArrowUpRight, ArrowDownLeft, RefreshCw } from 'lucide-react'
import { transactionService } from '@/services/transactionService'
import { formatCurrency, formatDate } from '@/utils/formatters'

const statusClass: Record<string, string> = {
  COMPLETED: 'badge-success', FAILED: 'badge-danger',
  PENDING: 'badge-warning', FLAGGED: 'badge-danger',
}

export default function TransactionsPage() {
  const { id: accountId } = useParams<{ id: string }>()
  const [page, setPage] = useState(0)
  const PAGE_SIZE = 20

  const { data, isLoading, isFetching } = useQuery(
    ['transactions', accountId, page],
    () => transactionService.getHistory(accountId!, page, PAGE_SIZE),
    { enabled: !!accountId, keepPreviousData: true }
  )

  if (isLoading) return (
    <div className="flex justify-center py-20">
      <div className="animate-spin rounded-full h-8 w-8 border-2 border-primary-600 border-t-transparent" />
    </div>
  )

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Transaction History</h1>
          <p className="text-gray-500 text-sm mt-1">
            {data?.totalElements ?? 0} total transactions
          </p>
        </div>
        {isFetching && <RefreshCw size={16} className="animate-spin text-gray-400" />}
      </div>

      <div className="card p-0 overflow-hidden">
        {!data?.content.length ? (
          <div className="text-center py-16 text-gray-400">No transactions found</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-gray-50 border-b border-gray-100">
              <tr className="text-left text-gray-500">
                <th className="px-6 py-3 font-medium">Reference</th>
                <th className="px-6 py-3 font-medium">Type</th>
                <th className="px-6 py-3 font-medium">From / To</th>
                <th className="px-6 py-3 font-medium">Amount</th>
                <th className="px-6 py-3 font-medium">Status</th>
                <th className="px-6 py-3 font-medium">Date</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {data.content.map(tx => {
                const isCredit = tx.toAccount === accountId
                return (
                  <tr key={tx.id} className="hover:bg-gray-50 transition-colors">
                    <td className="px-6 py-4 font-mono text-xs text-gray-500">{tx.referenceNumber}</td>
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-1.5 text-gray-700">
                        {isCredit
                          ? <ArrowDownLeft size={14} className="text-success-500" />
                          : <ArrowUpRight size={14} className="text-danger-500" />}
                        {tx.type}
                      </div>
                    </td>
                    <td className="px-6 py-4 text-xs text-gray-500 font-mono">
                      <div>{tx.fromAccount ?? '—'}</div>
                      <div className="text-gray-400">→ {tx.toAccount ?? '—'}</div>
                    </td>
                    <td className={`px-6 py-4 font-semibold ${isCredit ? 'text-success-600' : 'text-gray-900'}`}>
                      {isCredit ? '+' : '-'}{formatCurrency(tx.amount, tx.currency)}
                    </td>
                    <td className="px-6 py-4">
                      <span className={statusClass[tx.status] ?? 'badge-gray'}>{tx.status}</span>
                    </td>
                    <td className="px-6 py-4 text-gray-400 text-xs">{formatDate(tx.createdAt)}</td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        )}
      </div>

      {/* Pagination */}
      {data && data.totalPages > 1 && (
        <div className="flex items-center justify-between">
          <p className="text-sm text-gray-500">
            Page {page + 1} of {data.totalPages}
          </p>
          <div className="flex gap-2">
            <button onClick={() => setPage(p => p - 1)} disabled={page === 0} className="btn-secondary text-sm">
              Previous
            </button>
            <button onClick={() => setPage(p => p + 1)} disabled={page >= data.totalPages - 1} className="btn-secondary text-sm">
              Next
            </button>
          </div>
        </div>
      )}
    </div>
  )
}
