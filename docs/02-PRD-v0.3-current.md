# Product Requirements Document
## Vachan (working title)

| Field | Value |
|---|---|
| Version | 0.3, discovery draft |
| Date | 16 December 2026 |
| Replaces | v0.2 of 15 December 2026 |
| Updated | 16 December 2026, after first issue: chart first decided. Fever log added to release 2. |
| Name | "Vachan" means a promise. It is a working title. **[Proposed]** Nobody has checked trademarks, Play Store listings or domains. |
| Platform | Android first. iOS later. The picture chart may be a web page instead. **[Open]** |
| Market | India first (about 99% of focus). Canada, US, UK and Europe, Dubai and Australia as test markets after the MVP. |
| Price | All features for at most $10 to $12 a year |
| Status | Requirements proposed. The core promise loop is untested. The chart and the shared record are untested. Nothing here is validated yet. |

**How to read this document.** Every important choice carries one of three tags.

- **[Decided]** You said it. It is fixed unless you change it.
- **[Proposed]** I suggest it. Confirm it or strike it. It is not yours until you do.
- **[Open]** Nobody has decided. It needs an answer before build.

The full list is in section 20. Read that section first if you are short on time.

**This document stands alone.** It does not need v0.2 open beside it. Where v0.2 requirements still hold, they are written out again here.

**Sample names.** Arun and Meera are made-up names used in examples.

## 0. What changed from v0.2

| Topic | v0.2 | v0.3 |
|---|---|---|
| Shape of the product | One product: the promise loop with a pause | Three jobs in order: KNOW (picture chart), SHARE (shared record and timer), PROMISE (the v0.2 loop). **[Proposed]** |
| First real case | A family member who forgets medicine | Your wife's weekly vitamin D tablet, every Sunday at 7:00 **[Decided]** |
| The problems the product must serve | Forgetting only | The home cases in section 2: your wife, your mother and your father **[Decided]** |
| Core principle | Not written | "We need to solve the problem, not create the mobile app." **[Decided]** |
| Who the problem is | Not knowing and not doing were mixed together | Split in two. A pause cannot fix not knowing. **[Proposed]** |
| Roles | Owner, partner, solo owner | Family organiser, adult owner, trusted partner, elder, child (dependent) **[Proposed]** |
| Children | Out of scope | Dependent profiles managed by parents. Never a user. **[Proposed]** |
| Elderly parents | Out of scope | A chart is made for them. No remote monitoring of their phones. **[Proposed]** |
| Consent | Part of onboarding | Its own rule, not optional **[Proposed]** |
| Pause length | 60 minute cap, owner can shorten **[Proposed]** | The pause ends by itself after one hour **[Decided]** |
| Photo proof | Excluded | Allowed as the fallback when the partner is not available **[Decided]** |
| Counting tablets by camera | Not discussed | Not built **[Proposed]** |
| Partner silent | Apps return after the wait, record says "not confirmed" | If a backup proof is set up, the owner can self-prove by box scan or live photo. If not, the v0.2 rule stands. **[Proposed]** |
| Returning-user home, up to three promises, "pause everything except essentials", box scan and live photo, "do it later today" | Not in v0.2 | Approved for the wireframes on 15 December **[Decided]**. Details **[Proposed]** |
| Whole day in one plan | Core of the product **[Decided]** | Build it last, after the three releases **[Proposed]**. This changes something you decided. Confirm or reject. |
| Build order | Pair loop first | Chart first, before the promise loop **[Decided]** (16 December). Step 0 before it, and the shared record between the two, stay **[Proposed]**. |
| Price structure | One plan | Chart free with no account. One paid household plan. **[Proposed]** The ceiling of $10 to $12 stays **[Decided]**. |
| Name | "Adaptive Accountability" | Vachan (working title) **[Proposed]** |

## 1. Summary and product promise

**The core insight.** You have described two different problems. v0.2 only addressed one.

- **Not knowing.** Which tablet. When. Before food or after food. Your mother. Your wife and her thyroid tablet. A pause does nothing here. A partner does nothing here. You cannot pause someone into knowing.
- **Not doing.** Forgetting, or not caring enough. Your wife and the vitamin D tablet, the children's syrups, the water.

And "not doing" splits again.

- **Forgetting** is fixed by cues and reminders.
- **"Does not take it seriously"** is a belief problem. The research notes (the Necessity-Concerns Framework) say people take what they believe is necessary. Reminders and pressure do not change that belief.

On pressure, the notes say this. Partner pressure and guilt are linked to hiding the behaviour and doing the opposite. Partner encouragement and negotiation are linked to better mood and some better behaviour. Monitoring an adult who did not ask for it sits close to what safety regulators call technology-facilitated coercive control. The evidence is mostly Western and mostly about smoking, exercise and diabetes. Nothing was found from India.

**So the product becomes three jobs, in this order.**

| Job | What it does | Fixes |
|---|---|---|
| 1. KNOW | A large-type picture chart of who takes what and when | Not knowing |
| 2. SHARE | One shared record so two caregivers do not miss or double a child's dose, a fever log on the same timeline, plus a simple "then wait" timer | Double doses, the fever notes a doctor asks for, and the thyroid waiting rule |
| 3. PROMISE | A self-chosen promise, held by a trusted person, with an optional app pause. This is the v0.2 product plus the wireframe additions. | Forgetting, for an adult who chose it |

**Be honest about this.** This is now three small products under one name. That is a scope risk. The order matters more than the list. See section 8.

**Product promise.** You choose what matters, you choose who holds you to it, and the app makes it hard to quietly skip. For a family: everyone can see what to take and when, and nobody has to explain it a third time.

**What it is not.** A way to control another adult's phone. A medical advisor. A whole-phone lock. A medicine database. An app that reads prescriptions.

**Your principle.** "We need to solve the problem, not create the mobile app." **[Decided]** This is why step 0 comes first and why the chart may not be an app at all.

## 2. The real cases

These are the cases the product must serve. **[Decided]** The words in the second column are yours.

| Person | Problem | Type | Which job answers it |
|---|---|---|---|
| Your wife | Forgets her weekly vitamin D tablet | Doing (forgetting) | PROMISE, after step 0 |
| Your wife | Sometimes forgets the children's medicine, mostly syrups | Doing (forgetting) | SHARE (shared child log). Reminders help here too. |
| Your child | When she had a fever, the doctor asked for the temperature to be noted every hour. Whoever checks has to write it down somewhere. | Doing (recording) | SHARE (fever log, FR-24) |
| Your wife | Forgets to drink water | Doing (low priority) | Optional reminder, off by default. See FR-10. |
| Your wife | Does not take these seriously, except her thyroid tablet | Doing (belief) | No job fixes this directly. See the note below the table. |
| Your wife | Does not know how or when to take the thyroid tablet. Takes it, then eats 2 to 3 hours later, sometimes 5. | Knowing | KNOW (chart line) and SHARE ("then wait" timer, rule card) |
| Your mother | Does not know which tablet to use. Together with your father: more than 10 tablets a day (your estimate). | Knowing | KNOW (chart) |
| Your mother | You explain two or three times. Then she remembers, or writes it down and gives it to your father. | Knowing | KNOW (the chart replaces the handwritten note) |
| Your parents | Some tablets are before food, some after | Knowing | KNOW (chart line) |
| Your parents | Some tablets look the same in colour and everything. Only the small text differs. Worst with Ayurvedic medicines. | Knowing | KNOW (stickers and enlarged text, FR-03) |
| Your parents | Your idea: a photo they can see on their phone, your phone or somewhere else, or a printable sheet | Knowing | KNOW (FR-02) |

**Plain note on "does not take it seriously".** Six of the eleven rows are about not knowing. Those are the easiest to fix and the least risky. The belief problem is the hardest. The notes say it is met by credible, specific information from her own doctor, or by making the task so easy that priority stops mattering. It is not met by a pause that someone else installs. Your wife does take one tablet seriously. That tablet is the natural place to start, because she already cares.

**The first real case, in your words.** Every Sunday at 7:00 her phone blocks and shows only the app's page until she says she took the tablet. You get an approval request. Your approval reopens the phone. After one hour the phone returns to normal by itself. If you are not available, she needs another way out: a camera photo, or some other record that she took it. **[Decided]**

You suggested counting tablets left in the strip. I propose we do not build that. See FR-17.

## 3. Problem and hypotheses

**Origin.** A family member sometimes forgets prescribed medication despite reminders. Reminders are easy to dismiss and nobody else knows whether the routine happened. A second observation: some people at home do not know which tablet to take. These are observations from one household. They are not evidence of demand.

**One hypothesis per job.** Each is plausible and unproven.

### Job 1: KNOW

**Hypothesis.** A large-type picture chart, made by a family member from the real strips and boxes, will help a person on many medicines know which tablet to take and when, and the family will keep it current. **[Proposed]**

**What the research says.**

