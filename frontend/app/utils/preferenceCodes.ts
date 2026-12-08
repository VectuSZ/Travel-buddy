// Stage 8B profile preferences; must match backend profiles.Preferences (PLAN-8 §7.2).
export type PreferenceKind = 'one' | 'many' | 'scale'
export interface PreferenceField { key: string; kind: PreferenceKind; codes: string[]; max?: number }
export const preferenceFields: PreferenceField[] = [
  { key: 'pace', kind: 'one', codes: ['calm', 'moderate', 'intense'] },
  { key: 'activityLevel', kind: 'one', codes: ['low', 'medium', 'high'] },
  { key: 'experience', kind: 'one', codes: ['beginner', 'intermediate', 'experienced'] },
  { key: 'motivations', kind: 'many', max: 5, codes: ['discovery', 'adventure', 'nature', 'rest', 'meeting_people', 'local_culture', 'personal_growth', 'low_cost', 'independence'] },
  { key: 'organizationStyle', kind: 'one', codes: ['self_full', 'together', 'mixed', 'others_organize'] },
  { key: 'groupRole', kind: 'one', codes: ['co_decide', 'single_coordinator', 'selected_influence', 'assigned_tasks', 'join_ready'] },
  { key: 'togetherScale', kind: 'scale', codes: ['1', '2', '3', '4', '5'] },
  { key: 'groupSize', kind: 'one', codes: ['two', 'three_four', 'five_six', 'seven_ten', 'depends'] },
  { key: 'meetBefore', kind: 'many', max: 4, codes: ['in_person', 'text', 'video', 'joint_planning'] },
  { key: 'spendingLevel', kind: 'one', codes: ['saving', 'moderate', 'comfort'] },
  { key: 'accommodationStandard', kind: 'one', codes: ['camping', 'campervan', 'hostel', 'room_apartment', 'hotel'] },
]
export type Preferences = Record<string, string | number | string[]>
