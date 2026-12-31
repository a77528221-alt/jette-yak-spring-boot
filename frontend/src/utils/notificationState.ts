import type { Id } from '../types/api.ts'

/* 정기 조회 때도 실시간 알림과 서버가 확인한 읽음 표시를 유지. */
interface NotificationState {
  id: string
  /** 서버에 저장된 알림인지 */
  saved?: boolean
  read?: boolean | number
  userId?: Id | null
}

export function mergeNotificationItems<T extends NotificationState>(
  previous: T[], incoming: T[], confirmedRead: Set<string> = new Set(), userId: Id | null = null,
): T[] {
  const incomingIds = new Set(incoming.map(item => item.id))
  const realtime = previous.filter(item => item.id.startsWith('realtime-dose-') && !incomingIds.has(item.id)
    && (userId == null || String(item.userId) === String(userId)))
  return [...realtime, ...incoming.map(item => ({
    ...item,
    read: item.saved ? Boolean(item.read || confirmedRead.has(item.id)) : Boolean(previous.find(old => old.id === item.id)?.read),
  }))]
}