- Picture schedules often help understanding. The effect on actually taking medicine is mixed.
- The best trial (IMAGE-CHD, 435 adults with heart disease, US) was null overall. Adequate adherence was 35.5 percent with an illustrated schedule against 29.7 percent without (odds ratio 1.31, confidence range 0.87 to 1.97). A later look at the people on more than 8 medicines showed a signal (odds ratio 2.21, range 1.21 to 4.04). That second look was not planned in advance, so treat it as a lead, not a result.
- A review of 17 pictogram studies found 10 with a significant effect on adherence. There was no pooled effect.
- In one pill card report, use fell from 83 percent at first to 60 percent after about 3 months. The notes marked this weak and not opened in full. It is a reason to make the chart easy to update.
- Large regimens are not unusual in India. In a pooled review of Indian studies, about 31 percent of patients had 10 or more drugs. Most samples were clinics and hospitals.
- Nothing was found from India on picture charts. No tool was confirmed that does the whole job (see section 6). The Indian pharmacy apps were not checked hands-on.

### Job 2: SHARE

**Hypothesis.** A shared record of who gave a child which dose and when, with the time since the last dose in view, will cut missed and doubled doses. A "then wait" timer will help an adult follow a waiting rule that someone has already given them. **[Proposed]**

**What the research says.**

- In US poison centre data, double dosing was 27.0 percent of out-of-hospital medicine errors in children under 6. That was 696,937 errors from 2002 to 2012. The authors say this undercounts. No Indian figure was found.
- In a Kolkata study of 377 caregivers, 44.5 percent reported a medicine error in the past year. Wrong timing was the most common type in outpatients.
- No trial of a shared log against double dosing was found.
- Levothyroxine timing mistakes are common. About a third of people were outside label guidance in a 2025 US survey. In a 2017 Bengaluru study only about a third kept a one hour gap from food. No trial of a food timer was found.

### Job 3: PROMISE

**Hypothesis.** For a self-chosen must-do routine, a pause of self-chosen apps that a trusted person releases will produce more completed routines than reminders alone. Both people will still be using it after 30 days, without strain on the relationship. This is the v0.2 hypothesis. It is unchanged. **[Proposed]**

**What the research says.**

- No study has tested unlocking apps after a health task.
- No study of supportive accountability has used a spouse, friend or family member as the supporter.
- Pressure and nagging from family are linked to worse adherence. Warm, positive support is the only kind that helped.
- In the best blocking trial, about one in four people kept a hard block on.
- On one commitment platform only about one in five people added a referee.
- Forgetting versus belief: see section 1. If your wife does not take the tablet seriously, a pause she did not choose is the likeliest thing to backfire.

**Jobs to be done.**

- When I do not know which tablet to take or when, show me, in big print.
- When two of us look after a child's medicine, let us both see what was given and when.
- When a must-do routine is due, do not let me slide past it.
- Let someone I chose know whether I did it, without them having to chase me.
- When my day changes, let me adjust without being punished.

## 4. Users and roles

| Role | Who | Authority |
|---|---|---|
| Family organiser | The person who sets things up for the household and explains things today. Likely the buyer. Today this is you. | Makes charts for the household with each person's knowledge. Manages child profiles. Cannot set up a pause or watch routines on another adult's phone. |
| Adult owner | An adult who owns their own routines and promises | Sets everything up on their own phone. Owns the plan, promises, app selection, partner choice, sharing, emergency exit and deletion. Can switch it all off at once. |
| Trusted partner | Spouse, friend, sibling or parent the owner invites | Can approve or decline a request. Can send encouragement. Can mark "I am available". Cannot create or extend a pause, change a promise, or see anything not shared. |
| Elder | A parent who receives a chart | Needs no app, no account and no smartphone. |
| Child | A dependent profile managed by the parents | Never a user. No child-facing screens. |

- **Who is the organiser?** In your home it is you. In many homes it will not be a man. Small Indian studies say the mother gives children their medicine (about 90 percent in a Kolkata sample of 377 caregivers). National time-use data says women do most unpaid care work. But no Indian dataset measures a "family health manager" role. So the organiser may be a son, a daughter or a mother. Do not design for one gender. **[Proposed]**
- Adults only for owners, 18 and over. One partner per owner in the first release of the promise loop. **[Proposed]**
- Solo owner: an owner with no partner. Same promise. Release is by self-report.
- **What changed from v0.2.** v0.2 said "out of scope: children" and "remote care of an elderly parent is not the MVP". v0.3 changes both, in a limited way. Children come in as dependents managed by parents. Parents come in as people a chart is made for. **[Proposed]**
- **Still out of scope.** Remote monitoring of a parent's phone. Any child-facing use. Employer monitoring. Clinical care. Institutional devices. **[Proposed]**

## 5. The consent rule

**[Proposed]** This rule is not optional. It sits beside the essential-apps rule.

> No adult's phone is paused and no adult's routine is watched unless that adult set it up themselves, on their own phone, and can switch it off at once.

- An organiser can make a chart for a parent, with the parent's knowledge.
- An organiser cannot install a pause on a spouse's phone.
- A child profile is managed by the parents. It is never watched by a pause.

**Being direct with you.** You described your wife's phone blocking, and you said she does not take these things seriously. If she does not choose it herself, the research says it is likely to backfire. As I read Google Play's rules it would also break store policy, and it would break this product's own promise. The right first step is that she wants it. Ask her. Show her this page. If she says no, the tablet question is solved another way (step 0, or a chart, or a fixed event she already has).

## 6. Position against competitors

Full detail is in the research reports. The short version: every single feature already exists somewhere. The combination does not, and nobody has proven the combination works.

### The promise loop

| Feature | Who already has it | Our position |
|---|---|---|
| Medicine reminders | Medisafe ($39.99 a year, paid-only in India since January 2026) | Same basics at a fraction of the price |
| Family alert on a missed dose | Medisafe, free Indian apps such as Medimz and Swasthya AI | Not new. Do not claim it. |
| Apps blocked until habits are done, on Android | Broc, Habit Doom | Ours triggers at the due time and is tied to health routines |
| A friend approves an unlock | AppBlock (by email, premium) | Ours ties approval to a specific task, in the app |
| Apps locked until medicine is taken | Med Locker (iPhone only, October 2026) | Not found on Android |
| Whole day in one plan with time dependencies | Not found | Open. Built last. See section 8. |
| AI health coaching | Google, Samsung, OpenAI (all 2026) | Do not compete |

### The picture chart

| Feature | Who already has it | Our position |
|---|---|---|
| Printable medicine list | AHRQ, FDA, American Heart Association, MedlinePlus, NYC Health: free blank forms, English, filled by hand, no photos | Ours uses photos of the person's own strips, large type, and may be in an Indian language |
| Pill pictures in an app | Medisafe (third-party reviews say it can store pill shape and colour. Not confirmed.) | Own-strip photo, Indian languages, large type, remote setup: unverified for Medisafe |
| Photo chart in Indian pharmacy apps | Tata 1mg, PharmEasy, Apollo 24|7, Netmeds: not confirmed. Listings mention prescription upload and reminders. | Not found. This is "none found", not "none exists". A big player could ship this quickly. |
| Pre-sorted dated pouches | PillUp, Pharmallama (others unverified). Prices and coverage not found. | A different fix for "which tablet". Pouches hide identity once tablets are loose. Ayurvedic items may not be packed (unverified). |
| WhatsApp medicine reminders to parents | Hi Mom Hi Dad, COD Medi Alert, others. No traction data found. | We do not send automatic WhatsApp messages. See section 15. |

### The shared child record and the timer

| Feature | Who already has it | Our position |
|---|---|---|
| A child as a profile | Medisafe: caregiver shares one login. The app cannot tell which parent gave a dose. | Ours records who gave each dose |
| Shared log across caregivers | Huckleberry, Baby Daybook: medicine is a note, no interval warning described | Ours is built around medicine |
| "Too soon" interval warnings | Small, mostly iPhone apps (for example Fever and Medicine Tracker, Dosefully). All vendor claims. None tested. | Android, India, Indian brands: none found |
| India-focused parenting apps | BabyChakra, Mylo: no medicine tracking in listings | Gap, as far as found |
| Food-relative thyroid timer | One small paid iPhone app (Thyra) claims it. ThyForLife, Medisafe, MyTherapy: not found. | A plain, sourced timer is the clearest unfilled feature. It is also the one with the most regulation doubt. See FR-11. |
| Dose shown as a picture | None found | Borrows the best-evidenced mechanism |

**What we can honestly say.** A picture chart for your family's medicines, a shared record for the children, and an optional promise held by someone you trust. On Android, at a low price.

**What we must not say.**

- "First" for any single feature in the tables above.
- "Improves adherence", "clinically proven", or that it treats, manages or controls any condition.
- That it verifies a pill was swallowed. A tap is a self-report. An approval is a second person's word. A box scan or a photo shows only that the person had the box or the strip.
- That it prevents double dosing. Even the best app in the notes tells users not to rely on sync alone.
- That the pause cannot be bypassed.
- That the chart is medically checked.
- "Lock" or "enforcement" in marketing for a product sold as an ally.

## 7. Principles

1. **Serious, and safe.** Seriousness comes from the partner knowing, not from trapping the owner.
2. **Ally, not supervisor.** The partner encourages and confirms. The partner never punishes.
3. **The owner writes the rules.** Schedules, doses, diets and fasting windows come from the owner, the organiser copying a prescription, or their doctor. The app keeps the schedule. It never decides it.
4. **Never the whole phone.** The owner pauses chosen apps, or everything except essentials. Calls, emergency, messaging, payments, maps, banking, settings and accessibility always work.
5. **Fail open.** If the app is unsure what state it is in, it releases the pause.
6. **Few must-dos.** Strong pressure is for two or three routines a day. Everything else is gentle.
7. **Honest records.** Self-reported, partner-approved, self-proved, skipped, missed and emergency exit are different things and stay different.
8. **Solve the problem before building the app.** **[Decided]** Test with paper and WhatsApp first.
9. **Knowing comes before doing.** **[Proposed]** A person cannot follow a routine they do not understand.
10. **Each adult chooses for themselves.** **[Proposed]** See section 5.

