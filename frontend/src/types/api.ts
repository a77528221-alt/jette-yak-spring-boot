/** 서버(Spring Boot)가 보내는 데이터 모양. 이름은 백엔드 DTO와 같다. */

/** 번호는 서버에서 숫자로 오지만, 주소나 화면 선택값에서는 문자열일 수 있다. */
export type Id = number | string

// ---------- 회원 ----------

/** 로그인한 회원. 로그인 응답과 프로필 조회 결과를 합쳐서 쓴다. */
export interface User {
  userId: number
  /** 예전 로그인 정보에 남아 있을 수 있는 이름 */
  id?: number
  /** 화면에 보이는 이름 */
  name?: string
  username: string
  nickname?: string
  email?: string
  /** GUAR 보호자, PROT 피보호자, USER 일반 */
  role?: string
  isAdmin?: boolean
  birthdate?: string | null
  sex?: string
  isPregnant?: number | boolean | string
  familyId?: number | null
  isDemo?: boolean
  profileImageUrl?: string | null
  pushEnabled?: number | boolean | string | null
  breakfastTime?: string
  lunchTime?: string
  dinnerTime?: string
  bedtime?: string
  message?: string
}

/** 로그인 응답 (LoginResponse) */
export interface LoginData {
  userId: number
  username: string
  nickname?: string
  email?: string
  role?: string
  isAdmin?: boolean | number
  birthdate?: string | null
  message?: string
}

export interface FamilyMember {
  userId: number
  /** 화면 표시용 이름 */
  name: string
  relation?: string
  roleLabel?: string
  nickname?: string
  username?: string
  role?: string
  isVirtual?: boolean | string
  profileImageUrl?: string | null
  familyName?: string
}

export interface FamilyInvitation {
  inviteId: number
  familyId?: number
  familyName?: string
  inviterName?: string
  senderName?: string
  createdAt?: string
}

// ---------- 캘린더 ----------

export type ScheduleType = 'prescription' | 'regular' | 'supplement'

/** 복약 일정 한 건 (ScheduleDTO) */
export interface Schedule {
  scheduleId: number
  userId?: number | null
  userName?: string | null
  userRole?: string | null
  medicationId?: string | null
  prescriptionId?: number | null
  cabinetId?: number | null
  routineId?: number | null
  name: string
  type: ScheduleType
  /** 먹을 시각 HH:mm */
  time: string
  /** 먹은 시각. null이면 아직 안 먹음 */
  takenAt: string | null
  /** DB 종류에 따라 0·1로 올 수도 있음 */
  alarmEnabled?: boolean | number | string | null
  isCancelled?: boolean | null
  scheduledDate?: string | null
  slot?: string | null
  slotLabel?: string | null
  hospitalName?: string | null
  dispensedDate?: string | null
  prescriptionPurpose?: string | null
  prescriptionNickname?: string | null
  memo?: string
  /** 예전 응답에서 쓰던 이름 */
  intakeTime?: string
  medicationName?: string
}

/** 달력 점 표시. DB 종류에 따라 숫자나 문자열로 올 수 있음 */
export interface MonthlySummary {
  scheduleDate: string
  hasPrescription: number | string
  hasRegular: number | string
  hasSupplement: number | string
}

/** 약 이름 자동완성 결과 */
export interface MedicationSearchItem {
  medicationId: string
  itemName: string
  entpName?: string | null
  /** 식약처 자료에서 쓰는 약 번호 이름 */
  itemSeq?: string
  className?: string | null
}

// ---------- 처방전·보관함 ----------

export interface PrescriptionItem {
  itemId?: number
  prescriptionId?: number
  medicationId?: string | null
  itemName?: string | null
  /** 글자 인식 결과나 예전 자료에서 쓰는 이름 */
  name?: string
  ediCode?: string | null
  entpName?: string | null
  className?: string | null
  materialName?: string | null
  efficacy?: string | null
  usageDosage?: string | null
  usageTiming?: string | null
  dailyDose?: number | string | null
  dailyFrequency?: number | string | null
  totalDays?: number | string | null
  isDiscontinued?: boolean | number | null
  caution?: string
}

