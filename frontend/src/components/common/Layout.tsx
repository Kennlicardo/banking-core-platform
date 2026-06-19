import { Outlet, NavLink, useNavigate } from 'react-router-dom'
import { LayoutDashboard, CreditCard, ArrowLeftRight, ClipboardList, LogOut } from 'lucide-react'
import { useAppDispatch, useAppSelector } from '@/hooks/useRedux'
import { logout } from '@/store/slices/authSlice'

const nav = [
  { to: '/dashboard',    label: 'Dashboard',    Icon: LayoutDashboard },
  { to: '/accounts',     label: 'Accounts',     Icon: CreditCard },
  { to: '/transfer',     label: 'Transfer',     Icon: ArrowLeftRight },
]

export default function Layout() {
  const dispatch = useAppDispatch()
  const navigate = useNavigate()
  const user = useAppSelector(s => s.auth.user)

  const handleLogout = () => { dispatch(logout()); navigate('/login') }

  return (
    <div className="flex h-screen bg-gray-50">
      {/* Sidebar */}
      <aside className="w-60 bg-primary-900 flex flex-col">
        <div className="p-6 border-b border-primary-700">
          <h1 className="text-white font-bold text-xl">BankCore</h1>
          <p className="text-primary-300 text-xs mt-1">Platform</p>
        </div>

        <nav className="flex-1 p-4 space-y-1">
          {nav.map(({ to, label, Icon }) => (
            <NavLink key={to} to={to}
              className={({ isActive }) =>
                `flex items-center gap-3 px-4 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                  isActive ? 'bg-primary-700 text-white' : 'text-primary-200 hover:bg-primary-800 hover:text-white'
                }`
              }
            >
              <Icon size={18} /> {label}
            </NavLink>
          ))}
        </nav>

        <div className="p-4 border-t border-primary-700">
          <div className="px-4 py-2 mb-2">
            <p className="text-white text-sm font-medium truncate">{user?.fullName}</p>
            <p className="text-primary-300 text-xs truncate">{user?.email}</p>
            <span className="badge badge-gray mt-1 text-xs">{user?.role}</span>
          </div>
          <button onClick={handleLogout}
            className="flex items-center gap-2 w-full px-4 py-2 text-primary-200 hover:text-white hover:bg-primary-800 rounded-lg text-sm transition-colors">
            <LogOut size={16} /> Sign out
          </button>
        </div>
      </aside>

      {/* Main content */}
      <main className="flex-1 overflow-auto">
        <div className="p-8">
          <Outlet />
        </div>
      </main>
    </div>
  )
}
