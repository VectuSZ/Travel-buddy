export function tripDate(date:string, locale:string) {
 return new Intl.DateTimeFormat(locale==='en'?'en-GB':'pl-PL',{day:'2-digit',month:locale==='en'?'long':'2-digit',year:'numeric',timeZone:'UTC'}).format(new Date(date+'T00:00:00Z'))
}