## 8. Step 0 and build order

### Step 0: no software, this week **[Proposed]**

This costs almost nothing. It should come before any build.

| Test | How | What it teaches |
|---|---|---|
| Your mother's chart, by hand | Photograph each strip. Put the photos in a document with large type. Columns for morning, afternoon, evening, night. A mark for before or after food. Print it at a local shop. Watch whether your parents use it for two weeks. Ask the pharmacist or doctor to look it over once. | Whether a printed sheet beats explaining three times. Whether they read it. What they get wrong. How often it needs redoing. What release 1 must do. |
| Four Sundays with your wife | An alarm at 7:00. She messages "done". You reply. No app. She agrees to this first. | Whether she keeps a promise to you with only a person in the loop. Whether she wants a pause at all. Whether you can both live with the rhythm. |
| A note for each dose of a child's syrup, for one course | A paper or WhatsApp note: time, amount in ml, who gave it. Both parents use it. If there is a fever, add the temperature each time it is checked. | Whether two caregivers will log. Whether the log prevents a double dose. How much effort it takes. |

If a test works with paper and WhatsApp, you may not need that part of the app.

### Build order

**Chart first. [Decided]** You chose this on 16 December. The picture chart is built before the promise loop. Step 0 before it, and the place of the shared record, are still **[Proposed]**.

| Order | What | Why |
|---|---|---|
| Step 0 | Paper tests above | Nearly free. Tells you what is real. |
| Release 1 | KNOW: the picture chart | Cheapest to make and test. No store-policy risk. No running cost. Solves a problem the pause cannot touch. |
| Release 2 | SHARE: the shared record and the timer | Needs two phones to sync, so it has a small running cost. Real safety value for children. Legal doubt on the timer. |
| Release 3 | PROMISE: the promise loop | The riskiest part, technically and for the relationship. Its core idea is still untested. |
| Last | The whole day in one plan | None of the real home cases needs it. See below. |

**The alternative you did not take.** It stays here so the reasoning is on record. If the promise loop had gone first:

- You build the riskiest piece first. It needs a feasibility spike on real phones and a Google Play policy review before you commit.
- It depends on your wife wanting it. If she does not, you learn little.
- It does nothing for the cases about your mother and father.
- The benefit: you learn the core risk early, and you do not spend months on a chart if the pause is what matters to you.
- Step 0 can run in parallel either way.

**The whole day in one plan.** v0.2 tagged this **[Decided]**. I propose building it last, after the three releases, because none of the real home cases needs it. **[Proposed]** This is a proposed change to something you decided. Confirm or reject. If you reject it, the plan builder moves into release 3.

## 9. Scope and priorities

| Feature | Release 1 | Release 2 | Release 3 | Later | Excluded |
|---|---|---|---|---|---|
| Picture chart, three output forms | Yes | | | | |
| Stickers for look-alike tablets | Yes | | | | |
| Chart dates, version marks and re-check reminder | Yes | | | | |
| Child profile and shared dose log | | Yes | | | |
| "Too soon" check from a typed interval | | Yes, pending legal review | | | |
| Dose shown as a picture of a syringe or cup | | Yes | | | |
| Short-course mode | | Yes | | | |
| Fever log on the same timeline as the doses | | Yes | | | |
| "Then wait" timer | | Yes, pending legal review | | | |
| Plain rule card | | Yes, pending legal review | | | |
| Water reminder, off by default | | Yes | | | |
| Promises, up to three, and returning-user home | | | Yes | | |
| Pause of chosen apps, and "pause everything except essentials" | | | Yes, if the feasibility gate passes | iOS | |
| Pairing, partner approval, "I am available" | | | Yes | Multiple partners, backup partner | |
| Backup proof: box scan and live photo | | | Yes | | |
| "Do it later today" | | | Yes | | |
| Partner silence fallback and emergency exit | | | Yes | | |
| History and export | | | Yes | | |
| Phone setup checker for alarm reliability | | | Yes | | |
| Subscription and trial | | | Yes | Country pricing | |
| Whole day in one plan | | | | Yes, built last **[Proposed]** | |
| Partner confirms something they saw, without a request | | | | P1 | |
| QR or NFC tag on the pillbox as proof | | | | P1 | |
| Health Connect import | | | | P1 | |
| Rule-based suggestions to adjust optional reminders | | | | P2 | |
| Text recognition on a photo, as a suggestion the organiser confirms | | | | Maybe, much later | |
| Counting tablets by camera | | | | | Excluded |
| Whole-phone lock, uninstall blocking, partner-held password | | | | | Excluded, never |
| AI coaching, generated diet or condition plans | | | | | Excluded |
| Reading prescriptions automatically | | | | | Excluded |
| Dose calculation | | | | | Excluded |
| Interaction checks and a medicine database | | | | | Excluded |
| Remote monitoring of a parent's phone | | | | | Excluded |
| Automatic WhatsApp messages, SMS, phone calls, human coaches | | | | | Excluded. They cost money per user. |

**Photo proof** moves from excluded (v0.2) to release 3, as a fallback when the partner is not available. **[Decided]**

## 10. Functional requirements

### Release 1: the picture chart (KNOW)

#### FR-01: Add a medicine to a person's chart (R1)

- The organiser photographs each strip, bottle or box.
- The organiser types the name exactly as on the prescription.
- The organiser picks the person.
- The organiser picks time-of-day slots: morning, afternoon, evening, night.
- The organiser picks before food, after food or with food.
- Optional note, typed by the organiser.
- The app never fills in a dose, a timing or a name by itself.
- **Ayurvedic and other AYUSH products.** The notes could not confirm whether dose or before and after food timing must be printed on the pack. The organiser asks the practitioner and types what they say. The app does not guess.
- **Acceptance:** A chart can be built with no field filled by the app. A medicine cannot be saved without a person and at least one slot. The photo and the typed name stay together. Editing a medicine creates a new chart version. See FR-04.

#### FR-02: Chart output (R1)

- A large-type picture chart per person.
- A combined sheet for a couple.
- Three forms: an A4 print (PDF), an image to share by hand on WhatsApp, and an on-phone view.
- The notes say a manual share of an image or PDF to a family group costs nothing. Automatic WhatsApp messages cost money per message. So sharing is a manual tap by the organiser.
- Large type, high contrast, plain layout. Slots in a clear order. Before food and after food shown by words and a symbol, not colour alone.
- **Acceptance:** The A4 print is readable at arm's length by an older adult in a check with a real person, and fits one page for up to a small set of medicines per person, with more pages when needed. The image stays readable after WhatsApp compression. The on-phone view works with no network. A combined sheet keeps each person's medicines apart.

#### FR-03: Look-alike tablets (R1)

- The photo alone will not separate two strips that look the same. So the chart also gives each medicine a number or a colour. The organiser puts a matching sticker on the strip or box.
- The chart shows the same sticker. It enlarges the text that differs, as typed by the organiser from the strip.
- This matters most for Ayurvedic products. No source was found on how people tell Ayurvedic products apart.
- The app can print a sheet of stickers.
- **Acceptance:** No two medicines on one person's chart share a sticker. The chart shows the sticker beside the photo and the name. The sticker sheet prints at a size that fits a strip.

#### FR-04: Dates, versions and stale charts (R1)

- Every chart carries: made on (date), made by (name), from the prescription dated (date), and one line telling the family to check with the doctor or pharmacist if anything changes.
- A stale chart is a safety risk. The organiser gets a reminder to re-check each chart. How often is **[Open]**.
- Old versions are clearly marked as replaced. The app never shows an old version as current.
- **Acceptance:** Every printed and shared form shows the four items above. A replaced version carries a clear "replaced on [date]" mark. The re-check reminder fires and can be dismissed only by confirming or editing.

#### FR-05: The elder needs nothing (R1)

- The elder needs no app, no account and no smartphone. The notes say shared phones, feature phones and vision problems are common among older adults in India, and data are weak. So print first is an inference, not a tested finding.
- The chart can reach an elder as paper, or as an image on a phone someone else already uses.
- **Acceptance:** Every function an elder needs is available as a print or an image. No elder is asked to sign in.

#### What release 1 does not do **[Proposed]**

- No text recognition that fills the chart in automatically.
- No medicine database. No interaction checks. No dose suggestions.
- Reasons from the notes: no accuracy study of reading Indian foil strips was found. The pack QR rule covers only some brands. Auto-reading or suggesting pushes the tool toward medical device rules. Text recognition may come later only as a suggestion the organiser confirms.

#### Open choices for release 1

- **Platform.** **[Open]** My proposal: a simple web page that works on any phone or laptop with nothing to install. It generates the chart on the device, so running cost stays near zero. This follows your principle. The alternative is to put the chart inside the Android app.
- **Languages.** **[Open]** Large type and an Indian language matter more here than anywhere else in the product.

