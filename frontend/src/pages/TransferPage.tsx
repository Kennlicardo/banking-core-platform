import { useQuery, useMutation } from 'react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { toast } from 'react-toastify'
import { ArrowRight, ShieldCheck } from 'lucide-react'
import { accountService } from '@/services/accountService'
import { transactionService } from '@/services/transactionService'
import { formatCurrency, generateIdempotencyKey } from '@/utils/formatters'
import { Transaction } from '@/utils/types'
import { useState } from 'react'

const schema = z.object({
  fromAccountNumber: z.string().min(1, 'Select source account'),
  toAccountNumber: z.string().min(1, 'Enter destination account'),
  amount: z.coerce.number().positive('Amount must be positive').max(1_000_000, 'Exceeds limit'),
  description: z.string().optional(),
})
type FormData = z.infer<typeof schema>

const statusClass: Record<string, string> = {
  COMPLETED: 'badge-success', FAILED: 'badge-danger',
  PENDING: 'badge-warning', FLAGGED: 'badge-danger',
}

export default function TransferPage() {
  const [result, setResult] = useState<Transaction | null>(null)
  const { data: accounts = [] } = useQuery('accounts', accountService.getMyAccounts)

  const { register, handleSubmit, watch, formState: { errors }, reset } = useForm<FormData>({
    resolver: zodResolver(schema),
  })

  const fromAccNum = watch('fromAccountNumber')
  const fromAcct = accounts.find(a => a.accountNumber === fromAccNum)

  const mutation = useMutation(
    (data: FormData) =>
      transactionService.transfer({
        ...data,
        idempotencyKey: generateIdempotencyKey(),
      }),
    {
      onSuccess: tx => {
        setResult(tx)
        if (tx.status === 'FLAGGED') {
          toast.warn('Transfer flagged for fraud review. Compliance team notified.')
        } else {
          toast.success(`Transfer successful! Ref: ${tx.referenceNumber}`)
        }
        reset()
      },
    }
  )

  return (
    <div className="max-w-xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Transfer Funds</h1>
        <p className="text-gray-500 text-sm mt-1">Move money between accounts securely</p>
      </div>

      <div className="card">
        <form onSubmit={handleSubmit(d => mutation.mutate(d))} className="space-y-5">
          {/* From */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">From Account</label>
            <select {...register('fromAccountNumber')} className="input">
              <option value="">Select account</option>
              {accounts.filter(a => a.status === 'ACTIVE').map(a => (
                <option key={a.id} value={a.accountNumber}>
                  {a.accountNumber} — {formatCurrency(a.balance, a.currency)} ({a.accountType})
                </option>
              ))}
            </select>
            {errors.fromAccountNumber && (
              <p className="text-danger-500 text-xs mt-1">{errors.fromAccountNumber.message}</p>
            )}
            {fromAcct && (
              <p className="text-xs text-gray-400 mt-1">
                Available: <span className="font-medium text-gray-700">{formatCurrency(fromAcct.balance, fromAcct.currency)}</span>
              </p>
            )}
          </div>

          {/* To */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">To Account Number</label>
            <input {...register('toAccountNumber')} className="input font-mono" placeholder="ACC0000000000" />
            {errors.toAccountNumber && (
              <p className="text-danger-500 text-xs mt-1">{errors.toAccountNumber.message}</p>
            )}
          </div>

          {/* Amount */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Amount (USD)</label>
            <div className="relative">
              <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 font-medium">$</span>
              <input {...register('amount')} type="number" step="0.01" min="0.01"
                className="input pl-7" placeholder="0.00" />
            </div>
            {errors.amount && <p className="text-danger-500 text-xs mt-1">{errors.amount.message}</p>}
          </div>

          {/* Description */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Description (optional)</label>
            <input {...register('description')} className="input" placeholder="Rent, invoice #1234, etc." />
          </div>

          {/* Fraud notice */}
          <div className="flex items-start gap-2 p-3 bg-primary-50 rounded-lg">
            <ShieldCheck size={16} className="text-primary-600 mt-0.5 shrink-0" />
            <p className="text-xs text-primary-700">
              All transfers are screened in real-time for fraud. Transactions over $50,000 or exceeding
              daily limits are automatically flagged for compliance review.
            </p>
          </div>

          <button type="submit" disabled={mutation.isLoading} className="btn-primary w-full">
            {mutation.isLoading ? 'Processing…' : (
              <><ArrowRight size={16} /> Confirm Transfer</>
            )}
          </button>
        </form>
      </div>

      {/* Result */}
      {result && (
        <div className={`card border-2 ${result.status === 'COMPLETED' ? 'border-success-500' : result.status === 'FLAGGED' ? 'border-warning-500' : 'border-danger-500'}`}>
          <div className="flex items-center justify-between mb-3">
            <h3 className="font-semibold text-gray-800">Transfer Result</h3>
            <span className={statusClass[result.status] ?? 'badge-gray'}>{result.status}</span>
          </div>
          <dl className="space-y-1.5 text-sm">
            <div className="flex justify-between">
              <dt className="text-gray-500">Reference</dt>
              <dd className="font-mono text-xs font-medium">{result.referenceNumber}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-gray-500">Amount</dt>
              <dd className="font-semibold">{formatCurrency(result.amount, result.currency)}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-gray-500">From</dt>
              <dd className="font-mono text-xs">{result.fromAccount}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-gray-500">To</dt>
              <dd className="font-mono text-xs">{result.toAccount}</dd>
            </div>
          </dl>
        </div>
      )}
    </div>
  )
}
