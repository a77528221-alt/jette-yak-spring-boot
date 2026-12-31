import type { Id, MealTimes, Prescription, Schedule } from './api.ts'

/** 메인 화면에 보이는 약 한 개. 처방약·상비약·영양제를 같은 모양으로 맞춘 것 */
export interface MedItem {
  id?: string | number
  itemId?: number
  medicationId?: string | null
  prescriptionId?: Id | null
  name: string
  itemName?: string | null
  desc?: string
  badge?: string
  dosage?: string | null
  dailyFrequency?: number | string | null
  dailyDose?: number | string | null
  totalDays?: number | string | null
  usageTiming?: string | null
  efficacy?: string | null
  usageDosage?: string | null
  materialName?: string | null
  className?: string | null
  rawClassName?: string
  caution?: string
  timing?: string
  isDiscontinued?: boolean
  dotColor?: string
  originHospital?: string | null
  originDispensedDate?: string | null
  prescriptionNickname?: string | null
  prescriptionPurpose?: string | null
}

/** 화면용으로 바꾼 처방전 */
export interface PrescriptionState {
  prescriptionId: number
  dispensedDate: string
  hospitalName: string
  doctorName: string
  nickname?: string | null
  totalDays: number | string
  hasDiscontinuedDrug?: number | null
  aiGuide?: PrescriptionAiGuide | null
  aiSummaryJson?: string | null
  items: MedItem[]
}

export type PrescriptionAiGuide = NonNullable<Prescription['aiGuide']>

export interface PrescriptionStatus {
  status: string
  badgeText: string
  badgeDetail: string
  dayNum: number
  totalDays: number
  isTaking: boolean
  startDateStr: string
  endDateStr: string
  progressPercent?: number
  diffFromStart?: number
  dMinus?: number
  /** 전체 보기에서 복용 중인 처방전 수 */
  takingCount?: number
}

/** 선택한 처방전 한 건, 또는 전체를 합친 보기(prescriptionId가 'all') */
export interface PrescriptionView extends Omit<PrescriptionState, 'prescriptionId'> {
  prescriptionId: Id
  isAll?: boolean
  allCount?: number
}

/** 전체 보기에서 처방전별로 묶은 약 */
export interface PrescriptionMedGroup {
  prescriptionId: string
  hospitalName: string
  dispensedDate: string
  nickname: string
  purpose: string
  status?: string
  dayNum?: number
  totalDays?: number | string
  items: MedItem[]
}

export type RoutineSchedule = Schedule & { scheduledTime?: string; notes?: string }
export interface RoutineCheck { taken: boolean; takenAt: string | null }
/** 날짜·처방전별로 서버에서 받은 일정과 화면에서 누른 복용 표시 */
export interface RoutineSnapshot {
  schedules?: RoutineSchedule[]
  checks?: Record<string, RoutineCheck>
}

export interface IntakeSlot {
  slot: string
  slotLabel: string
  time: string
}

/** 오늘 먹을 약 한 줄 */
export interface RoutineItem extends IntakeSlot {
  id: string
  scheduleId?: number | null
  scheduleIds?: number[]
  name: string
  dotColor?: string
  taken: boolean
  takenAt?: string | null
  type: string
  orderIndex?: number
  medicationId?: string | null
  prescriptionId?: Id | null
  originHospital?: string | null
  originDispensedDate?: string | null
  hospitalName?: string | null
  dispensedDate?: string | null
  prescriptionNickname?: string | null
  prescriptionPurpose?: string | null
  className?: string | null
  efficacy?: string | null
  dosage?: string | null
  caution?: string
  rawMed?: MedItem
  rawClassName?: string
  /** 서버의 일정 종류 */
  rawType?: string
  notes?: string
  isPouch?: false
}

/** 같은 처방전·같은 시간의 약을 묶은 약봉투 */
export interface RoutinePouch {
  isPouch: true
  pouchKey: string
  id: string
  prescriptionId: Id
  slot: string
  slotLabel: string
  time: string
  originHospital: string
  dispensedDate: string
  nickname?: string | null
  purpose?: string | null
  items: RoutineItem[]
}

export interface MedicationNote {
  category: string
  text: string
  highlight?: boolean
}

export interface MedicationNotes {
  hasDiscontinued: boolean
  badgeText: string
  badgeType: string
  points: MedicationNote[]
}

/** 'jette-intake-updated' 이벤트에 담기는 값 */
export type IntakeEvent = CustomEvent<{ userId?: Id; date?: string; origin?: string } | undefined>

/** 'NEW_MEDICATION_ALARM' 이벤트에 담기는 값 */
export type DoseAlarmEvent = CustomEvent<{ time: string; name: string; date?: string; isPreAlarm?: boolean } | undefined>

export type MealTimeInput = Partial<MealTimes>

/** 상세 창을 열 때 넘기는 약 */
export type MedDetail = (MedItem | RoutineItem) & Partial<Pick<MedItem, 'badge' | 'desc' | 'rawClassName'>> & { usage?: string }
