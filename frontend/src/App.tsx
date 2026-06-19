import { Navigate, Route, Routes } from 'react-router-dom'
import { useAppSelector } from '@/hooks/useRedux'
import LoginPage from '@/pages/LoginPage'
import RegisterPage from '@/pages/RegisterPage'
import DashboardPage from '@/pages/DashboardPage'
import AccountsPage from '@/pages/AccountsPage'
import TransferPage from '@/pages/TransferPage'
import TransactionsPage from '@/pages/TransactionsPage'
import Layout from '@/components/common/Layout'

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const token = useAppSelector(s => s.auth.token)
  return token ? <>{children}</> : <Navigate to="/login" replace />
}

export default function App() {
  return (
    <Routes>
      <Route path="/login"    element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route element={<PrivateRoute><Layout /></PrivateRoute>}>
        <Route index                    element={<Navigate to="/dashboard" replace />} />
        <Route path="/dashboard"        element={<DashboardPage />} />
        <Route path="/accounts"         element={<AccountsPage />} />
        <Route path="/transfer"         element={<TransferPage />} />
        <Route path="/transactions/:id" element={<TransactionsPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}