**What the evidence says, honestly.** Picture schedules often help understanding. The effect on actually taking medicine is mixed. The best trial was null overall. Nothing was found from India. See section 3. No tool was confirmed that does this whole job, but the Indian pharmacy apps were not checked hands-on. The chart is a comprehension aid, not an adherence cure.

### Release 2: the shared family record (SHARE)

#### FR-06: Child profile and shared dose log (R2)

- A parent creates a child profile. The child is a dependent. The child is never a user.
- Each dose given is logged with time, amount in ml and who gave it.
- Both parents see it at once. The screen shows time since the last dose.
- Each parent uses their own account on their own phone. No shared login.
- **Acceptance:** A dose logged on one phone shows on the other, with the name of who gave it. Two doses logged within seconds of each other, from two phones, both appear and are both flagged. With no network, a dose logs on the device and syncs later, and the screen says it has not synced yet. The log never says "safe".

#### FR-07: "Too soon" check (R2, pending legal review)

- Uses only the interval the parent types from the prescription or the label.
- The app supplies no interval. With no interval typed, there is no check.
- Shows a plain warning before a dose is logged inside the typed interval. The parent can still log it.
- **[Open]** Whether an interval warning makes this medical device software in India. The notes flag this as not researched. Needs a lawyer. This feature does not ship until that review is done.
- **Acceptance:** The warning appears only when a typed interval exists and has not passed. The wording says "your typed interval", never "safe" or "unsafe". The app never suggests a dose or an interval.

#### FR-08: Dose as a picture (R2)

- The dose is shown as a picture of a syringe or a cup filled to the line, in ml.
- The notes say the measuring device and pictograms are the best-evidenced ways to cut liquid dosing errors. In an Indian clinic test, mothers' errors fell from 60 to 69 percent to 7 to 13 percent when a pictogram was added. That test used hypothetical doses and had no home follow-up, and the abstract and table disagree on some rates.
- The app never calculates a dose. The parent types the amount from the prescription or label.
- Only ml. No teaspoons.
- **Acceptance:** The picture matches the typed ml. A typed amount that does not fit the picture's scale is refused with a message to check the label. No dose is ever computed from weight or age.

#### FR-09: Short-course mode (R2)

- A course has a visible end date.
- A plain line: "Talk to the doctor before stopping."
- The notes say Indian antibiotic courses often stop early because the child seems better, or because of taste or side effects, and that three-times-daily courses fail more often. Forgetting was not a reported reason in that study. So this mode shows the course end and the line. It does not nag.
- **Acceptance:** A course shows its end date. On the end date, it says the course is due to end and repeats the line. The app never tells a parent to stop or to continue.

#### FR-24: Fever log (R2)

**[Decided: you asked for this on 16 December.]** Details below are **[Proposed]**. It is numbered 24 because it was added after the first issue. It belongs here, in release 2.

- For a child profile, a parent logs a temperature reading: the time, the number, and who took it. An optional note for where it was taken.
- One unit, chosen once (Fahrenheit or Celsius), and always shown beside the number.
- Readings sit on the same timeline as the doses. One screen shows what the temperature was and what medicine was given, in order. This is the record the doctor asked for.
- The doctor's instruction is typed by the parent, for example "check every hour". The app can remind at that interval. The parent sets when the reminders end, so an hourly reminder never runs on by itself.
- A one-page summary to show or send to the doctor: print, or an image shared by hand. It uses the same output as the chart.
- **The app never judges a reading.** It never says high, normal or dangerous. No colour by value. No advice to give medicine or to see a doctor. If the doctor said "call me if it crosses a number", the parent can type that line, and it is shown as the doctor's words. Whether the app may go further and alert on that number is **[Open]** and needs the same legal review as the "too soon" check.
- Temperature for children only in this release. Other readings a doctor may ask for (blood pressure, sugar) are not added now. **[Proposed]**
- **What the evidence says.** This was not researched. The notes mention small fever and medicine trackers, mostly on iPhone, from vendor claims only. Whether a fever log changes anything for the child or the doctor is unknown. The case for it is practical: the doctor asked, and the record is the same shape as the dose log.
- **Acceptance:** A reading logged on one phone shows on the other, with who took it. Readings and doses appear in time order on one screen. The unit is on every reading. The summary carries the child's name, the dates and the line "recorded by the family". No screen labels a reading as high or normal. Reminders stop at the end time the parent set.

#### FR-10: Optional water reminder (R2)

- A simple optional reminder. Off by default.
- The notes say there is no good evidence that healthy adults benefit from drinking beyond thirst, and the reminder evidence is preliminary. Extra water has shown a benefit for specific groups, such as women with recurrent urinary infections. Water gets no more product attention unless a doctor has given the person a reason.
- No target amount. No tracker.
- **Acceptance:** A new owner sees no water reminder until they turn it on. The reminder has no daily total and no streak.

#### FR-11: "Then wait" timer (R2, pending legal review)

- For any routine, the owner can set "after this, wait N minutes before food". N is typed by the owner from the doctor or the label.
- The app shows "you can eat from 7:40". The app supplies no N.
- **What the sources say about levothyroxine.** The Synthroid label says to take it on an empty stomach, one half to one hour before breakfast. The NHS says 30 to 60 minutes before the first meal and before tea or coffee. The American Thyroid Association guideline, as summarised, says 60 minutes before breakfast, or at bedtime at least 3 hours after the evening meal. Sources say to keep calcium and iron about 4 hours apart. They stress doing it the same way each day.
- **How common mistakes are.** In a 2025 US survey of 1,000 adults, 36 percent took it outside label guidance. In a 2017 Bengaluru study of 244 patients, only about one third kept a one hour gap from food. In the US survey, 28 percent did not recall the instruction to take it with water 30 or more minutes before breakfast.
- **Does it matter.** A 2009 crossover trial of 65 people found mean TSH was higher with breakfast dosing than with fasting dosing. A newer Dutch trial found no difference in the share reaching stable TSH, but the breakfast group needed about a 15 percent higher dose. Sources conflict on morning versus evening.
- **Your wife's case, carefully.** She waits 2 to 3 hours, sometimes 5. None of the sources read for this research describe a longer wait as a problem. They describe a minimum wait, an empty stomach, and doing it the same way every day. Her pattern may mean she was never told the rule clearly. That is a guess. Her doctor should confirm what applies to her. The app does not tell her what to do.
- Sources conflict on missed doses (NHS says never double. The thyroid association page, as summarised, says doubling the next day is an option). So the app gives no missed-dose rule.
- **Acceptance:** The timer starts only when the owner logs the tablet. N comes only from the owner. The screen never says "safe" or "unsafe". It survives a phone restart. It never suggests a dose or a time to take a tablet.

#### FR-12: Plain rule card (R2, pending legal review)

- A one-screen card that states a rule in the source's words and names the source. For example, the NHS levothyroxine page.
- Configurable to what the person's own doctor said. Sources differ (30 versus 60 minutes), so the card never claims one answer.
- **[Proposed]** Needs legal review before it ships.
- The notes say the interaction that matters for your household is supplement spacing. Sources name calcium and iron, not vitamin D alone. A vitamin D product may or may not contain calcium. The card says to ask a pharmacist or doctor. It does not say what a product contains.
- **Acceptance:** Every card names its source and date read. No card says "you should". Every card ends with "ask your doctor or pharmacist".

**What the evidence says.** Children's liquid medicine errors are very common in controlled tests. The numbers: over 80 percent of US parents made at least one dosing error in two large trials (84.4 percent of 2,110 parents in 2016). In Indian tests, 48 to 69 percent erred under text-only instructions. Oral syringes beat cups and spoons. In one Indian study of 386 caregivers, 3.57 percent erred with a syringe, 18.88 percent with a cup and 56.25 percent with a spoon. The citation for that study was not confirmed. Double dosing was 27.0 percent of US errors in children under 6. No Indian number was found. No trial of a shared log was found. Existing apps either sync a log with no safety logic (baby trackers) or enforce intervals but are small, iPhone-centred and limited to fever medicines. None was tested hands-on.

### Release 3: the promise loop (PROMISE)

This is the v0.2 product, kept, with the changes below. It is conditional on the feasibility gate and a Google Play policy review.

**The first real case, as a flow.** Every Sunday at 7:00, if Arun has not marked his tablet done, his chosen apps are paused and a page opens. He taps "Done, ask Meera". Meera gets a request and approves. His apps return. If Meera does not answer and he has set up a backup proof, he can scan the box or take a live photo. His apps return and the record says self-proved. Meera looks later. After one hour, the pause ends by itself. All of this only runs because Arun set it up on his own phone. (The sample names match the wireframes: Arun owns the promise, Meera confirms. In your home the roles are the other way round.) **[Proposed]** flow, **[Decided]** hour cap.

**Because the case is weekly, the app is opened rarely.** The product lives in the pause screen and the partner's notification, not the home page. **[Proposed]**

#### FR-13: Onboarding and consent (R3)

- Explain reminders, the pause, the partner and their limits in separate plain steps.
- Solo use is allowed. Ask only for the permissions a chosen feature needs.
- The owner picks which apps can be paused. A fixed list of essential apps can never be picked.
- State clearly, before pairing, what the partner will be told. See FR-18.
- The setup is done by the owner on their own phone. See section 5.
- **Acceptance:** Declining any optional permission never blocks ordinary reminders. The owner can turn off the pause, revoke a permission or unpair at any time, and it takes effect at once. No screen lets one person set up a pause on another person's phone.

