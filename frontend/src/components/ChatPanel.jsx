import { useEffect, useRef, useState } from 'react'
import { chatApi } from '../api/client'
import { useAuth } from '../context/AuthContext'

export default function ChatPanel() {
  const { user } = useAuth()
  const [messages, setMessages] = useState([])
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')
  const [lastId, setLastId] = useState(null)
  const [open, setOpen] = useState(true)
  const listRef = useRef(null)

  useEffect(() => {
    let cancelled = false

    const fetchMessages = async (mode = 'initial') => {
      try {
        const { data } = await chatApi.list(mode === 'poll' ? lastId : null)
        if (cancelled) return
        if (Array.isArray(data) && data.length > 0) {
          setMessages((prev) => {
            const merged = mode === 'poll' ? [...prev, ...data] : data
            const dedup = []
            const seen = new Set()
            for (const m of merged) {
              if (!seen.has(m.id)) {
                seen.add(m.id)
                dedup.push(m)
              }
            }
            return dedup
          })
          setLastId(data[data.length - 1].id)
        } else if (mode === 'initial') {
          setMessages(data || [])
        }
      } catch {
        if (mode === 'initial') setError('Không tải được chat.')
      }
    }

    fetchMessages('initial')

    const interval = setInterval(() => {
      if (!cancelled) fetchMessages('poll')
    }, 4000)

    return () => {
      cancelled = true
      clearInterval(interval)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    if (listRef.current) {
      listRef.current.scrollTop = listRef.current.scrollHeight
    }
  }, [messages, open])

  const handleSend = async (e) => {
    e.preventDefault()
    if (!input.trim() || !user) return
    setSending(true)
    setError('')
    try {
      const { data } = await chatApi.send(input.trim())
      setMessages((prev) => [...prev, data])
      setLastId(data.id)
      setInput('')
    } catch {
      setError('Gửi tin nhắn thất bại.')
    } finally {
      setSending(false)
    }
  }

  if (!user) return null

  return (
    <div className="fixed bottom-4 right-4 z-20 max-w-sm w-[320px] text-sm">
      <div className="card shadow-card-hover border border-slate-700/80 bg-slate-900/95 backdrop-blur">
        <button
          type="button"
          onClick={() => setOpen((v) => !v)}
          className="w-full flex items-center justify-between px-4 py-2.5 border-b border-slate-700/80 hover:bg-slate-800/80 transition rounded-t-2xl"
        >
          <span className="font-semibold text-slate-100">Chat thế giới</span>
          <span className="text-xs text-slate-400">{open ? 'Thu gọn' : 'Mở'}</span>
        </button>
        {open && (
          <>
            <div ref={listRef} className="max-h-64 overflow-y-auto px-3.5 py-3 space-y-2 text-xs">
              {messages.length === 0 ? (
                <p className="text-slate-500 text-center">Chưa có tin nhắn. Hãy là người đầu tiên!</p>
              ) : (
                messages.map((m) => (
                  <div key={m.id} className="flex flex-col">
                    <span className="text-[11px] text-slate-400">
                      <span className="font-medium text-slate-200">{m.username}</span>{' '}
                      <span>
                        {m.createdAt
                          ? new Date(m.createdAt).toLocaleTimeString('vi-VN', {
                              hour: '2-digit',
                              minute: '2-digit',
                            })
                          : ''}
                      </span>
                    </span>
                    <span className="text-slate-100 break-words">{m.content}</span>
                  </div>
                ))
              )}
            </div>
            <form onSubmit={handleSend} className="border-t border-slate-700/80 px-3.5 py-2.5 space-y-1">
              {error && <p className="text-red-400 text-[11px]">{error}</p>}
              <div className="flex gap-2">
                <input
                  type="text"
                  value={input}
                  onChange={(e) => setInput(e.target.value)}
                  placeholder="Nhập tin nhắn..."
                  className="input-field flex-1 px-3 py-1.5 text-xs"
                  maxLength={500}
                />
                <button
                  type="submit"
                  disabled={sending || !input.trim()}
                  className="btn-primary px-3 py-1.5 text-xs shrink-0"
                >
                  Gửi
                </button>
              </div>
            </form>
          </>
        )}
      </div>
    </div>
  )
}

