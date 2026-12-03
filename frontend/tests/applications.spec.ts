import {test, expect} from '@playwright/test'

for(const language of ['pl','en']){
 test('trip applications and group vote '+language,async({browser})=>{
  test.setTimeout(180_000)
  const en=language==='en',prefix=en?'/en':'',text=(pl:string,english:string)=>en?english:pl
  const baseURL=process.env.E2E_BASE_URL||'http://localhost:3000'
  const contexts=await Promise.all(['A','B','C','guest','D'].map(()=>browser.newContext({baseURL,viewport:{width:en?390:1100,height:844}})))
  try{
   const pages=await Promise.all(contexts.map(ctx=>ctx.newPage()))
   const [owner,b,c,guest]=pages as [typeof pages[number],typeof pages[number],typeof pages[number],typeof pages[number]]
   const outsider=pages[4]!
   for(const [index,page] of [owner,b,c,outsider].entries()){
    await page.goto(prefix+'/register')
    await page.locator('[name=email]').fill('user'+index+'@example.test')
    for(const field of ['password','confirmation'])await page.locator('[name='+field+']').fill('Travel buddy testing 2027!')
    await page.locator('[type=checkbox]').check();await page.locator('[type=submit]').click()
    await page.locator('[name=displayName]').fill('Traveler '+index)
    await page.locator('[name=age]').fill('32');await page.locator('[name=languages][value=pl]').check()
    await page.locator('[name=travelStyles][value=trekking]').check();await page.locator('#contacts [type=submit]').click()
    await expect(page.locator('a[href*="/profiles/"]').first()).toBeVisible()
    await page.locator('[name=contactEmail]').fill('secret'+index+'@example.test')
    await page.locator('#contacts [type=submit]').click();await expect(page.locator('#contacts [role=status]')).toBeVisible()
   }
   await owner.goto(prefix+'/my-trips/edit')
   for(const [field,value] of Object.entries({title:'Sudety',lookingFor:'Walkers',itinerary:'Walk together',dateFrom:'2027-07-01',dateTo:'2027-07-03',targetPeople:'3',budgetMin:'100',budgetMax:'300'}))await owner.locator('[name='+field+']').fill(value)
   await owner.getByRole('button',{name:text('Dodaj lokalizację','Add location')}).click()
   await owner.locator('[name=countryCode]').fill('PL');await owner.getByRole('option',{name:text('Polska','Poland'),exact:true}).click()
   await owner.locator('[name=contentLanguage]').selectOption(language);await owner.locator('[name=dateMode]').selectOption('EXACT')
   await owner.locator('[name=styles][value=trekking]').check()
   await owner.getByRole('button',{name:text('Opublikuj','Publish'),exact:true}).click()
   await owner.getByRole('dialog').getByRole('button',{name:text('Opublikuj wyprawę','Publish trip')}).click()
   await expect(owner.locator('a[href*="/trips/"]').first()).toBeVisible()
   const edit=owner.url(),id=new URL(edit).searchParams.get('id'),trip=prefix+'/trips/'+id
   await owner.goto(trip);await expect(owner.getByRole('heading',{name:'Sudety'})).toBeVisible()
   await expect(owner.locator('[name=applicationMessage]')).toHaveCount(0)
   for(const page of [b,c,outsider]){
    await page.goto(trip);await page.locator('[name=applicationMessage]').fill('Test message')
    await page.locator('[name=applicationConsent]').check();await page.locator('button[type=submit]').filter({hasText:text('Wyślij zgłoszenie','Apply')}).click()
    await expect(page.locator('main')).toContainText(text('Oczekujące','Pending'))
   }
   await b.goto(prefix+'/my-applications')
   const withdraw=text('Wycofaj zgłoszenie','Withdraw application')
   await b.getByRole('button',{name:withdraw}).click()
   await b.getByRole('dialog').getByRole('button',{name:withdraw}).click()
   await expect(b.locator('main')).toContainText(text('Wycofane','Withdrawn'))
   await b.goto(trip);await b.locator('[name=applicationMessage]').fill('Second message')
   await b.locator('[name=applicationConsent]').check()
   await b.getByRole('button',{name:text('Wyślij zgłoszenie','Apply'),exact:true}).click()
   await expect(b.locator('[name=applicationMessage]')).toHaveCount(0)
   await owner.goto(prefix+'/my-trips');await owner.locator('a[href*="/my-trips/applications/"]').click()
   const stale=await contexts[0]!.newPage();await stale.goto(owner.url())
   await expect(stale.locator('article').filter({hasText:'Traveler 3'})).toBeVisible()
   for(const name of ['Traveler 1','Traveler 2']){
    const row=owner.locator('article').filter({hasText:name}).filter({has:owner.getByRole('button',{name:text('Akceptuj','Accept'),exact:true})})
    await row.getByRole('button',{name:text('Akceptuj','Accept'),exact:true}).click()
    await owner.getByRole('dialog').getByRole('button',{name:text('Akceptuj','Accept'),exact:true}).click()
    await expect(owner.locator('article').filter({hasText:name}).filter({hasText:text('Zaakceptowane','Accepted')})).toHaveCount(1)
   }
   const otherRow=stale.locator('article').filter({hasText:'Traveler 3'})
   await otherRow.getByRole('button',{name:text('Akceptuj','Accept'),exact:true}).click()
   await stale.getByRole('dialog').getByRole('button',{name:text('Akceptuj','Accept'),exact:true}).click()
   await expect(stale.getByRole('alert')).toContainText(text('Brak wolnych miejsc','No places available'))
   await expect(otherRow.getByRole('button',{name:text('Akceptuj','Accept'),exact:true})).toBeDisabled()
   // Only the effective capacity can open a place, across every view.
   for(const finalVote of ['decline','approve']){
    await owner.goto(edit)
    await owner.locator('[name=targetPeople]').fill('4')
    await owner.locator('form[novalidate] button[type=submit]').click()
    await expect(owner.locator('.proposal')).toContainText('3 → 4')
    await b.goto(prefix+'/my-trips')
    await b.locator('.proposal').getByRole('button',{name:text('Akceptuj','Accept'),exact:true}).click()
    await expect(b.locator('.proposal button')).toHaveCount(0)
    await guest.goto(trip)
    await expect(guest.locator('[name=applicationMessage]')).toHaveCount(0)
    await stale.reload()
    await expect(otherRow.getByRole('button',{name:text('Akceptuj','Accept'),exact:true})).toBeDisabled()
    await c.goto(prefix+'/my-trips')
    await c.locator('.proposal').getByRole('button',{name:finalVote==='decline'?text('Odrzuć','Reject'):text('Akceptuj','Accept'),exact:true}).click()
    await expect(c.locator('.proposal')).toHaveCount(0)
    await stale.reload()
    const detail=await (await guest.request.get('/api/v1/trips/'+id)).json()
    expect(detail.targetPeople).toBe(finalVote==='approve'?4:3)
    expect(detail.remainingPlaces).toBe(finalVote==='approve'?1:0)
    if(finalVote==='approve')await expect(otherRow.getByRole('button',{name:text('Akceptuj','Accept'),exact:true})).toBeEnabled()
    else await expect(otherRow.getByRole('button',{name:text('Akceptuj','Accept'),exact:true})).toBeDisabled()
   }
   await otherRow.getByRole('button',{name:text('Odrzuć','Reject'),exact:true}).click()
   await outsider.goto(trip);await expect(outsider.locator('main')).toContainText(text('Odrzucone','Rejected'))
   await guest.goto(trip);await guest.getByRole('link',{name:text('Pokaż uczestników','Show participants')}).click()
   await expect(guest.locator('.traveler-profile')).toHaveCount(3)
   await expect(guest.locator('.traveler-profile').first()).toContainText(text('Organizator wyprawy','Trip organizer'))
   await expect(guest.locator('.traveler-profile a')).toHaveCount(0)
   const html=await (await guest.request.get(guest.url())).text();expect(html).not.toContain('@example.test')
   expect((await guest.request.get('/api/v1/trips/'+id+'/group')).status()).toBe(401)
   await b.goto(prefix+'/my-applications');await b.locator('a[href*="/group/"]').click()
   await expect(b.locator('main')).toContainText('secret2@example.test')
   expect(await (await b.request.get(b.url())).text()).not.toContain('secret2@example.test')
   await owner.goto(edit);await owner.locator('[name=title]').fill('New route')
   const picture=await owner.evaluate(()=>{
    const canvas=document.createElement('canvas')
    canvas.width=16;canvas.height=16
    return canvas.toDataURL('image/png').split(',')[1]!
   })
   await owner.locator('input[type=file]').setInputFiles({name:'route.png',mimeType:'image/png',buffer:Buffer.from(picture,'base64')})
   await owner.locator('form[novalidate] button[type=submit]').click()
   await expect(owner.getByRole('heading',{name:text('Propozycja zmian wyprawy','Proposed trip changes')})).toBeVisible()
   for(const voter of [b,c]){
    await voter.goto(prefix+'/my-trips')
    await voter.getByRole('button',{name:/Powiadomienia|Notifications/}).click()
    await voter.getByRole('link',{name:/Nowa propozycja zmian|New trip proposal/}).first().click()
    const preview=voter.locator('img[src*="/proposal/photos/"]')
    await expect.poll(()=>preview.evaluate(img=>(img as HTMLImageElement).naturalWidth)).toBe(16)
    const source=await preview.getAttribute('src')
    expect((await guest.request.get(source!)).status()).toBe(401)
    await voter.getByRole('button',{name:text('Akceptuj','Accept'),exact:true}).click()
    await expect(voter.getByRole('status')).toContainText(text('Decyzja zapisana','Decision recorded'))
   }
   await guest.goto(trip);await expect(guest.getByRole('heading',{name:'New route'})).toBeVisible()
   async function propose(title:string){
    await owner.goto(edit);await owner.locator('[name=title]').fill(title)
    await owner.locator('form[novalidate] button[type=submit]').click()
    await expect(owner.getByRole('heading',{name:text('Propozycja zmian wyprawy','Proposed trip changes')})).toBeVisible()
   }
   await propose('Declined title');await c.goto(prefix+'/my-trips')
   await c.getByRole('button',{name:text('Odrzuć','Reject'),exact:true}).click()
   await expect(c.getByRole('status')).toContainText(text('Decyzja zapisana','Decision recorded'))
   await propose('Cancelled title');await owner.getByRole('button',{name:text('Anuluj','Cancel'),exact:true}).click()
   await expect(owner.getByRole('heading',{name:text('Propozycja zmian wyprawy','Proposed trip changes')})).toHaveCount(0)
   await propose('Withdrawn voter')
   await b.goto(prefix+'/my-applications')
   await b.getByRole('button',{name:withdraw}).click();await b.keyboard.press('Escape')
   await expect(b.getByRole('dialog')).toBeHidden();await b.getByRole('button',{name:withdraw}).click()
   const withdrawal=b.waitForResponse(response=>response.request().method()==='POST' && response.url().endsWith('/withdraw'))
   await b.getByRole('dialog').getByRole('button',{name:withdraw}).click()
   expect((await withdrawal).ok()).toBe(true)
   await expect(b.locator('main')).toContainText(text('Wycofane','Withdrawn'))
   expect((await b.request.get('/api/v1/trips/'+id+'/group')).status()).toBe(403)
   await b.goto(trip);await expect(b.locator('[name=applicationMessage]')).toHaveCount(0)
   await outsider.goto(trip);await expect(outsider.locator('[name=applicationMessage]')).toHaveCount(0)
   await c.goto(prefix+'/my-trips');await expect(c.getByRole('button',{name:text('Akceptuj','Accept'),exact:true})).toHaveCount(0)
  }finally{await Promise.all(contexts.map(ctx=>ctx.close()))}
 })
}
