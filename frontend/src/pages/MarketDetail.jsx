import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { marketsApi, betsApi } from '../api/client'
import { useAuth } from '../context/AuthContext'

const statusLabel = { OPEN: 'Mở', CLOSED: 'Đã đóng', RESOLVED: 'Đã kết quả' }

export default function MarketDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user, isAdmin } = useAuth()
  const [market, setMarket] = useState(null)
  const [loading, setLoading] = useState(true)
  const [betOutcomeId, setBetOutcomeId] = useState(null)
  const [betAmount, setBetAmount] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [resolveOutcomeId, setResolveOutcomeId] = useState('')
  const [resolving, setResolving] = useState(false)

  useEffect(() => {
    marketsApi.getById(id)
      .then((res) => setMarket(res.data))
      .catch(() => setMarket(null))
      .finally(() => setLoading(false))
  }, [id])

  const handlePlaceBet = async (e) => {
    e.preventDefault()
    if (!user) return navigate('/login')
    setError('')
    setSubmitting(true)
    try {
      await betsApi.place({ marketId: Number(id), outcomeId: betOutcomeId, amount: Number(betAmount) })
      const { data } = await marketsApi.getById(id)
      setMarket(data)
      setBetAmount('')
      setBetOutcomeId(null)
    } catch (err) {
      setError(err.response?.data?.message || 'Đặt cược thất bại.')
    } finally {
      setSubmitting(false)
    }
  }

  const handleResolve = async (e) => {
    e.preventDefault()
    if (!isAdmin || !resolveOutcomeId) return
    setResolving(true)
    try {
      await marketsApi.resolve(id, Number(resolveOutcomeId))
      const { data } = await marketsApi.getById(id)
      setMarket(data)
      setResolveOutcomeId('')
    } catch (err) {
      setError(err.response?.data?.message || 'Kết quả thất bại.')
    } finally {
      setResolving(false)
    }
  }

  if (loading) {
    return (
      <div className="flex justify-center py-16">
        <div className="loading-dots"><span /><span /><span /></div>
      </div>
    )
  }
  if (!market) {
    return (
      <div className="empty-state">
        <p className="text-red-400">Không tìm thấy market.</p>
        <button onClick={() => navigate('/markets')} className="btn-secondary mt-4">Quay lại danh sách</button>
      </div>
    )
  }

  const canBet = market.status === 'OPEN' && user && new Date(market.closeTime) > new Date()
  const isResolved = market.status === 'RESOLVED'
  const resolvedOutcomeId = market.resolvedOutcomeId ?? market.resolved_outcome_id

  return (
    <div className="space-y-8">
      <button onClick={() => navigate(-1)} className="text-slate-400 hover:text-white text-sm font-medium transition flex items-center gap-1">
        ← Quay lại
      </button>

      <div className="card p-6 sm:p-8">
        <div className="flex flex-wrap items-center gap-2 mb-2">
          <span className={`px-3 py-1 rounded-lg text-xs font-medium ${market.status === 'OPEN' ? 'bg-emerald-500/20 text-emerald-400' : market.status === 'RESOLVED' ? 'bg-primary-500/20 text-primary-400' : 'bg-slate-500/20 text-slate-400'}`}>
            {statusLabel[market.status]}
          </span>
          <span className="text-slate-500 text-sm">Đóng: {new Date(market.closeTime).toLocaleString('vi-VN')}</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-bold text-white mt-2">{market.title}</h1>
        {market.description && <p className="text-slate-400 mt-3 whitespace-pre-wrap">{market.description}</p>}
      </div>

      <div className="grid gap-8 lg:grid-cols-2">
        <div>
          <h2 className="text-lg font-semibold text-white mb-4">Các lựa chọn & tỷ lệ</h2>
          <ul className="space-y-4">
            {market.outcomes?.map((o) => {
              const isWinner = isResolved && (o.id === resolvedOutcomeId)
              const isLoser = isResolved && (o.id !== resolvedOutcomeId)
              return (
                <li
                  key={o.id}
                  className={`rounded-xl border p-4 transition ${
                    isWinner
                      ? 'border-emerald-500 bg-emerald-500/10 shadow-lg shadow-emerald-500/10'
                      : isLoser
                        ? 'border-slate-600 bg-slate-800/30 opacity-80'
                        : betOutcomeId === o.id
                          ? 'border-primary-500 bg-primary-500/10'
                          : 'card hover:border-slate-600'
                  }`}
                >
                  <div className="flex justify-between items-center flex-wrap gap-2">
                    <span className="font-semibold text-white">{o.title}</span>
                    <div className="flex items-center gap-2 flex-wrap">
                      {isWinner && (
                        <span className="px-3 py-1 rounded-lg text-xs font-semibold bg-emerald-500/30 text-emerald-400 border border-emerald-500/50">
                          Kết quả thắng
                        </span>
                      )}
                      {isLoser && (
                        <span className="px-3 py-1 rounded-lg text-xs font-medium bg-slate-600/50 text-slate-400">
                          Thua
                        </span>
                      )}
                      <span className="text-slate-400 text-sm">
                        Tỷ lệ {o.odds != null ? Number(o.odds).toFixed(2) : '-'} · {o.probabilityPercent != null ? Number(o.probabilityPercent).toFixed(1) : 0}%
                      </span>
                    </div>
                  </div>
                  <p className="text-slate-500 text-xs mt-2">Đã cược: {Number(o.totalStaked ?? 0).toLocaleString()} token</p>
                  {canBet && (
                    <button
                      type="button"
                      onClick={() => setBetOutcomeId(o.id)}
                      className="mt-3 text-sm text-primary-400 hover:text-primary-300 font-medium"
                    >
                      Chọn để cược →
                    </button>
                  )}
                </li>
              )
            })}
          </ul>
        </div>

        {canBet && betOutcomeId && (
          <div className="card p-6 h-fit">
            <h3 className="font-semibold text-white mb-4">Đặt cược</h3>
            {error && <p className="text-red-400 text-sm mb-3">{error}</p>}
            <form onSubmit={handlePlaceBet} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-300 mb-2">Số tiền (token)</label>
                <input
                  type="number"
                  min="0.01"
                  step="0.01"
                  value={betAmount}
                  onChange={(e) => setBetAmount(e.target.value)}
                  className="input-field"
                  required
                />
              </div>
              <button type="submit" disabled={submitting} className="btn-primary w-full py-3 bg-accent-500 hover:bg-accent-400 text-white">
                {submitting ? 'Đang gửi...' : 'Xác nhận cược'}
              </button>
            </form>
          </div>
        )}
      </div>

      {isAdmin && market.status === 'OPEN' && (
        <div className="card p-6 border-amber-500/40 bg-amber-500/5">
          <h3 className="font-semibold text-amber-400 mb-3">Admin: Kết quả market</h3>
          <form onSubmit={handleResolve} className="flex flex-wrap gap-4 items-end">
            <div className="min-w-[200px]">
              <label className="block text-sm text-slate-400 mb-2">Outcome thắng</label>
              <select
                value={resolveOutcomeId}
                onChange={(e) => setResolveOutcomeId(e.target.value)}
                className="input-field py-2.5"
              >
                <option value="">-- Chọn --</option>
                {market.outcomes?.map((o) => (
                  <option key={o.id} value={o.id}>{o.title}</option>
                ))}
              </select>
            </div>
            <button type="submit" disabled={resolving || !resolveOutcomeId} className="btn-primary bg-amber-500 hover:bg-amber-400 text-slate-900 disabled:opacity-50">
              {resolving ? 'Đang xử lý...' : 'Xác nhận kết quả'}
            </button>
          </form>
        </div>
      )}
    </div>
  )
}
