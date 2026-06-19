import { useQuery } from 'react-query'
import { useNavigate } from 'react-router-dom'
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts'
import { TrendingUp, ArrowUpRight, ArrowDownLeft, CreditCard, Plus } from 'lucide-react'
import { accountService } from '@/services/accountService'
import { transactionService } from '@/services/transactionService'
import { useAppSelector } from '@/hooks/useRedux'
import { formatCurrency, formatDate } from '@/utils/formatters'

const statusClass: Record<string, string> = {
  COMPLETED: 'badge-success', FAILED: 'badge-danger',
  PENDING: 'badge-warning', FLAGGED: 'badge-danger',
}

export default function DashboardPage() {
  const user = useAppSelector(s => s.auth.user)
  const navigate = useNavigate()

  const { data: accounts = [] } = useQuery('accounts', accountService.getMyAccounts)

  const primaryAccount = accounts[0]

  const { data: txHistory } = useQuery(
    ['transactions', primaryAccount?.id],
    () => transactionService.getHistory(primaryAccount!.id, 0, 10),
    { enabled: !!primaryAccount }
  )

  const totalBalance = accounts.reduce((sum, a) => sum + a.balance, 0)

  // Build sparkline data from recent transactions
  const chartData = txHistory?.content.slice().reverse().map((tx, i) => ({
    name: `T${i + 1}`,
    amount: tx.amount,
  })) ?? []

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">
          Welcome back, {user?.fullName?.split(' ')[0]}
        </h1>
        <p className="text-gray-500 text-sm mt-1">Here's your financial overview</p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="card">
          <div className="flex items-center justify-between mb-2">
            <span className="text-sm text-gray-500">Total Balance</span>
            <TrendingUp size={16} className="text-success-500" />
          </div>
          <p className="text-2xl font-bold text-gray-900">{formatCurrency(totalBalance)}</p>
          <p className="text-xs text-gray-400 mt-1">{accounts.length} account{accounts.length !== 1 ? 's' : ''}</p>
        </div>

        <div className="card">
          <div className="flex items-center justify-between mb-2">
            <span className="text-sm text-gray-500">Recent Transactions</span>
            <ArrowUpRight size={16} className="text-primary-500" />
          </div>
          <p className="text-2xl font-bold text-gray-900">{txHistory?.totalElements ?? 0}</p>
          <p className="text-xs text-gray-400 mt-1">Total recorded</p>
        </div>

        <div className="card">
          <div className="flex items-center justify-between mb-2">
            <span className="text-sm text-gray-500">Primary Account</span>
            <CreditCard size={16} className="text-primary-500" />
          </div>
          <p className="text-lg font-bold text-gray-900 font-mono">
            {primaryAccount?.accountNumber ?? '—'}
          </p>
          <p className="text-xs text-gray-400 mt-1">{primaryAccount?.accountType ?? '—'}</p>
        </div>
      </div>

      {/* Chart + Quick Actions */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="card lg:col-span-2">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Transaction Activity</h2>
          {chartData.length > 0 ? (
            <ResponsiveContainer width="100%" height={200}>
              <AreaChart data={chartData}>
                <defs>
                  <linearGradient id="grad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#2563eb" stopOpacity={0.15} />
                    <stop offset="95%" stopColor="#2563eb" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <XAxis dataKey="name" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} tickFormatter={v => `$${v}`} />
                <Tooltip formatter={(v: number) => formatCurrency(v)} />
                <Area type="monotone" dataKey="amount" stroke="#2563eb" fill="url(#grad)" strokeWidth={2} />
              </AreaChart>
            </ResponsiveContainer>
          ) : (
            <div className="h-48 flex items-center justify-center text-gray-400 text-sm">
              No transaction data yet
            </div>
          )}
        </div>

        <div className="card">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Quick Actions</h2>
          <div className="space-y-2">
            <button onClick={() => navigate('/transfer')} className="btn-primary w-full">
              <ArrowUpRight size={16} /> Send Money
            </button>
            <button onClick={() => navigate('/accounts')} className="btn-secondary w-full">
              <Plus size={16} /> New Account
            </button>
            {primaryAccount && (
              <button onClick={() => navigate(`/transactions/${primaryAccount.id}`)} className="btn-secondary w-full">
                <ArrowDownLeft size={16} /> View History
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Recent transactions table */}
      {txHistory && txHistory.content.length > 0 && (
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-sm font-semibold text-gray-700">Recent Transactions</h2>
            {primaryAccount && (
              <button onClick={() => navigate(`/transactions/${primaryAccount.id}`)}
                className="text-xs text-primary-600 hover:underline">
                View all
              </button>
            )}
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-gray-400 border-b border-gray-100">
                  <th className="pb-2 font-medium">Reference</th>
                  <th className="pb-2 font-medium">Type</th>
                  <th className="pb-2 font-medium">Amount</th>
                  <th className="pb-2 font-medium">Status</th>
                  <th className="pb-2 font-medium">Date</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-50">
                {txHistory.content.map(tx => (
                  <tr key={tx.id} className="hover:bg-gray-50">
                    <td className="py-2.5 font-mono text-xs text-gray-600">{tx.referenceNumber}</td>
                    <td className="py-2.5 text-gray-700">{tx.type}</td>
                    <td className="py-2.5 font-medium text-gray-900">
                      {formatCurrency(tx.amount, tx.currency)}
                    </td>
                    <td className="py-2.5">
                      <span className={statusClass[tx.status] ?? 'badge-gray'}>{tx.status}</span>
                    </td>
                    <td className="py-2.5 text-gray-400 text-xs">{formatDate(tx.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}
