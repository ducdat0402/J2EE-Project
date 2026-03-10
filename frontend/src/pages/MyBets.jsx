import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { betsApi } from '../api/client'

const statusLabel = { PENDING: 'Chờ kết quả', WON: 'Thắng', LOST: 'Thua' }

export default function MyBets() {
  const [bets, setBets] = useState([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  useEffect(() => {
    setLoading(true)
    betsApi.my({ page, size: 15 })
      .then((res) => {
        const data = res.data
        setBets(data.content ?? [])
        setTotalPages(data.totalPages ?? 0)
      })
      .catch(() => setBets([]))
      .finally(() => setLoading(false))
  }, [page])

  return (
    <div>
      <h1 className="page-title mb-8">Cược của tôi</h1>
      {loading ? (
        <div className="flex justify-center py-16">
          <div className="loading-dots"><span /><span /><span /></div>
        </div>
      ) : bets.length === 0 ? (
        <div className="empty-state">
          Bạn chưa có cược nào. <span className="text-slate-300">Vào Markets để đặt cược!</span>
        </div>
      ) : (
        <ul className="space-y-4">
          {bets.map((b) => (
            <li key={b.id} className="card p-5 hover:border-slate-600 transition">
              <div className="flex flex-col sm:flex-row sm:justify-between sm:items-start gap-3">
                <div className="min-w-0">
                  <Link to={`/markets/${b.marketId}`} className="font-semibold text-white hover:text-primary-400 transition block truncate">
                    {b.marketTitle}
                  </Link>
                  <p className="text-slate-400 text-sm mt-0.5">Lựa chọn: {b.outcomeTitle}</p>
                  <p className="text-slate-500 text-xs mt-2">{new Date(b.createdAt).toLocaleString('vi-VN')}</p>
                </div>
                <div className="text-left sm:text-right shrink-0 flex items-center gap-3 sm:block">
                  <span className="font-semibold text-white">{Number(b.amount).toLocaleString()} token</span>
                  {b.payout != null && <p className="text-sm text-accent-400 font-medium">Trả: {Number(b.payout).toLocaleString()}</p>}
                  <span className={`inline-block mt-1 px-3 py-1 rounded-lg text-xs font-medium ${b.status === 'WON' ? 'bg-accent-500/20 text-accent-400' : b.status === 'LOST' ? 'bg-red-500/20 text-red-400' : 'bg-slate-600/50 text-slate-300'}`}>
                    {statusLabel[b.status] || b.status}
                  </span>
                </div>
              </div>
            </li>
          ))}
        </ul>
      )}
      {totalPages > 1 && (
        <div className="flex items-center gap-3 mt-8 justify-center">
          <button onClick={() => setPage((p) => Math.max(0, p - 1))} disabled={page === 0} className="btn-secondary">Trước</button>
          <span className="text-slate-400 text-sm">Trang {page + 1} / {totalPages}</span>
          <button onClick={() => setPage((p) => p + 1)} disabled={page >= totalPages - 1} className="btn-secondary">Sau</button>
        </div>
      )}
    </div>
  )
}
