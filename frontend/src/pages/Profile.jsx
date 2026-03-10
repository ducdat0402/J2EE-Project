import { useState } from 'react'
import { usersApi } from '../api/client'
import { useAuth } from '../context/AuthContext'

export default function Profile() {
  const { user: authUser, login } = useAuth()
  const [username, setUsername] = useState(authUser?.username ?? '')
  const [saving, setSaving] = useState(false)
  const [message, setMessage] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSaving(true)
    setMessage('')
    try {
      const { data } = await usersApi.updateMe({ username })
      login(localStorage.getItem('token'), data)
      setMessage('Đã cập nhật.')
    } catch (err) {
      setMessage(err.response?.data?.message || 'Cập nhật thất bại.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="max-w-md">
      <h1 className="page-title mb-8">Hồ sơ</h1>
      <div className="card p-6 mb-6">
        <div className="space-y-4">
          <div>
            <p className="text-slate-400 text-sm">Email</p>
            <p className="font-medium text-white mt-1">{authUser?.email}</p>
          </div>
          <div>
            <p className="text-slate-400 text-sm">Số dư</p>
            <p className="font-semibold text-accent-400 text-lg mt-1">{Number(authUser?.balance ?? 0).toLocaleString()} token</p>
          </div>
        </div>
      </div>
      <div className="card p-6">
        <h2 className="font-semibold text-white mb-4">Chỉnh sửa thông tin</h2>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-300 mb-2">Tên hiển thị</label>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              className="input-field"
              minLength={2}
            />
          </div>
          {message && <p className={message.includes('thất bại') ? 'text-red-400 text-sm' : 'text-accent-400 text-sm'}>{message}</p>}
          <button type="submit" disabled={saving} className="btn-primary">
            {saving ? 'Đang lưu...' : 'Lưu thay đổi'}
          </button>
        </form>
      </div>
    </div>
  )
}
