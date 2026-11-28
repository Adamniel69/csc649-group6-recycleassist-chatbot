# Recycling Facility Data Guide

## Purpose

This guide defines the information needed to help users find potentially suitable recycling facilities and describes how facility information should be checked.

## Suggested data fields

| Field | Description |
|---|---|
| Facility name | Official or commonly used facility name |
| Address | Location or street address |
| Latitude | Geographic latitude used for map display |
| Longitude | Geographic longitude used for map display |
| Accepted materials | Materials the facility states it accepts |
| Operating hours | Opening hours, when available |
| Source | Website, authority, or other source used |
| Last verified | Date the information was last checked |

## Data quality checks

- Confirm that the facility exists using a reliable source.
- Check that the name and address refer to the same location.
- Check that the coordinates match the stated location.
- Record accepted materials and operating hours only when the source provides them.
- Do not guess missing information.
- Record the source and date checked.
- Recheck information when possible because facility details may change.

## Test input coverage

Facility-related tests should include:

- Positive requests for facilities that match available data.
- Negative requests for facilities or details that are not in the dataset.
- Different phrasings of the same facility question.
- Slang, minor spelling errors, short keywords, and long questions.
- Multi-turn questions that refer to a previously discussed waste item or facility.
- Edge cases, such as unsupported locations and missing facility information.

Use `tests/facility_data_test_cases.csv` to review these situations.

## Recording results

Run each test against the integrated application and record the actual response. Mark a test as passed only when the observed behavior matches the expected behavior. If a test fails, record the issue and the correction needed.

## Limitations

Facility information may be incomplete or outdated. A facility shown by the application should be treated as a possible location, not a guarantee that it is open or accepts a particular item. Users should confirm current requirements with the facility before visiting.
