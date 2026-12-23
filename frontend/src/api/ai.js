import request from '@/utils/request'

export const chatApi = (data) => request.post('/ai/chat', data)
export const aiHistoryApi = (sessionId) => request.get('/ai/history', { params: { sessionId } })
export const clearChatApi = (sessionId) => request.delete('/ai/chat', { params: { sessionId } })
export const suggestionsApi = () => request.get('/ai/suggestions')
