import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { marketsApi } from '../api/client'

const statusLabel = { OPEN: 'Mở', CLOSED: 'Đã đóng', RESOLVED: 'Đã kết quả' }
const statusClass = {
  OPEN: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40',
  CLOSED: 'bg-slate-500/20 text-slate-400 border-slate-500/40',
  RESOLVED: 'bg-primary-500/20 text-primary-400 border-primary-500/40',
}

export default function Markets() {
  const [markets, setMarkets] = useState([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [status, setStatus] = useState('')

  useEffect(() => {
    setLoading(true)
    marketsApi.list({ page, size: 10, status: status || undefined })
      .then((res) => {
        setMarkets(res.data.content ?? res.data)
        setTotalPages(res.data.totalPages ?? 0)
      })
      .catch(() => setMarkets([]))
      .finally(() => setLoading(false))
  }, [page, status])

  return (
    <div>
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-8">
        <h1 className="page-title">Thị trường dự đoán</h1>
        <select
          value={status}
          onChange={(e) => { setStatus(e.target.value); setPage(0) }}
          className="input-field w-full sm:w-auto max-w-[180px] py-2.5"
        >
          <option value="">Tất cả trạng thái</option>
          <option value="OPEN">Mở</option>
          <option value="CLOSED">Đã đóng</option>
          <option value="RESOLVED">Đã kết quả</option>
        </select>
      </div>
      {loading ? (
        <div className="flex justify-center py-16">
          <div className="loading-dots">
            <span /><span /><span />
          </div>
        </div>
      ) : markets.length === 0 ? (
        <div className="empty-state">
          Chưa có market nào. <span className="text-slate-300">Tạo market đầu tiên nhé!</span>
        </div>
      ) : (
        <ul className="space-y-4">
          {markets.map((m) => (
            <li key={m.id}>
              <Link
                to={`/markets/${m.id}`}
                className="block card-hover p-5"
              >
                <div className="flex justify-between items-start gap-4">
                  <div className="min-w-0 flex-1">
                    <h2 className="font-semibold text-lg text-white truncate">{m.title}</h2>
                    {m.description && <p className="text-slate-400 text-sm mt-1 line-clamp-2">{m.description}</p>}
                    <p className="text-slate-500 text-xs mt-3">
                      Đóng: {new Date(m.closeTime).toLocaleString('vi-VN')}
                    </p>
                  </div>
                  <span className={`shrink-0 px-3 py-1 rounded-lg text-xs font-medium border ${statusClass[m.status] || 'bg-slate-500/20 text-slate-400'}`}>
                    {statusLabel[m.status] || m.status}
                  </span>
                </div>
              </Link>
            </li>
          ))}
        </ul>
      )}
      {totalPages > 1 && (
        <div className="flex items-center gap-3 mt-8 justify-center">
          <button
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            disabled={page === 0}
            className="btn-secondary disabled:opacity-50"
          >
            Trước
          </button>
          <span className="text-slate-400 text-sm">Trang {page + 1} / {totalPages}</span>
          <button
            onClick={() => setPage((p) => p + 1)}
            disabled={page >= totalPages - 1}
            className="btn-secondary disabled:opacity-50"
          >
            Sau
          </button>
        </div>
      )}
    </div>
  )
}
