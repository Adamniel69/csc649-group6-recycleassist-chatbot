# FAQ Content Review

## 1. Purpose

This document describes how the recycling FAQ dataset is reviewed before it is used by the chatbot.

The review aims to improve the clarity, consistency and reliability of the recycling information.

## 2. Review Criteria

Each FAQ entry should be reviewed for:

- Question clarity
- Answer accuracy
- Duplicate questions
- Contradictory information
- Unsupported recycling claims
- Consistent waste category terminology
- Relevant source information

## 3. Recycling Information Limitations

The FAQ dataset covers six supported waste categories:

1. Plastic
2. Paper
3. Cardboard
4. Glass
5. Metal
6. Organic waste

The categories are intended for the project's prototype.

Some products contain multiple materials or coatings. Their recycling suitability may depend on local recycling instructions.

The chatbot must not guarantee that an item will be accepted by every recycling facility.

## 4. Review Procedure

1. Read each question and answer in the FAQ dataset.
2. Identify unclear or repeated questions.
3. Check whether the answers contain unsupported claims.
4. Review relevant source information.
5. Correct inaccurate or misleading wording.
6. Record any changes in GitHub.

## 5. Review Records

Use tests/faq_content_quality_cases.csv to record the review results.

Do not mark a test as passed until the relevant FAQ entries have actually been checked.