#### FR-14: Promises and the returning-user home (R3)

**[Decided: approved for the wireframes on 15 December.]** Details below are **[Proposed]**.

- A short list of promises, up to three per person. The cap of three is **[Proposed]**.
- Each promise has: what, when, who confirms, the backup proof, what gets paused, and the longest pause.
- **The home for a returning user shows:** the next promise, the promises list with a plain "kept 3 of 4" count, the trusted person's last word, other routines folded away, and one status line.
- The count is plain. No streaks, no scores, no rankings.
- **Pause options.** "Pause chosen apps", or "pause everything except essentials" as one switch.
- **Acceptance:** A fourth promise cannot be added without removing one. The count shows what was kept, with no shaming wording. Folded routines are one tap away. The status line says whether reminders and the pause are healthy.

#### FR-15: Reminder ladder (R3)

For each promise the owner picks how far the ladder goes.

1. Notification at the due time.
2. Follow-up notification after a set interval.
3. Full-screen alarm that asks for an action, where the phone allows it.
4. Pause of selected apps. See FR-16.
5. Partner is told the promise is still open, if paired.

- Flexible routines stop at step 1 or 2.
- If the phone refuses the full-screen alarm or exact timing, the ladder skips that step and says so in a status line.
- **Acceptance:** A scheduled reminder fires offline. A missed reminder never produces a dose recommendation. Overlapping promises never stack into an endless ladder.

#### FR-16: Partner-released pause (R3, conditional on the feasibility gate)

This is the core of the promise loop.

**Start.** When a promise passes its grace period, the paused apps are blocked. Opening one shows a task screen with the promise, the reason and the ways out.

**Two options for what is paused.** Chosen apps only, or everything except essentials. **A true whole-phone block is not possible and not safe.** You asked for "nothing will open". The best we can do is pause every non-essential app. Calls, emergency, messaging, authentication, maps, payments, banking, health, settings and accessibility stay open. The app never blocks its own removal.

**The pause ends by itself after one hour.** **[Decided]** The owner can set a shorter cap. **[Proposed]**

**Ways out.**

| Path | What happens | Record |
|---|---|---|
| Partner approves | Owner taps "Done, ask [partner]". Partner approves. Apps return. | Partner-approved |
| Partner is silent, backup proof set up | Owner scans the box or takes a live photo. Apps return. The partner reviews later. | Self-proved by scan, or self-proved by photo |
| Partner is silent, no backup proof | No answer within the partner wait (default 10 minutes **[Proposed]**). Apps return. | Self-reported, not confirmed |
| Partner declines | Apps stay paused until the cap. The cap is not extended. | Not confirmed |
| Skip with a reason | Owner picks "Not well", "Doctor changed it" or "Away". Apps return. Partner is told. | Skipped |
| Do it later today | Owner moves the promise once, to later the same day. Partner is told. | Moved, then kept or missed |
| Emergency exit | On every pause screen. A short wait **[Proposed]** (60 seconds as a starting point). Apps return. Works with no network. Partner is told when the phone is next online. | Emergency exit used |
| Cap reached | After one hour **[Decided]**, apps return. | Missed |
| Solo owner | Owner taps "Done". Apps return. | Self-reported |

**Hard limits.**

- Only the apps the owner selected are paused, or everything except the essentials if the owner picked that option.
- Essential apps can never be selected: phone, emergency, messaging, authentication, maps, payments, banking, health, settings, accessibility.
- The app never blocks its own uninstall, never uses device admin to resist removal, and never uses a partner-held password.
- Overlapping must-do promises share one pause. No pause runs past the cap. No pause renews itself.
- The partner cannot start, extend or deepen a pause.

**If the protection is switched off.** If the owner turns the pause off, unpairs, revokes the permission, or the server stops hearing from the owner's app for a set time, the partner gets one neutral message: "The pause is no longer active on [owner]'s phone." The owner agrees to this at pairing. **[Proposed]**

**Acceptance:** The owner can always get out without the partner and without a network. Every pause ends on unpair, consent withdrawal, permission loss, cap or the pause being turned off. Restart and process death are tested. Any uncertain state releases the pause. The one hour cap holds even if the partner is offline.

#### FR-17: Backup proof and "do it later today" (R3)

**[Decided: box scan, live photo and "do it later today" approved for the wireframes on 15 December.]** Details below are **[Proposed]**.

- **When the partner does not answer and a backup proof is set up:** the owner can scan the box or take a live photo of the tablet strip. The apps return. The record says self-proved by scan, or by photo. The partner reviews it later.
- **Live photo.** Camera only. No gallery. This stops an old photo being reused.
- **Box scan.** Uses the barcode already printed on the box. The notes say India's QR rule covers only some drugs, such as the top 300 brands from August 2023 and later expansions in 2026, and it is **unverified** whether an app can read the pack QR. A vitamin D box or an Ayurvedic box may have no code. If it has none, use the live photo.
- **Counting tablets by camera is not built.** **[Proposed]** Reason: hard to get right, easy to fool, and a wrong answer locks her out on a day she did take it. A photo goes to a person, not to a machine.
- **Be clear about what these prove.** Neither a scan nor a photo proves a tablet was swallowed. A scan of the same box every week is easy to repeat without a tablet. They show only that the person had the box or strip in hand. They make a quiet skip a little harder.
- **How long photos are kept.** **[Open]** Proposed: a short defined time. See section 12.
- **"Do it later today".** Limited to once per promise per day. **[Proposed]** The partner is told.
- **Acceptance:** With no backup proof set up, the scan and photo options do not appear. A photo cannot come from the gallery. A scan with no readable code falls back to the photo. The partner sees the proof and can mark it as seen. Using "do it later" twice on one promise in one day is refused.

#### FR-18: Pairing and partner approval (R3)

- **Pairing.** One-time expiring code or QR. The owner confirms on their own phone. A consent screen names the partner and lists exactly what is shared.
- **What the partner is told.** Promise name (only if the owner shares it), due time, the request, the result, emergency exits, skips, moves, self-proofs, and the pause going inactive. Nothing else.
- **What is coming up.** The partner sees what is coming up and can mark "I am available", so the owner knows in advance. **[Proposed]**
- **The request.** One tap from the notification, or in the app: Approve or Not now. The notification preview is generic by default.
- **Honesty line.** The approval screen says: "Approve only what you saw or trust." An approval is the partner's word, not proof.
- **Partner load.** At most three approval requests a day. **[Proposed]** The partner sets quiet hours. In quiet hours, requests go straight to the silence fallback.
- **Security.** Each request belongs to one occurrence, expires and can be answered once. Push is a prompt, not proof of identity. The server checks pairing, ownership, expiry and state.
- **Partner app.** The partner uses the same Android app in a partner role. Partners on iPhone wait for the iOS version. **[Proposed]**
- **Acceptance:** Approving one request cannot approve another. Stale, duplicate, replayed or unauthorized requests do nothing. A partner who is offline or asleep never leaves the owner stuck. The owner can remove the partner at once on their own phone, with the server catching up when online.

#### FR-19: Partner as ally (R3)

- The partner gets a quiet "done" signal when a must-do promise is completed, if the owner shares it.
- The partner can send one of a small set of encouragement messages, or a short custom one.
- No scores, no rankings, no streak shaming, no guilt copy anywhere in the product.
- A miss is shown to the partner as a plain fact, once. No repeated alerts about the same miss.
- **Acceptance:** A copy review confirms no shaming language in either role. The partner cannot message more than a set number of times a day about one promise.

#### FR-20: Completion states and records (R3)

- Promise state: scheduled, due, completed, moved, skipped, missed, uncertain.
- Verification state: not required, pending, approved, declined, expired, self-proved by scan, self-proved by photo.
- Pause state: inactive, active, released, emergency exit, expired.
- The three are stored separately. An emergency exit returns the apps and does not mark the promise completed.
- When a medicine record is uncertain, the app says so and suggests checking the prescription or asking a pharmacist or doctor. It never suggests taking another dose.
- **Acceptance:** History tells apart completed, self-reported, partner-approved, self-proved, moved, skipped, missed, uncertain and emergency exit. No double transitions. No duplicate dose records.

#### FR-21: History and export (R3)

- Owner: today timeline, open must-dos, how each was completed, weekly view, edit, cancel, export, delete.
- Partner: pending and past shared requests only. No device usage, no location, no unshared promises, no health history.
- **Acceptance:** Deleting a promise cancels its future reminders. The owner can export readable CSV or JSON and request deletion. Retention periods are defined before release.

#### FR-22: Reliability on real phones (R3)

- A setup checker tests whether alarms and the pause will survive on this phone, and gives brand-specific steps for Xiaomi, Oppo, Vivo, realme, OnePlus and Samsung.
- A status line always shows whether reminders and the pause are healthy.
- The server keeps the schedule too. If the phone has not reported a due must-do promise, the server sends a high-priority push as a backup.
- **Acceptance:** On each target phone, with default settings and after the checker's steps, reminders fire after a restart, after the app is swiped away, and overnight. Results are recorded per phone model.

#### FR-23: Subscription (all releases)

