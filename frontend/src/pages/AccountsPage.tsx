import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from 'react-query'
import { useNavigate } from 'react-router-dom'
import { Plus, ClipboardList, TrendingUp } from 'lucide-react'
import { toast } from 'react-toastify'
import { accountService } from '@/services/accountService'
import { formatCurrency, formatDate } from '@/utils/formatters'

export default function AccountsPage() {
  const navigate = useNavigate()
  const qc = useQueryClient()
  const [showCreate, setShowCreate] = useState(false)
  const [accountType, setAccountType] = useState<'SAVINGS' | 'CHECKING'>('SAVINGS')

  const { data: accounts = [], isLoading } = useQuery('accounts', accountService.getMyAccounts)

  const createMutation = useMutation(
    () => accountService.createAccount(accountType),
    {
      onSuccess: () => {
        qc.invalidateQueries('accounts')
        toast.success('Account created successfully')
        setShowCreate(false)
      },
    }
  )

  if (isLoading) return <div className="flex justify-center py-20"><div className="animate-spin rounded-full h-8 w-8 border-2 border-primary-600 border-t-transparent" /></div>

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Accounts</h1>
          <p className="text-gray-500 text-sm mt-1">Manage your bank accounts</p>
        </div>
        <button onClick={() => setShowCreate(true)} className="btn-primary">
          <Plus size={16} /> New Account
        </button>
      </div>

      {/* Create modal */}
      {showCreate && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
          <div className="bg-white rounded-2xl shadow-2xl p-6 w-full max-w-sm">
            <h2 className="text-lg font-semibold mb-4">Open New Account</h2>
            <div className="space-y-3">
              {(['SAVINGS', 'CHECKING'] as const).map(type => (
                <button key={type} onClick={() => setAccountType(type)}
                  className={`w-full p-3 rounded-lg border-2 text-left transition-colors ${
                    accountType === type
                      ? 'border-primary-600 bg-primary-50 text-primary-700'
                      : 'border-gray-200 hover:border-gray-300'
                  }`}>
                  <p className="font-medium">{type}</p>
                  <p className="text-xs text-gray-500 mt-0.5">
                    {type === 'SAVINGS' ? 'Earn interest on your deposits' : 'Day-to-day spending account'}
                  </p>
                </button>
              ))}
            </div>
            <div className="flex gap-2 mt-4">
              <button onClick={() => setShowCreate(false)} className="btn-secondary flex-1">Cancel</button>
              <button onClick={() => createMutation.mutate()} disabled={createMutation.isLoading}
                className="btn-primary flex-1">
                {createMutation.isLoading ? 'Creating…' : 'Open Account'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Account cards */}
      {accounts.length === 0 ? (
        <div className="card text-center py-16">
          <TrendingUp size={40} className="mx-auto text-gray-300 mb-3" />
          <p className="text-gray-500">No accounts yet. Open your first account.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {accounts.map(acct => (
            <div key={acct.id} className="card hover:shadow-md transition-shadow">
              <div className="flex items-center justify-between mb-4">
                <div className="w-10 h-10 bg-primary-100 rounded-xl flex items-center justify-center">
                  <TrendingUp size={18} className="text-primary-600" />
                </div>
                <span className={`badge ${acct.status === 'ACTIVE' ? 'badge-success' : 'badge-danger'}`}>
                  {acct.status}
                </span>
              </div>
              <p className="text-xs text-gray-400 font-mono mb-1">{acct.accountNumber}</p>
              <p className="text-2xl font-bold text-gray-900 mb-1">{formatCurrency(acct.balance, acct.currency)}</p>
              <p className="text-xs text-gray-500 mb-4">{acct.accountType} · {acct.currency}</p>
              <div className="flex gap-2">
                <button onClick={() => navigate(`/transactions/${acct.id}`)}
                  className="btn-secondary flex-1 text-xs">
                  <ClipboardList size={13} /> History
                </button>
                <button onClick={() => navigate('/transfer')} className="btn-primary flex-1 text-xs">
                  Transfer
                </button>
              </div>
              <p className="text-xs text-gray-400 mt-3">Opened {formatDate(acct.createdAt)}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
