import {test,expect} from '@playwright/test'
import {execFileSync} from 'node:child_process'
test('report by A, ADMIN confirms hiding, filters, reporter, anonymous 404',async({browser})=>{
 test.skip(process.env.E2E_SETUP_ADMIN!=='1','Requires explicit local test admin setup')
 const base=process.env.E2E_BASE_URL||'http://localhost:3000',stamp=Date.now()
 let adminId=''
 const psql='psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
 // Override only the database of the psql child process used for the fixture.
 const databaseOption=process.env.E2E_POSTGRES_DB?['-e','POSTGRES_DB='+process.env.E2E_POSTGRES_DB]:[]
 const contexts=await Promise.all([browser.newContext({baseURL:base}),browser.newContext({baseURL:base}),browser.newContext({baseURL:base})])
 try{
  async function write(i:number,url:string,data:object,method='POST'){
   const r=contexts[i]!.request,csrf=await (await r.get('/api/v1/auth/csrf')).json()
   return r.fetch(url,{method,data,headers:{Origin:base,'X-CSRF-TOKEN':csrf.token}})
  }
  for(let i=0;i<2;i++){
   expect((await write(i,'/api/v1/auth/register',{email:'mod-'+stamp+'-'+i+'@example.test',password:'Long moderation test password 123!',passwordConfirmation:'Long moderation test password 123!',locale:'pl',acceptTerms:true,termsVersion:'local-draft-2'})).status()).toBe(201)
   await write(i,'/api/v1/me/profile',{version:0,displayName:'Moderation tester '+i,age:30,languages:['pl'],travelStyles:['trekking']},'PATCH')
   await write(i,'/api/v1/me/contacts',{contactEmail:'secret-mod-'+stamp+'@example.test'},'PUT')
  }
  const admin=await (await contexts[1]!.request.get('/api/v1/me')).json()
  adminId=admin.userId
  expect(admin.userId).toMatch(/^[0-9a-f-]{36}$/)
  // Promote only this freshly registered fixture, never an existing account.
  execFileSync('docker',['compose','exec','-T',...databaseOption,'postgres','sh','-c',psql],{cwd:'..',input:"UPDATE users SET role='ADMIN' WHERE id='"+admin.userId+"' AND email='mod-"+stamp+"-1@example.test';",stdio:['pipe','pipe','pipe']})
  const trip=await (await write(0,'/api/v1/trips',{title:'Reported trip '+stamp,itinerary:'Travel plan',lookingFor:'People',contentLanguage:'pl',dateMode:'EXACT',dateFrom:'2027-08-01',dateTo:'2027-08-03',targetPeople:4,budgetMin:100,budgetMax:500,styles:['trekking'],locations:[{countryCode:'PL'}]})).json()
  const sitemap=async()=> (await contexts[2]!.request.get('/sitemap.xml')).text()
  expect(await sitemap()).not.toContain(trip.id)
  const publication=await write(0,'/api/v1/trips/'+trip.id+'/publish',{version:trip.version})
  expect(publication.status()).toBe(200)
  const published=await publication.json()
  const closed=await write(0,'/api/v1/trips/'+trip.id+'/close',{version:published.version})
  expect(closed.status()).toBe(200)
  const closedPage=await contexts[2]!.request.get('/pl/wyprawy/'+trip.id+'/'+published.slug)
  expect(closedPage.status()).toBe(200)
  expect(await closedPage.text()).toContain('Zamknięta')
  const a=await contexts[0]!.newPage(),moderator=await contexts[1]!.newPage(),anonymous=await contexts[2]!.newPage()
  expect(await (await anonymous.request.get('/sitemap.xml')).text()).toContain(trip.id)
  await a.goto('/trips/'+trip.id)
  await a.getByRole('link',{name:'Zgłoś',exact:true}).click()
  await a.locator('[name=category]').selectOption('SPAM')
  await a.locator('[name=reportDescription]').fill('Report description '+stamp)
  await a.locator('[name=goodFaith]').check()
  await a.getByRole('button',{name:'Weryfikuj lokalnie'}).click()
  await a.getByRole('button',{name:'Wyślij zgłoszenie'}).click()
  await expect(a.getByRole('status')).toContainText('Zgłoszenie przyjęto')
  const denied=await contexts[0]!.request.get('/api/v1/admin/reports')
  expect(denied.status()).toBe(403)
  await moderator.goto('/moderation')
  const report=moderator.locator('article').filter({hasText:'Report description '+stamp})
  await expect(report).toBeVisible()
  // Remark 7: the logged-in reporter is shown to the admin.
  await expect(report.locator('.reporter')).toContainText('Moderation tester 0')
  // Remarks 4 and 11: state-dependent buttons, confirmation dialog with a required reason.
  await expect(report.getByRole('button',{name:'Przywróć wyprawę'})).toBeDisabled()
  await report.getByRole('button',{name:'Ukryj wyprawę'}).click()
  const dialog=moderator.getByRole('dialog')
  await expect(dialog).toContainText('Ukryć wyprawę?')
  await dialog.getByRole('button',{name:'Ukryj wyprawę'}).click()
  await expect(dialog.getByRole('alert')).toContainText('Podaj uzasadnienie')
  await expect(dialog.locator('[name=reason]')).toHaveAttribute('aria-invalid','true')
  await dialog.getByRole('button',{name:'Anuluj'}).click()
  await expect(report.getByRole('button',{name:'Ukryj wyprawę'})).toBeEnabled()
  await report.getByRole('button',{name:'Ukryj wyprawę'}).click()
  await dialog.locator('[name=reason]').fill('Reviewed: spam content')
  await dialog.getByRole('button',{name:'Ukryj wyprawę'}).click()
  // Remark 5: a specific result message.
  await expect(moderator.getByRole('status').filter({hasText:'Wyprawa ukryta'})).toBeVisible()
  await expect(report.getByRole('button',{name:'Ukryj wyprawę'})).toBeDisabled()
  await expect(report.getByRole('button',{name:'Przywróć wyprawę'})).toBeEnabled()
  await report.getByRole('button',{name:'Rozstrzygnij',exact:true}).click()
  await dialog.locator('[name=reason]').fill('Resolved: spam content')
  await dialog.getByRole('button',{name:'Rozstrzygnij'}).click()
  await expect(moderator.getByRole('status').filter({hasText:'Zgłoszenie rozstrzygnięte'})).toBeVisible()
  await expect(report).toHaveCount(0)
  // Remarks 3 and 6: tab and filters are kept in the URL.
  await moderator.goto('/moderation?tab=trips&status=RESOLVED&target=HIDDEN')
  await moderator.reload()
  await expect(moderator.locator('article').filter({hasText:'Report description '+stamp})).toBeVisible()
  await moderator.goto('/moderation?tab=trips&status=RESOLVED&target=VISIBLE')
  await expect(moderator.locator('article').filter({hasText:'Report description '+stamp})).toHaveCount(0)
  expect(await (await anonymous.request.get('/sitemap.xml')).text()).not.toContain(trip.id)
  await anonymous.goto('/pl/wyprawy?country=PL')
  await expect(anonymous.locator('main')).not.toContainText('Reported trip '+stamp)
  const response=await anonymous.goto('/trips/'+trip.id)
  expect(response!.status()).toBe(404)
  const html=await response!.text()
  expect(html).not.toContain('secret-mod-'+stamp)
  expect(html).not.toContain('Report description '+stamp)
  const owner=await (await contexts[0]!.request.get('/api/v1/me')).json()
  await anonymous.goto('/en/report?user='+owner.userId)
  await anonymous.locator('[name=reporterName]').fill('Anonymous tester')
  await anonymous.locator('[name=reporterEmail]').fill('anonymous-'+stamp+'@example.test')
  await anonymous.locator('[name=category]').selectOption('OTHER')
  await anonymous.locator('[name=reportDescription]').fill('Anonymous description '+stamp)
  await anonymous.locator('[name=goodFaith]').check()
  await anonymous.getByRole('button',{name:'Verify locally'}).click()
  await anonymous.route('**/api/v1/reports',async route=>{
   const payload=route.request().postDataJSON();payload.token='invalid'
   await route.continue({postData:JSON.stringify(payload)})
  })
  await anonymous.getByRole('button',{name:'Submit report'}).click()
  await expect(anonymous.getByRole('alert')).toContainText('Verification invalid')
  await expect(anonymous.locator('[name=reportDescription]')).toHaveValue('Anonymous description '+stamp)
  await anonymous.unroute('**/api/v1/reports')
  await anonymous.getByRole('button',{name:'Verify locally'}).click()
  await anonymous.getByRole('button',{name:'Submit report'}).click()
  await expect(anonymous.getByRole('status')).toContainText('Your report was received')
  await moderator.setViewportSize({width:390,height:844})
  await moderator.goto('/en/moderation?tab=users')
  await expect(moderator.getByRole('heading',{name:'Moderation',exact:true})).toBeVisible()
  // Remark 7: guest reporter details are visible to the admin only.
  await expect(moderator.locator('article').filter({hasText:'Anonymous description '+stamp}).locator('.reporter')).toContainText('anonymous-'+stamp+'@example.test')
  // Remark 12: the admin profile is labelled and has no report link.
  await anonymous.goto('/en/profiles/'+adminId)
  await expect(anonymous.getByText('Site moderator')).toBeVisible()
  await expect(anonymous.getByRole('link',{name:'Report',exact:true})).toHaveCount(0)
 }finally{
  if(/^[0-9a-f-]{36}$/.test(adminId))execFileSync('docker',['compose','exec','-T',...databaseOption,'postgres','sh','-c',psql],{cwd:'..',input:"UPDATE users SET role='USER' WHERE id='"+adminId+"' AND email='mod-"+stamp+"-1@example.test';",stdio:['pipe','pipe','pipe']})
  await Promise.all(contexts.map(c=>c.close()))
 }
})