- The chart is free and needs no account. **[Proposed]**
- One paid household plan covers the shared record, promises, the partner and the pause. **[Proposed]**
- At most $10 to $12 a year in India, all features. **[Decided]**
- The partner and the elders never pay. **[Proposed]**
- Free tier and trial length: **[Open]**. See section 15.
- **Acceptance:** A lapsed subscription never leaves apps paused. Basic reminders that the owner already set keep firing after a lapse. A chart already made stays usable.

### Later

#### The whole day in one plan **[Proposed]** to build last

This was the v0.2 day plan and routine builder. It stays in the product, built after the three releases.

- Routine types: medicine, water, movement or yoga, meal, fasting window, diet rule, custom.
- Fields: name, type, recurrence, start and end date, time or anchor, tier, completion method, grace period, sharing.
- Tiers: must-do or flexible. Only must-do routines can pause apps and ask the partner. At most three must-do routines a day use partner approval. **[Proposed]**
- Recurrence: once, daily, every N days, chosen weekdays, several times a day, waking-hour intervals, fixed-length courses.
- Anchors: a routine can be tied to a clock time or to an event such as "after breakfast". Meal events are set by the owner or confirmed by a tap. The app never assumes a meal happened.
- Dependencies: a routine can sit at an offset from another, such as "30 minutes before breakfast". If the owner moves breakfast, the dependent routine moves with it.
- Fasting window: the owner sets the eating window. If a medicine marked "with food" lands outside the window, the app shows the clash and asks the owner to resolve it. The app never resolves it.
- Medicine: optional name, dose and instructions, typed by the owner. The app never creates or changes a dose, an interval or catch-up advice.
- Water: the owner sets the target. No universal target.
- Doctor's instructions: a free-text note per routine. The app displays it. The app does not interpret it.
- **Acceptance:** Alternate days, four times a day, chosen weekdays, meal offsets, end dates, edits, time zone change and daylight saving all produce the expected occurrences with no duplicate records. Schedule edits affect future occurrences only.

#### P1 and P2

- **P1, partner witness.** A partner in the same home can approve a due routine they saw, without waiting for a request.
- **P1, tag proof.** A QR or NFC tag on the pillbox, bottle or yoga mat. Scanning it completes the routine. A fallback exists for when the tag is out of reach.
- **P1, Health Connect.** Import steps, workouts and sleep with a separate permission. Show source and freshness. No advice from missing or stale data. No raw health data to the partner.
- **P2, adaptation.** Simple visible rules suggest fewer or better-timed reminders for flexible routines. The app shows the reason and asks first. It never changes a must-do routine, a medicine time, or what is shared. No AI model is needed.
- **Much later, text recognition.** Only as a suggestion the organiser confirms. Not before an accuracy test on Indian foil strips.

## 11. Health and safety limits

- The app is not a medical device. It does not diagnose, treat, cure or prevent any condition. The store listing and onboarding say so, and tell users to consult a professional. Whether the shared record's interval check and the timer make it medical device software in India is **[Open]** and needs a lawyer.
- No generated plans for a named condition. No "diabetes routine" or "PCOS plan" written by the app.
- No reading of blood glucose, blood pressure or similar values to recommend a next step.
- **Fasting gate.** Before a fasting routine is created, the app asks about pregnancy, glucose-lowering medicine and a history of eating disorders. A yes shows a "talk to your doctor first" message. A fasting routine can never be a must-do routine with a pause. **[Proposed]**
- No shaming around food, weight or missed routines.
- A missed or uncertain medicine never triggers dose advice.
- **Chart errors.** A wrong chart can cause harm. The app never fills a chart in. The organiser types and checks. Every chart says who made it, when, and from which prescription. Every chart tells the family to check with the doctor or pharmacist if anything changes.
- **Stale charts.** A stale chart is a safety risk. Re-check reminders, version marks and "replaced" labels are required (FR-04).
- **Children's doses.** Doses are in ml only, from the label or prescription. The app never calculates a dose, from weight or age. A short course shows its end date and says to talk to the doctor before stopping.
- **Fever readings.** The app records and shows them. It never says a reading is high, normal or dangerous, and never advises medicine (FR-24).
- **Look-alikes.** Stickers and enlarged differing text (FR-03). The chart never claims to identify a tablet.
- **Ayurvedic timing.** The notes could not confirm what the pack must print. The practitioner's words are typed in by the organiser.
- **Thyroid and other timing rules.** Quote sources as what sources say. The owner types the interval. No missed-dose rule, because the sources conflict.
- **Scans and photos.** They show a box or strip was in hand. They do not show a tablet was taken. The app never says "verified".
- These limits follow law-firm summaries of the rules, not the original regulations. A lawyer reviews them before any launch.

## 12. Privacy and security

- Consent is specific, informed and revocable, and belongs to the adult who owns the phone.
- Partner sharing is a separate opt-in that names the partner and lists each item shared.
- Collect the minimum. Encrypt in transit and at rest. Scoped access, rate limits, replay protection, and an audit trail for pairing and approvals.
- No ads. No sale of data. No sharing with pharma or insurers. No health or routine data in any analytics or ads tool.
- No location, no camera monitoring, no tracking of which apps the owner uses beyond what the pause needs on the device.
- Generic notification previews by default.
- Backup, retention, deletion timelines and breach response are written down before release.
- **Children's data.** A child profile holds health data about a minor. India's data law (DPDP Rules, notified November 2025) requires verifiable parental consent for under 18s. The notes say most duties start about mid-2027. v0.2 said 13 May 2027. The notes could not confirm the exact date. Check it. Europe, the UK and some US states treat health data more strictly. Each market gets a privacy review before it opens.
- **Data about a parent or child entered by a family member.** Whether a family member may enter an elderly parent's data is **[Open]** as a legal question. The notes say it is a consent grey area under DPDP and no source addressed it directly. A local-first design (data stays on the device, no server) reduces exposure. Storing medicine photos is also unverified.
- **Medicine photos stay on the device by default.** **[Proposed]** The chart is made on the device. A photo leaves the device only when the organiser shares the chart.
- **Proof photos** (the live photo fallback in FR-17) are kept for a short defined time. How long is **[Open]**.
- Medicine and child data in the shared record must sync between two phones, so it is on a server. This is a trade-off with the local-first idea. Keep it to the minimum fields.

## 13. Experience

**Owner app.** A returning-user home: next promise, promises list with "kept 3 of 4", the trusted person's last word, other routines folded away, one status line. Settings holds the partner, paused apps, permissions, the reliability checker and privacy.

**Organiser.** Opens the chart maker. Picks a person. Photographs a strip. Types the name. Picks slots and food rule. Sees the chart. Prints or shares. Gets a re-check reminder.

**Partner role.** Requests, History, Settings. Approve or Not now. Send encouragement. Mark "I am available". Set quiet hours. See backup proof. No remote control of anything.

**Elder.** Gets paper, or an image on a phone they already use. No sign-in.

**Core flow for release 3.** Build the promise, choose apps, invite the partner. When it is due: reminder, grace, pause, "Done, ask partner", approval, apps return, record saved.

**Wireframes.** The Figma file holds 87 screens that cover release 3 and onboarding. **The chart, the child log and the timer are not drawn yet.** That is a gap to close before release 1 and 2 are built.

**Accessibility.** TalkBack, scalable text, labels that do not rely on color, large touch targets, and the emergency exit reachable from every pause screen. Plain words throughout. The chart has the strongest needs: large type and an Indian language.

**Languages.** English first. Hindi and other Indian languages: **[Open]**. For the chart, this matters most.

## 14. Technical approach

- **Chart.** Generated on the device. A simple web page is the proposal. **[Open]** versus a screen in the Android app. PDF through the device's print function. Image through the device's share. No server needed. Running cost near zero.
- **Android for release 3.** Kotlin, Jetpack Compose, Room. Alarms through AlarmManager and WorkManager, restored after restart.
- **Pause mechanism.** Start with Usage Access plus an overlay and a foreground service. It avoids the accessibility declaration. It shows the task screen about a second late and is easy to revoke, which is acceptable because the partner is told. Use AccessibilityService only if the spike proves the first route is not good enough, and then with the full disclosure and declaration Google requires. **[Proposed]**
- **Alarm limits.** From Android 14, full-screen alerts and exact alarms are restricted for most apps. The ladder must work without them.
- **Backend.** Firebase Auth, Firestore, Cloud Functions, and FCM for push. The server validates every request. Local schedules work offline. Needed for the shared record and the promise loop. Not needed for the chart.
- **Offline.** Events queue with idempotency keys. An approval is never assumed delivered. With no network, the silence fallback and the emergency exit still work on the device.
- **Camera.** The live photo uses the camera only. No gallery picker. Whether an app can read the pack QR is unverified.
- **Cost guardrail.** No feature may add a cost per user per month beyond push and basic storage. No SMS, no calls, no paid AI calls per user, no automatic WhatsApp messages.
- **Data.** User, Device, Consent, Pairing, Person, Medicine, ChartVersion, ChildProfile, DoseLogEntry, Reading, Timer, Promise, ScheduleRule, Occurrence, CompletionEvent, ApprovalRequest, PauseSession, ProofRecord, Encouragement.
- The stack above is a proposal. It is confirmed by the feasibility spike, not by this document.

## 15. Price and business

