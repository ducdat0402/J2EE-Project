import { Routes, Route, Navigate } from 'react-router-dom'
import Layout from './components/Layout'
import Login from './pages/Login'
import Register from './pages/Register'
import Markets from './pages/Markets'
import MarketDetail from './pages/MarketDetail'
import MyBets from './pages/MyBets'
import Leaderboard from './pages/Leaderboard'
import Profile from './pages/Profile'
import Transactions from './pages/Transactions'
import CreateMarket from './pages/CreateMarket'
import StatusFeed from './pages/StatusFeed'
import { useAuth } from './context/AuthContext'

function ProtectedRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <div className="flex justify-center items-center min-h-screen">Đang tải...</div>
  if (!user) return <Navigate to="/login" replace />
  return children
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<Navigate to="/markets" replace />} />
        <Route path="markets" element={<Markets />} />
        <Route path="markets/:id" element={<MarketDetail />} />
        <Route path="leaderboard" element={<Leaderboard />} />
        <Route path="status" element={<StatusFeed />} />
        <Route path="login" element={<Login />} />
        <Route path="register" element={<Register />} />
        <Route path="my-bets" element={<ProtectedRoute><MyBets /></ProtectedRoute>} />
        <Route path="profile" element={<ProtectedRoute><Profile /></ProtectedRoute>} />
        <Route path="transactions" element={<ProtectedRoute><Transactions /></ProtectedRoute>} />
        <Route path="create-market" element={<ProtectedRoute><CreateMarket /></ProtectedRoute>} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
