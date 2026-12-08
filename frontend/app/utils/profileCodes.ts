export const languageCodes = ['pl','en','de','fr','es','it','pt','uk','cs','sk','nl','sv','no','da','fi','el','tr','ar','zh','ja','ko','hi']
// Stage 8B: 8 selectable styles; archived codes are shown only on records that already use them (D5).
export const styleCodes = ['backpacking','trekking','nature_wildlife','road_trip','city_break','culture_local','relax_beach','sports_extreme']
export const legacyStyleCodes = ['comfort']
export function selectableStyles(current: string[]) {
  return [...styleCodes, ...legacyStyleCodes.filter(code => current.includes(code))]
}
