import type { DurItem, InteractionData, RegisteredMedication } from './api.ts'

/** 챗봇에서 고를 수 있는 약 (MedicationChatDto) */
export interface ChatMedication {
  itemSeq: string
  itemName: string
  entpName?: string | null
  materialName?: string | null
  className?: string | null
  etcOtcCode?: string | null
  efficacy?: string | null
  usageDosage?: string | null
  ediCode?: string | null
  isDiscontinued?: number | null
  updatedAt?: string | null
  durEvidence?: DurItem[]
}

/** 주의정보 묶음 (임신, 고령자 등) */
export interface DurReport {
  label: string
  total: number
  items: DurItem[]
}

/** 상세 조건 검색 요청 */
export interface CatalogQuery {
  kind: string
  filters: { field: string; value: string }[]
  tabooType: number
  grade: string
  ageBase: string
  status: string
}

interface CatalogPage {
  query: CatalogQuery
  page: number
  total: number
  hasMore: boolean
}
/** kind 값에 따라 items의 모양이 달라진다. */
export type CatalogResult = CatalogPage & (
  | { kind: 'DUR'; items: DurItem[] }
  | { kind: 'MEDICATIONS'; items: ChatMedication[] }
)


/** 질문 하나에 대한 서버의 답변 */
export interface ChatAnswer {
  answer: string | null
  sources: ChatMedication[]
  /** 이름이 비슷한 약이 여럿일 때 고를 목록 */
  choices: ChatMedication[]
  choiceKeyword?: string
  choiceTotal?: number
  comparison?: InteractionData | null
  registeredMedications?: RegisteredMedication[] | null
  loginRequired?: boolean
  catalog?: CatalogResult | null
  durReports?: DurReport[] | null
  durNotice?: string | null
  conversationMode?: boolean
  /** EMERGENCY 응급, PROMPT 빠른 상담 필요 */
  urgency?: string | null
  aiSupplemented?: boolean
  evidenceLimited?: boolean
  evidenceWarning?: string | null
  followUpQuestions?: string[]
  seconds?: number | string
  activeMedication?: ChatMedication | null
}

/** 화면에 보이는 질문과 답변 한 쌍 */
export interface ChatMessage extends ChatAnswer {
  id: string
  question: string
  choiceLabel?: string
  selections?: Record<string, string>
  choicePage?: number
  failed?: boolean
}

export interface ChatHistoryItem {
  conversationId: number
  title: string
  updatedAt?: string
  messageCount?: number
}