- **India.** One yearly plan at the rupee equivalent of $10 to $12, all features. **[Decided]**
- **Structure.** The chart is free with no account. One paid household plan covers the shared record, promises, partner and pause. The partner and the elders never pay. **[Proposed]**
- **Other markets.** Google Play allows a different price per country. $20 to $25 a year in the US, Canada, UK, Europe, Dubai and Australia would still be the cheapest in the category. Or keep one price everywhere. **[Open]**
- **Free tier.** Option A: reminders and the chart are free, the pause and partner are paid. Option B: everything is paid after a trial. Option A grows faster and earns less per user. **[Open]**
- **Trial.** A trial long enough for the partner loop to prove itself, such as 14 or 30 days. **[Open]**

**What the price means.** Rough figures from category medians for India and Southeast Asia, where about 0.7% of downloads pay. They are not a forecast for this app.

| Downloads | Paying users | Yearly income after the store's cut |
|---|---|---|
| 100,000 | about 700 | about $6,500 |
| 1,000,000 | about 7,000 | about $65,000 |

- Paid advertising cannot pay for itself at this price. Growth has to come from the partner invite and word of mouth.
- Every partner is a possible next owner. The partner experience is the growth plan.
- A free chart is a way in. No evidence was found on how many chart users would pay for anything.
- Earlier apps in this space survived by selling to pharma or insurers. This product has ruled that out in section 12. That is a choice with a cost, and it should be made knowingly.

**What the notes add.**

- Adult children are the usual buyers of elder-care subscriptions in India. This comes from company statements, which is weak evidence.
- Those services bundle human help (nurse visits, a doctor on call) and cost far more than $10 to $12 a year. Your product is not that.
- No willingness-to-pay data was found for a family medicine app in India.
- **WhatsApp automatic reminders stay out.** Vendor quotes put each utility message at about 0.115 to 0.145 INR. A daily reminder is then about 45 to 55 INR per user per year before tax and provider fees. The vendors disagree and the figure is unverified. Meta's own rate card was not read. Sending a chart by hand to a family group costs nothing.
- **Big players.** The Indian pharmacy apps, Google, Samsung and the national health apps could ship a photo chart quickly. The notes could not confirm any has. A chart tool that is free and neutral is probably not their incentive, since they earn from medicine orders. That is my reasoning, not a sourced fact.

## 16. Tests before and during the build

**Purpose.** Find out whether each job works and whether people stay. These are usability tests, not clinical trials.

### Step 0 tests (section 8)

Run these first. **[Proposed]** What to watch:

| Test | What to watch |
|---|---|
| Your mother's chart | Do your parents use it? Which tablet do they pick? What do they ask you? Does a tablet get confused with another? Does the sheet need changing? |
| Four Sundays | Does she do it? Does she dislike the check? What does she say about a phone block? |
| Child syrup notes | Do both parents log? Did a double dose almost happen? How long did logging take? |

### Chart test before release 1 ships **[Proposed]**

- Watch a person who did not make the chart use it. They must not be helped.
- Print it. Share it on WhatsApp. Check it is still readable.
- Test with look-alike strips and stickers.
- Test with an Ayurvedic product where the practitioner gave the timing.

### Pilot for release 3 **[Proposed]**

- Start with 5 to 10 pairs you know personally. Then a few dozen pairs.
- Mid-range Xiaomi, Samsung, Vivo and Oppo phones, not flagships.
- One week of reminders only as a baseline. Then the full loop for at least 30 days.
- Informed consent from both people. Either can stop at any time.
- Every owner set the pause up themselves. See section 5.

**What to measure.**

| Measure | Why |
|---|---|
| Promises kept on time, baseline against loop | The core question |
| How the pause ended: approved, self-proved by scan, self-proved by photo, silent, declined, skipped, moved, emergency exit, cap | Shows whether the partner path and the backup proof are really used |
| Partner response time and share of requests answered | Partner burden |
| Both people still active at day 30, and at day 60 | The retention question |
| Owners who turn the pause off, and when | Reactance |
| Weekly check with each person, separately | Stress, pressure, conflict |
| Reminders that fired on time, per phone model | Reliability |

**Targets.** None are set. Set them after the baseline week. v0.1 carried targets you had not chosen, so this version carries none.

**Pass or fail checks.** These are not targets. They must all pass.

- Every scripted safety test passes: emergency exit, essential apps, no network, restart, uninstall.
- Zero wrong or duplicate dose records in scripted tests.
- Zero charts printed or shared without the four required lines (made on, made by, prescription date, check line).

**Stop rule.** Pause the pilot for a pair if either person reports pressure, anxiety or conflict caused by the app.

## 17. Test matrix and release gates

- **Chart:** wrong name typed, two medicines with the same sticker, photo missing, long list over one page, change of a medicine and the replaced mark, chart in an Indian language, no network, image readable after WhatsApp compression, A4 print scaling, combined sheet for a couple keeps people apart.
- **Child log:** two parents log within seconds, one phone offline, wrong child chosen, ml typed wrong, interval not typed, interval typed, course end date, time zone, restart.
- **Fever log:** reading typed wrong, Fahrenheit and Celsius mixed up, hourly reminder reaches its end time, reading and dose logged in the same minute, summary printed and shared.
- **Timer:** restart during the wait, wait that crosses midnight, no N typed, tablet logged twice.
- **Scheduling:** alternate days, several times a day, daylight saving, travel, course end, restart, offline, notifications denied, meal moved, fasting clash.
- **Approval:** partner asleep, quiet hours, no network on either side, wrong device, expired request, decline, double approval, removal of partner, two must-dos at once.
- **Pause:** essential apps reachable, emergency exit with no network, one hour cap reached, permission revoked, app killed by the phone, restart during a pause, uninstall, subscription lapse during a pause.
- **Backup proof:** no backup proof set up, gallery blocked, box with no readable code, "do it later" twice, partner reviews later.
- **Records:** accidental double tap, edit after completion, uncertain state.
- **Release gate for the chart:** a person who did not make it can use it correctly in a scripted check. Every chart carries the four lines. No field is filled by the app.
- **Release gate for the shared record:** a written legal opinion on the interval check and the timer. A privacy review for children's data. If the opinion is not in, those two features ship off or not at all.
- **Release gate for the pause:** no way to trap the owner, no unauthorized data access, a written Google Play policy review, and a privacy review. Any failure means the app ships without the pause.

## 18. Roadmap

1. **Step 0.** Paper tests. This week. **[Proposed]**
2. **Talk first.** Speak with about ten possible owners and their likely partners, separately. Also with organisers and a few older adults. Would they set this up? Would the partner accept the role? What would make them stop?
3. **Read the rules early.** Read Google Play's policy for the pause, and get the legal opinion on the interval check and the timer started. Reading costs nothing and both take time. **[Proposed]**
4. **Draw what is missing.** Wireframes for the chart, the child log and the timer. Test them with two people. The promise loop is already drawn in 87 screens.
5. **Release 1.** The picture chart. Platform decided first.
6. **Release 2.** The shared record and the timer, after the legal opinion.
7. **Feasibility spike.** Prove alarms, the pause, the emergency exit and one-tap approval on three real mid-range phones.
8. **Release 3.** The promise loop. The pause ships only if its gate passes.
9. **Pair pilot.** Section 16.
10. **India launch.** Only if the tests show people staying.
11. **Test markets.** Canada, US, UK and Europe, Dubai, Australia, each after its own privacy and pricing check.
12. **The whole-day plan, then P1 and P2.**

**How this maps to Scrum.** You asked to work in sprints. Step 0 and "talk first" are Sprint 0. Each release is then a run of short sprints, each with one goal and something real to show at the end. The backlog is not written yet.

## 19. Main risks

| Risk | Why it matters | What we do about it |
|---|---|---|
| Three products in one | Scope can eat a small team. Each job has strong single-purpose rivals. | Order the releases. Ship one at a time. Cut a release if the one before it fails. |
| A wrong or stale chart | A family could follow a wrong sheet | The app fills nothing in. Dates, maker, prescription date, check line, re-check reminder, "replaced" marks. |
| Using the pause on someone who did not choose it | Research links imposed monitoring to hiding and opposition. It sits near coercive control. As I read Google Play's rules, it would break store policy. | Section 5. The owner sets it up on their own phone. |
| The loop is untested and could backfire | Pressure from family is linked to worse adherence | Ally design in FR-19, partner load limits, the stop rule, step 0 and a pilot before a build |
| Partner fatigue | The product needs two people to stay, not one | Three requests a day, quiet hours, one-tap approval, silence fallback |
| Income is small at this price | About $6,500 a year per 100,000 downloads | No per-user costs, organic growth only, decide test-market pricing |
| Alarms and the pause get killed on common phones | One missed medicine alarm ends trust | FR-22, per-model testing, server backup push |
| A big player ships the chart | Pharmacy apps, Google, Samsung or a national health app could do it fast. The notes could not confirm any has. | Move fast on release 1. Check the pharmacy apps hands-on. Keep the chart free and simple. |
| Drift into medical territory | The interval check, the timer and any auto-reading bring regulation | Section 11, owner-typed rules, legal review, features shipped off if the opinion is not in |
| A bad lockout | One wrong pause can mean an uninstall | Essential apps list, emergency exit, one hour cap, fail open |
| A scan or photo is mistaken for proof | It can be faked and proves nothing about swallowing | Wording in the app and in this document. The partner reviews later. |
| Thin research | Two of the three new research threads were shallow. Many fetches failed. Many items are "unverified". | Section 21. Do not quote this document's evidence as settled. |