export interface Prescription {
  prescriptionId: number
  userId?: number
  nickname?: string | null
  hospitalName?: string | null
  doctorName?: string | null
  dispensedDate?: string | number | null
  totalDays?: number | string | null
  prescriptionImageUrl?: string | null
  aiSummaryJson?: string | null
  hasDiscontinuedDrug?: number | null
  createdAt?: string | number | null
  /** AI가 정리한 처방 설명 */
  aiGuide?: { purpose?: string; summary?: string; [name: string]: unknown } | null
  items?: PrescriptionItem[]
}

/** 상비약(CABINET)과 영양제(ROUTINE) 보관함 */
export interface EverydayMed {
  id: Id
  rawId?: Id
  source: string
  name: string
  medicationId?: string | null
  cabinetId?: number | null
  routineId?: number | null
  entpName?: string | null
  takeTime?: string | null
  notes?: string | null
  status?: string | null
  /** 하루 권장 횟수 */
  frequency?: number | null
  dotColor?: string
}

export interface MealTimes {
  breakfast: string
  lunch: string
  dinner: string
  bedtime: string
}

export interface MealSchedule {
  weekday: MealTimes
  weekend: MealTimes
}

/** 저장·삭제 요청의 공통 응답 */
export interface ApiResult {
  success?: boolean
  message?: string
  error?: string
}

// ---------- 약 안내 ----------

/** 같이 먹으면 안 되는 약 등 식약처 주의 기록 (DUR) */
export interface DurItem {
  ingrAName?: string | null
  ingrBName?: string | null
  /** 1 임신, 2 고령자, 3 연령, 4 병용 */
  tabooType: number
  tabooEffect?: string | null
  ageBase?: string | null
  grade?: string | null
  updatedAt?: string | null
}

export interface DurResult {
  status?: string
  items: DurItem[]
}

export interface MedicationInfo {
  medicationId: string
  itemName: string
  itemImageUrl?: string | null
  entpName?: string | null
  materialName?: string | null
  etcOtcCode?: string | null
  className?: string | null
  efficacy?: string | null
  usageDosage?: string | null
  aiSummaryJson?: string | null
}

export interface MedicationGuide {
  medication: MedicationInfo
  dur?: DurResult
  source?: string
  coverage?: { sideEffects?: boolean; dur?: boolean; lifestyle?: boolean }
}

/** 내 약 관리에 등록된 약 */
export interface RegisteredMedication {
  registrationId: string
  /** PRESCRIPTION, CABINET, ROUTINE */
  source: string
  medicationId: string | null
  itemName: string
  itemImageUrl?: string | null
  entpName?: string | null
  materialName?: string | null
  useStatus: string
  periodState?: string | null
  daysRemaining?: number | null
  startDate?: string | null
  endDate?: string | null
  takeTime?: string | null
  notes?: string | null
}

/** 내가 먹는 약끼리의 주의 정보 */
export interface InteractionData {
  medications?: MedicationInfo[]
  pairs?: { left: MedicationInfo; right: MedicationInfo; items: DurItem[] }[]
  duplicates?: { left: string; right: string; ingredients: string[] }[]
}

// ---------- 커뮤니티 ----------

export interface CommunityComment {
  commentId: number
  parentCommentId?: number | null
  authorId: number
  authorName?: string | null
  authorProfileImageUrl?: string | null
  content: string
  createdAt?: string
  helpfulCount?: number
  helpfulByMe?: number
}

export type AttachmentType = 'IMAGE' | 'FILE'

export interface CommunityAttachment {
  attachmentId: number
  attachmentType: AttachmentType
  originalName: string
  fileSize?: number
  url?: string
}

export interface CommunityPost {
  postId: number
  category: string
  title: string
  content: string
  summary?: string
  authorId: number
  authorName?: string | null
  authorProfileImageUrl?: string | null
  medicationId?: string | null
  medicationName?: string | null
  experienceDuration?: string | null
  ageGroup?: string | null
  purpose?: string | null
  occurrenceTiming?: string | null
  currentlyTaking?: number
  reviewStatus?: string | null
  status?: string
  createdAt?: string
  helpfulCount?: number
  helpfulByMe?: number
  commentCount?: number
  comments?: CommunityComment[]
  attachments?: CommunityAttachment[]
}

export interface CommunityPostPage {
  items: CommunityPost[]
  total: number
  page: number
  pageSize: number
  totalPages: number
  hasMore: boolean
}
