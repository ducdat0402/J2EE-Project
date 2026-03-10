import { useEffect, useState } from 'react'
import { statusApi } from '../api/client'
import { useAuth } from '../context/AuthContext'

export default function StatusFeed() {
  const { user } = useAuth()
  const [statuses, setStatuses] = useState([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [creating, setCreating] = useState(false)
  const [content, setContent] = useState('')
  const [error, setError] = useState('')
  const [expandedComments, setExpandedComments] = useState({})
  const [commentInputs, setCommentInputs] = useState({})
  const [commentLoading, setCommentLoading] = useState({})

  const fetchFeed = async (pageIndex = page) => {
    setLoading(true)
    try {
      const { data } = await statusApi.list({ page: pageIndex, size: 10 })
      setStatuses(data.content ?? [])
      setTotalPages(data.totalPages ?? 0)
      setPage(data.number ?? pageIndex)
    } catch (e) {
      console.error(e)
      setStatuses([])
      setTotalPages(0)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchFeed(0)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const handleCreate = async (e) => {
    e.preventDefault()
    if (!user || !content.trim()) return
    setCreating(true)
    setError('')
    try {
      await statusApi.create({ content: content.trim() })
      setContent('')
      fetchFeed(0)
    } catch (err) {
      setError(err.response?.data?.message || 'Đăng status thất bại.')
    } finally {
      setCreating(false)
    }
  }

  const updateStatusInList = (updated) => {
    setStatuses((prev) => prev.map((s) => (s.id === updated.id ? updated : s)))
  }

  const handleReaction = async (status, type) => {
    if (!user) return
    try {
      let res
      if (status.myReaction === type) {
        res = await statusApi.clearReaction(status.id)
      } else if (type === 'LIKE') {
        res = await statusApi.like(status.id)
      } else {
        res = await statusApi.dislike(status.id)
      }
      updateStatusInList(res.data)
    } catch (e) {
      console.error(e)
    }
  }

  const toggleComments = async (statusId) => {
    setExpandedComments((prev) => {
      const isOpen = prev[statusId]?.open
      if (isOpen) {
        return { ...prev, [statusId]: { ...prev[statusId], open: false } }
      }
      return { ...prev, [statusId]: { ...(prev[statusId] || {}), open: true } }
    })
    if (!expandedComments[statusId]?.loaded) {
      try {
        const { data } = await statusApi.listComments(statusId)
        setExpandedComments((prev) => ({
          ...prev,
          [statusId]: { open: true, loaded: true, comments: data || [] },
        }))
      } catch (e) {
        console.error(e)
      }
    }
  }

  const handleAddComment = async (statusId) => {
    if (!user) return
    const text = commentInputs[statusId]?.trim()
    if (!text) return
    setCommentLoading((prev) => ({ ...prev, [statusId]: true }))
    try {
      const { data } = await statusApi.addComment(statusId, { content: text })
      setExpandedComments((prev) => ({
        ...prev,
        [statusId]: {
          open: true,
          loaded: true,
          comments: [...(prev[statusId]?.comments || []), data],
        },
      }))
      setCommentInputs((prev) => ({ ...prev, [statusId]: '' }))
      // tăng commentCount trên status
      setStatuses((prev) =>
        prev.map((s) => (s.id === statusId ? { ...s, commentCount: (s.commentCount || 0) + 1 } : s)),
      )
    } catch (e) {
      console.error(e)
    } finally {
      setCommentLoading((prev) => ({ ...prev, [statusId]: false }))
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="page-title mb-2">Bảng trạng thái</h1>
        <p className="text-slate-400 text-sm">
          Đăng cảm nghĩ về app, các market đang có, hoặc xu hướng bạn nghĩ sẽ thắng.
        </p>
      </div>

      {user ? (
        <div className="card p-5 sm:p-6">
          <form onSubmit={handleCreate} className="space-y-3">
            {error && <p className="text-red-400 text-sm">{error}</p>}
            <textarea
              value={content}
              onChange={(e) => setContent(e.target.value)}
              className="input-field min-h-[80px] resize-y"
              placeholder="Bạn đang nghĩ gì?"
              maxLength={500}
            />
            <div className="flex items-center justify-between text-xs text-slate-500">
              <span>{content.length}/500</span>
              <button type="submit" disabled={creating || !content.trim()} className="btn-primary px-4 py-2">
                {creating ? 'Đang đăng...' : 'Đăng status'}
              </button>
            </div>
          </form>
        </div>
      ) : (
        <div className="card p-4 text-sm text-slate-400">
          Đăng nhập để đăng status, like/dislike và bình luận.
        </div>
      )}

      {loading ? (
        <div className="flex justify-center py-12">
          <div className="loading-dots">
            <span />
            <span />
            <span />
          </div>
        </div>
      ) : statuses.length === 0 ? (
        <div className="empty-state">Chưa có status nào.</div>
      ) : (
        <div className="space-y-4">
          {statuses.map((s) => {
            const exp = expandedComments[s.id] || { open: false, comments: [] }
            return (
              <div key={s.id} className="card p-5 sm:p-6">
                <div className="flex justify-between items-start gap-3">
                  <div>
                    <p className="font-semibold text-slate-100">{s.username}</p>
                    <p className="text-xs text-slate-500 mt-0.5">
                      {s.createdAt ? new Date(s.createdAt).toLocaleString('vi-VN') : ''}
                    </p>
                  </div>
                </div>
                <p className="mt-3 text-slate-100 whitespace-pre-line break-words">{s.content}</p>
                <div className="mt-4 flex flex-wrap items-center gap-3 text-xs">
                  <button
                    type="button"
                    disabled={!user}
                    onClick={() => handleReaction(s, 'LIKE')}
                    className={`px-3 py-1.5 rounded-full border text-xs font-medium transition ${
                      s.myReaction === 'LIKE'
                        ? 'bg-primary-500/20 border-primary-400 text-primary-300'
                        : 'bg-slate-800/60 border-slate-600 text-slate-200 hover:border-primary-400 hover:text-primary-300'
                    } ${!user ? 'opacity-60 cursor-not-allowed' : ''}`}
                  >
                    👍 {s.likeCount || 0}
                  </button>
                  <button
                    type="button"
                    disabled={!user}
                    onClick={() => handleReaction(s, 'DISLIKE')}
                    className={`px-3 py-1.5 rounded-full border text-xs font-medium transition ${
                      s.myReaction === 'DISLIKE'
                        ? 'bg-red-500/20 border-red-400 text-red-300'
                        : 'bg-slate-800/60 border-slate-600 text-slate-200 hover:border-red-400 hover:text-red-300'
                    } ${!user ? 'opacity-60 cursor-not-allowed' : ''}`}
                  >
                    👎 {s.dislikeCount || 0}
                  </button>
                  <button
                    type="button"
                    onClick={() => toggleComments(s.id)}
                    className="text-slate-300 hover:text-primary-300 transition"
                  >
                    💬 {s.commentCount || 0} bình luận
                  </button>
                </div>
                {exp.open && (
                  <div className="mt-4 border-t border-slate-700/80 pt-3 space-y-3">
                    {exp.comments?.length ? (
                      exp.comments.map((c) => (
                        <div key={c.id} className="text-xs">
                          <p className="font-semibold text-slate-100">{c.username}</p>
                          <p className="text-[11px] text-slate-500">
                            {c.createdAt ? new Date(c.createdAt).toLocaleString('vi-VN') : ''}
                          </p>
                          <p className="mt-0.5 text-slate-200 whitespace-pre-line break-words">{c.content}</p>
                        </div>
                      ))
                    ) : (
                      <p className="text-xs text-slate-500">Chưa có bình luận nào.</p>
                    )}
                    <div className="flex items-center gap-2">
                      <input
                        type="text"
                        value={commentInputs[s.id] || ''}
                        onChange={(e) =>
                          setCommentInputs((prev) => ({
                            ...prev,
                            [s.id]: e.target.value,
                          }))
                        }
                        placeholder={user ? 'Viết bình luận...' : 'Đăng nhập để bình luận'}
                        className="input-field px-3 py-2 text-xs"
                        disabled={!user}
                        maxLength={500}
                      />
                      <button
                        type="button"
                        disabled={!user || !commentInputs[s.id]?.trim() || commentLoading[s.id]}
                        onClick={() => handleAddComment(s.id)}
                        className="btn-secondary px-3 py-2 text-xs shrink-0"
                      >
                        Gửi
                      </button>
                    </div>
                  </div>
                )}
              </div>
            )
          })}
        </div>
      )}

      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-3 mt-4">
          <button
            type="button"
            onClick={() => fetchFeed(Math.max(0, page - 1))}
            disabled={page === 0}
            className="btn-secondary"
          >
            Trước
          </button>
          <span className="text-slate-400 text-sm">
            Trang {page + 1} / {totalPages}
          </span>
          <button
            type="button"
            onClick={() => fetchFeed(Math.min(totalPages - 1, page + 1))}
            disabled={page >= totalPages - 1}
            className="btn-secondary"
          >
            Sau
          </button>
        </div>
      )}
    </div>
  )
}

