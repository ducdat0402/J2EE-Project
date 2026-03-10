import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { marketsApi } from '../api/client'

export default function CreateMarket() {
  const navigate = useNavigate()
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [closeTime, setCloseTime] = useState('')
  const [outcomes, setOutcomes] = useState(['', ''])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const addOutcome = () => setOutcomes((o) => [...o, ''])
  const removeOutcome = (i) => setOutcomes((o) => o.filter((_, j) => j !== i))
  const setOutcome = (i, v) => setOutcomes((o) => { const n = [...o]; n[i] = v; return n })

  const handleSubmit = async (e) => {
    e.preventDefault()
    const list = outcomes.filter((s) => s.trim())
    if (list.length < 2) {
      setError('Cần ít nhất 2 lựa chọn.')
      return
    }
    setError('')
    setLoading(true)
    try {
      const { data } = await marketsApi.create({
        title: title.trim(),
        description: description.trim() || null,
        closeTime: closeTime || null,
        outcomes: list.map((t) => ({ title: t.trim() })),
      })
      navigate(`/markets/${data.id}`)
    } catch (err) {
      setError(err.response?.data?.message || 'Tạo market thất bại.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-xl">
      <h1 className="page-title mb-2">Tạo market mới</h1>
      <p className="text-slate-400 text-sm mb-8">Điền thông tin và ít nhất 2 lựa chọn để tạo thị trường dự đoán</p>
      <div className="card p-6 sm:p-8">
        <form onSubmit={handleSubmit} className="space-y-5">
          {error && (
            <div className="bg-red-500/10 border border-red-500/40 text-red-400 px-4 py-3 rounded-xl text-sm">
              {error}
            </div>
          )}
          <div>
            <label className="block text-sm font-medium text-slate-300 mb-2">Tiêu đề *</label>
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="input-field"
              placeholder="VD: Bitcoin lên 100k USD năm 2026?"
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-300 mb-2">Mô tả</label>
            <textarea
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              className="input-field resize-y min-h-[80px]"
              placeholder="Mô tả ngắn (tùy chọn)"
              rows={3}
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-300 mb-2">Thời gian đóng *</label>
            <input
              type="datetime-local"
              value={closeTime}
              onChange={(e) => setCloseTime(e.target.value)}
              className="input-field"
              required
            />
          </div>
          <div>
            <div className="flex justify-between items-center mb-3">
              <label className="text-sm font-medium text-slate-300">Lựa chọn (ít nhất 2) *</label>
              <button type="button" onClick={addOutcome} className="text-primary-400 hover:text-primary-300 text-sm font-medium">
                + Thêm lựa chọn
              </button>
            </div>
            <div className="space-y-3">
              {outcomes.map((v, i) => (
                <div key={i} className="flex gap-2 items-center">
                  <input
                    type="text"
                    value={v}
                    onChange={(e) => setOutcome(i, e.target.value)}
                    placeholder={`Lựa chọn ${i + 1}`}
                    className="input-field flex-1 py-2.5"
                  />
                  {outcomes.length > 2 && (
                    <button type="button" onClick={() => removeOutcome(i)} className="p-2 text-slate-400 hover:text-red-400 rounded-lg hover:bg-red-500/10 transition shrink-0">
                      ×
                    </button>
                  )}
                </div>
              ))}
            </div>
          </div>
          <button type="submit" disabled={loading} className="btn-primary w-full py-3">
            {loading ? 'Đang tạo...' : 'Tạo market'}
          </button>
        </form>
      </div>
    </div>
  )
}