## 20. Decision log

**Decided by you.**

- First user for the promise loop is the self-discipline user who appoints a trusted person.
- The trusted person's approval is what brings the apps back.
- India first. Canada, US, UK and Europe, Dubai and Australia as later test markets.
- All features for at most $10 to $12 a year.
- The product covers the whole day, not only medicine. (See proposal 22 about build order.)
- The home cases in section 2 are the cases the product must serve.
- The principle: "We need to solve the problem, not create the mobile app."
- Four wireframe features, approved on 15 December: a returning-user home with a short list of promises, "pause everything except essentials" as one switch, box scan and live photo as self-proof when the partner is not available, and "do it later today".
- The pause ends by itself after one hour.
- Photo or other self-proof is allowed as the fallback when the partner is not available. (This reverses v0.2.)
- Chart first. The picture chart is built before the promise loop. (16 December.)
- A fever log for a child, so the family can note the temperature as the doctor asked. It is part of this product, not a separate one. (16 December.)

**Proposed by me. Confirm or strike each one.**

From v0.2, with their new status:

1. Only chosen apps are paused, never the whole phone. **Kept.** Now also "everything except essentials" as an option. A true whole-phone block stays impossible. Not optional: Google Play rules and user safety require it.
2. If the partner is silent for 10 minutes, the apps return and the record says "not confirmed". **Changed.** If a backup proof is set up, the owner can self-prove by box scan or live photo. If not, this rule stands.
3. Emergency exit with a short wait (60 seconds as a starting point), and the partner is told. **Kept.**
4. Maximum pause of 60 minutes, which the owner can shorten. **Now decided.** The one hour cap is **[Decided]**. Whether the owner can shorten it stays proposed.
5. At most three partner-approved must-do routines a day. **Kept.** Now written as up to three promises.
6. The partner is told once if the pause is switched off or the app goes silent. **Kept.**
7. The partner uses the same Android app. No web companion in the MVP. **Kept.**
8. The partner never pays. **Kept.** Elders never pay either.
9. Adults only, one partner per owner. **Changed.** Owners are adults. Children come in as dependents managed by parents.
10. Fasting can never be a must-do routine with a pause, and it has a safety check. **Kept.**
11. The owner or their doctor writes all health rules. The app generates none. **Kept.** The organiser types from a prescription.
12. No ads, no data sales, no pharma or insurer deals. **Kept.**
13. Usage Access plus overlay as the first pause mechanism. **Kept.**
14. Remote elder care is not the MVP. **Changed.** A chart is made for parents. Remote monitoring of a parent's phone stays out.
15. Pilot shape, with no numeric targets until a baseline exists. **Changed.** Step 0 comes first. The pilot is for release 3.

New in v0.3:

16. The product is three jobs in order: KNOW, SHARE, PROMISE.
17. Build order: step 0, then release 1, then release 2, then release 3. **Decided in part.** Chart before the promise loop is yours now. Step 0 first, and the shared record as release 2, are still my proposals.
18. The consent rule in section 5. Not optional.
19. The five roles, with the organiser as buyer. The organiser may be a son, a daughter or a mother.
20. Step 0: three paper tests this week.
21. The picture chart is free with no account. One paid household plan covers the rest.
22. The whole day in one plan is built last. **This changes something you decided. Confirm or reject.**
23. Chart platform: a simple web page that generates on the device. (Also **[Open]**.)
24. The chart is made by the organiser typing. No text recognition, no medicine database, no interaction checks, no dose suggestions.
25. Stickers for look-alike tablets, with enlarged differing text.
26. Every chart carries made on, made by, prescription date and a check line. Re-check reminder. Old versions marked replaced.
27. For AYUSH products, the organiser asks the practitioner and types what they say.
28. Medicine photos stay on the device by default.
29. Child dose log with who gave it, ml, and time since the last dose. Doses in ml only. The app never calculates a dose.
30. "Too soon" check from a typed interval only. Needs legal review.
31. Dose shown as a picture of a syringe or cup.
32. Short-course mode with a visible end date.
33. "Then wait" timer with N typed by the owner. Needs legal review.
34. A plain rule card that quotes its source. Needs legal review.
35. Water is an optional reminder, off by default.
36. Details of the wireframe features: "do it later" once per promise per day; the barcode already printed on the box; a plain "kept 3 of 4" count with no streaks; up to three promises.
37. Counting tablets by camera is not built. A photo goes to a person, not to a machine.
38. Live photo is camera only, with no gallery.
39. The partner sees what is coming up and can mark "I am available".
40. Proof photos are kept for a short defined time. How long is **[Open]**.
41. No automatic WhatsApp messages. The organiser shares charts by hand.
42. The name "Vachan (working title)". Not trademark checked.
43. Fever log details: it lives in release 2 on the same timeline as the doses; one unit chosen once; reminders at the interval the doctor gave, with an end time; a one-page summary for the doctor; the app never judges a reading; temperature for children only for now.

**Still open.**

- Chart platform: a web page or inside the Android app.
- Morning or evening for the Sunday 7:00 case. You said 7 o'clock. The wireframes show 7:00 PM, which was my guess.
- Languages at launch. For the chart, this matters most.
- How often the organiser is reminded to re-check a chart.
- Whether a "too soon" check or a timer makes the product medical device software in India.
- How long proof photos are kept.
- Whether the app may alert when a reading crosses a number the doctor gave, or only show the doctor's line.
- Whether a family member may enter a parent's data under India's data law.
- Price in test markets: one price everywhere, or higher outside India.
- Free tier or paid after trial, and the trial length.
- Minimum Android version and the exact pilot phones.
- Data retention periods.
- Who does the legal and privacy review, and when.
- What you want this to be: a business, or a product that helps people and covers its costs. The price points to the second. The plan should match.

## 21. Not verified

- The core hypothesis of the promise loop. No study and no competitor has tested it.
- The hypotheses for the chart and the shared record. No trial of either was found.
- **Two of the three new research threads were shallow.** The elder medicine thread and the low-tech delivery thread were thin. Many fetches failed (captchas, paywalls, blocked pages). Many items in those notes are marked "unverified" and some are leads, not facts. Read each notes file's own gap list.
- Fever logs were not researched at all. Nothing here says a fever log helps.
- No hands-on check of any app. All app features come from store listings, help pages and vendor claims. This includes Medisafe, MyTherapy, the Indian pharmacy apps, the baby trackers, the dose trackers and the thyroid apps.
- Whether the Indian pharmacy apps (Tata 1mg, PharmEasy, Apollo 24|7, Netmeds) already do a photo chart.
- Print habits in Indian homes: printer ownership, shop cost per page, whether charts are used on a wall or fridge.
- Medicine database licensing (1mg, MIMS, Jan Aushadhi, a national drug database).
- Whether an app can read the pack QR, and whether it carries what a family would need.
- Reading foil strips by camera. No accuracy study of reading Indian strips was found.
- Whether Ayurvedic packs must print timing or dose. Rule 161 was not read in full.
- How India's data law treats data a family member enters about a parent or child.
- Whether a "too soon" check or a thyroid timer is medical device software under Indian rules.
- The exact 2014 Yin counselling trial figures and the citation for the 386-caregiver Indian dosing study were not confirmed.
- Google Play listings could not be read during research. An Android rival with partner approval may exist. "Pacts: Accountability Partner" should be checked by hand.
- Whether Google Play's rules on monitoring apps cover a pause that one adult sets up on another adult's phone. That it would break policy is my reading. It was not researched.
- Whether Usage Access plus overlay is reliable enough on Xiaomi, Oppo and Vivo phones.
- Whether this kind of app qualifies for exact alarms or a battery exemption under Google Play rules.
- All regulatory points come from law-firm summaries, not the original documents.
- WhatsApp message prices come from vendors, who disagree. Meta's own rate card for India was not confirmed.
- Income figures are category medians for a region, not data about this product.
- Whether people in India will pay $10 to $12 a year for this. No willingness-to-pay data was found.
- Who manages family medicine in Indian homes. The role is assumed in studies. It is not measured.
- Indian data on spousal pressure, reactance and autonomy in medicine taking. All couples evidence is Western.

## 22. References

- Research report: [Routine accountability app competitors](reports/Routine%20accountability%20app%20competitors.md). It holds the sources for every competitor, study and policy point on the promise loop.
- Research report: [Household medicine problems and fixes](reports/Household%20medicine%20problems%20and%20fixes.md). It holds the sources for the chart, the shared record, the timer, the water and the family cases. The research notes behind it are in the research notes folder.
- Google Play, use of the Accessibility API: https://support.google.com/googleplay/android-developer/answer/10964491
- Google Play, permissions and APIs that access sensitive information: https://support.google.com/googleplay/android-developer/answer/9888170
- Google Play, health content and services: https://support.google.com/googleplay/android-developer/answer/16679511
- Health Connect data types: https://developer.android.com/health-and-fitness/health-connect/data-types
- Background app restrictions by phone brand: https://dontkillmyapp.com/

These links come from the research reports. Policies change. They are starting points, not a compliance approval. The reference links listed in v0.1 were not checked and are not carried over.
