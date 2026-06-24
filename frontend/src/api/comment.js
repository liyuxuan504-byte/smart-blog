import request from './request'

export function getComments(articleId) {
  return request.get(`/articles/${articleId}/comments`)
}

export function createComment(articleId, data) {
  return request.post(`/articles/${articleId}/comments`, data)
}

export function deleteComment(articleId, commentId) {
  return request.delete(`/articles/${articleId}/comments/${commentId}`)
}
