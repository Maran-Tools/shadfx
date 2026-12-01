ok rereview. we made many improvements, changes.
as before, focus on:
- no unused tests, good readable tests, nice structure etc
- well tests, all important areas or likely regression areas covered
- good doc
- shadcn, tailwind and WCAG compatible, exceptions documented
- all modena flaws eliminated
- all good styled

- good sampler
- all variants and typographcy, spacings, styles like corners in there
- anything else?
- no unused css

- works out of the box with my other libraries (both are sibling folders):
  - extended-table
  - svg-node
- CSS from those two projects do not belong into this library. They both should have a stylesheet that works with modena and shadfx. Most of the time this is a werid but still straighforward thing.
- We 'polyfill' all modena color variables here, and the libraries use the modena color variables
