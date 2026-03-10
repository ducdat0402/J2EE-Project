import { useState, useEffect } from 'react'
import { usersApi } from '../api/client'

export default function Leaderboard() {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    usersApi.leaderboard({ page: 0, size: 20 })
      .then((res) => setUsers(Array.isArray(res.data) ? res.data : []))
      .catch(() => setUsers([]))
      .finally(() => setLoading(false))
  }, [])

  return (
    <div>
      <h1 className="page-title mb-8">Bảng xếp hạng</h1>
      <p className="text-slate-400 mb-6">Top 20 theo số dư token</p>
      {loading ? (
        <div className="flex justify-center py-16">
          <div className="loading-dots"><span /><span /><span /></div>
        </div>
      ) : users.length === 0 ? (
        <div className="empty-state">Chưa có dữ liệu.</div>
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="text-left text-slate-400 border-b border-slate-700 bg-slate-800/50">
                  <th className="px-5 py-4 font-medium">#</th>
                  <th className="px-5 py-4 font-medium">Tên</th>
                  <th className="px-5 py-4 font-medium text-right">Số dư (token)</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u, i) => (
                  <tr key={u.id} className="border-b border-slate-700/80 last:border-0 hover:bg-slate-800/30 transition">
                    <td className="px-5 py-4 text-slate-500 font-medium">{i + 1}</td>
                    <td className="px-5 py-4 font-semibold text-white">{u.username}</td>
                    <td className="px-5 py-4 text-right font-semibold text-accent-400">{Number(u.balance ?? 0).toLocaleString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}
