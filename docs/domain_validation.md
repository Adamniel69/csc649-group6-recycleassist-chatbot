# Recycling Domain Validation

## Purpose

This document records how the recycling chatbot's answers should be reviewed for clarity, caution, and relevance.

## Review checklist

- Check that answers do not claim an item is accepted by every recycling facility.
- Check that local requirements are not presented as universal rules.
- Check that the chatbot does not invent facility names, addresses, or operating hours.
- Check that uncertain or unsupported questions receive a clear limitation statement.
- Check that waste outside the supported categories is not classified with confidence.
- Check that image classification is not claimed unless the application actually receives and analyses an image.

## Test cases

Use `tests/domain_test_cases.csv` to review representative recycling questions.

For each test, record whether the response meets the expected behavior. If it does not, record the observed response and the correction needed.

## Limitations

The chatbot's guidance is general information. Facility acceptance rules can vary by location and programme. A predicted waste category does not guarantee that an item is recyclable or accepted at a specific facility.

This review does not prove that the chatbot is accurate in every situation. Results should be recorded after the tests are run against the integrated application.
