# Paper test sheets (step 0)

Printable A4 sheets for the step 0 paper tests in the PRD (section 8 and 16). No app needed.

| File | What it is | Paper |
|---|---|---|
| pdf/00-all-sheets.pdf | All sheets in one file | A4 |
| pdf/01-chart-one-person.pdf | Picture medicine chart, blank, 5 medicines | A4 landscape |
| pdf/02-chart-couple.pdf | Chart for two people, kept apart (numbers vs letters) | A4 landscape |
| pdf/03-chart-example-filled.pdf | Filled sample, made-up medicine names | A4 landscape |
| pdf/04-sticker-sheet.pdf | Number and letter stickers for look-alike strips | A4 portrait, print at 100% |
| pdf/05-child-dose-fever-log.pdf | Child syrup dose and fever log for two parents | A4 portrait |
| pdf/06-weekly-promise-tracker.pdf | Weekly promise, done and confirmed by | A4 portrait |
| pdf/07-message-templates.pdf | Message templates for done, confirm, dose, fever, chart share | A4 portrait |
| pdf/08-step0-observation-notes.pdf | Notes sheet for the three step 0 tests | A4 portrait |
| png/09-chart-share-image-1080x1350.png | Sample chart as a phone image to share by hand | 1080 x 1350 px |

## Rules the sheets follow
- They record and show. No dose, timing or "high / normal" is suggested. Time boxes stay blank for the family to copy what the doctor wrote.
- Before and after food use a word plus a symbol (empty plate, full plate), never colour alone.
- Stickers carry a number or letter, so colour is never the only cue.
- Every chart shows made on, made by, prescription date, a "replaced on" box and the line to check with the doctor or pharmacist (FR-04).
- Sample medicines (Calmora, Zentrix, Herbava) are made up.

## Edit and rebuild
Sources are in `src/build.js`. The generated HTML is in `html/`. To rebuild: `cd src && node build.js` (needs Node and Playwright with Chromium), then `pdfunite pdf/0[1-8]*.pdf pdf/00-all-sheets.pdf`.

Not yet included: an interview note template. There is no interview guide in the repo yet.
