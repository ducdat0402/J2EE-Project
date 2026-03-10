import { useState, useEffect } from 'react'
import { transactionsApi } from '../api/client'

const typeLabel = { BET: 'Cược', PAYOUT: 'Trả thưởng', BONUS: 'Thưởng', REFUND: 'Hoàn tiền' }

export default function Transactions() {
  const [list, setList] = useState([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  useEffect(() => {
    setLoading(true)
    transactionsApi.my({ page, size: 20 })
      .then((res) => {
        const data = res.data
        setList(data.content ?? [])
        setTotalPages(data.totalPages ?? 0)
      })
      .catch(() => setList([]))
      .finally(() => setLoading(false))
  }, [page])

  return (
    <div>
      <h1 className="page-title mb-8">Giao dịch của tôi</h1>
      {loading ? (
        <div className="flex justify-center py-16">
          <div className="loading-dots"><span /><span /><span /></div>
        </div>
      ) : list.length === 0 ? (
        <div className="empty-state">Chưa có giao dịch.</div>
      ) : (
        <ul className="space-y-3">
          {list.map((t) => (
            <li key={t.id} className="card p-4 flex flex-wrap justify-between items-center gap-3 hover:border-slate-600 transition">
              <span className="font-medium text-slate-300">{typeLabel[t.type] || t.type}</span>
              <span className={`font-semibold ${t.type === 'BET' ? 'text-red-400' : 'text-accent-400'}`}>
                {t.type === 'BET' ? '−' : '+'}{Number(t.amount).toLocaleString()}
              </span>
              <span className="text-slate-500 text-sm w-full sm:w-auto">{new Date(t.createdAt).toLocaleString('vi-VN')}</span>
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
