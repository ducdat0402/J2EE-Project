import { Outlet, Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import ChatPanel from './ChatPanel'

export default function Layout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/markets')
  }

  return (
    <div className="min-h-screen flex flex-col bg-gradient-to-b from-slate-950 via-slate-950 to-slate-900/50">
      <header className="border-b border-slate-800/80 bg-slate-900/90 backdrop-blur-md sticky top-0 z-10">
        <div className="max-w-5xl mx-auto px-4 sm:px-6 py-3.5 flex items-center justify-between gap-4">
          <Link to="/markets" className="text-xl font-bold bg-gradient-to-r from-primary-400 to-primary-600 bg-clip-text text-transparent tracking-tight shrink-0">
            Prediction Market
          </Link>
          <nav className="flex items-center gap-1 sm:gap-3 flex-wrap justify-end">
            <Link to="/markets" className="px-3 py-2 rounded-lg text-slate-300 hover:text-white hover:bg-slate-800/80 transition text-sm font-medium">
              Markets
            </Link>
            <Link to="/status" className="px-3 py-2 rounded-lg text-slate-300 hover:text-white hover:bg-slate-800/80 transition text-sm font-medium">
              Status
            </Link>
            <Link to="/leaderboard" className="px-3 py-2 rounded-lg text-slate-300 hover:text-white hover:bg-slate-800/80 transition text-sm font-medium">
              Bảng xếp hạng
            </Link>
            {user ? (
              <>
                <Link to="/create-market" className="px-3 py-2 rounded-lg text-slate-300 hover:text-white hover:bg-slate-800/80 transition text-sm font-medium">
                  Tạo market
                </Link>
                <Link to="/my-bets" className="px-3 py-2 rounded-lg text-slate-300 hover:text-white hover:bg-slate-800/80 transition text-sm font-medium">
                  Cược của tôi
                </Link>
                <Link to="/transactions" className="px-3 py-2 rounded-lg text-slate-300 hover:text-white hover:bg-slate-800/80 transition text-sm font-medium">
                  Giao dịch
                </Link>
                <Link to="/profile" className="flex items-center gap-2 px-3 py-2 rounded-lg bg-slate-800/80 border border-slate-600/50 hover:border-primary-500/50 transition text-sm">
                  <span className="text-slate-200 font-medium truncate max-w-[100px]">{user.username}</span>
                  <span className="text-accent-400 font-semibold shrink-0">{Number(user.balance ?? 0).toLocaleString()}</span>
                </Link>
                <button onClick={handleLogout} className="px-3 py-2 rounded-lg text-slate-400 hover:text-red-400 hover:bg-red-500/10 transition text-sm">
                  Đăng xuất
                </button>
              </>
            ) : (
              <>
                <Link to="/login" className="px-3 py-2 rounded-lg text-slate-300 hover:text-white transition text-sm font-medium">
                  Đăng nhập
                </Link>
                <Link to="/register" className="btn-primary text-sm py-2 px-4">
                  Đăng ký
                </Link>
              </>
            )}
          </nav>
        </div>
      </header>
      <main className="flex-1 max-w-5xl w-full mx-auto px-4 sm:px-6 py-8">
        <Outlet />
      </main>
      <ChatPanel />
    </div>
  )
}
