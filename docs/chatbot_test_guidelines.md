# Chatbot Test Design Guidelines

## Purpose

These guidelines help the team test whether the recycling chatbot handles realistic user questions and responds within the application's supported scope.

## Test input coverage

Test cases should include:

- Positive inputs that ask supported recycling questions.
- Negative or unsupported inputs that the chatbot should not answer with invented information.
- Different phrasings of the same question to check response consistency.
- Slang and minor spelling mistakes.
- Short keywords and long, detailed questions.
- Multi-turn conversations that refer to earlier messages.
- Edge cases, including unrelated questions and unsupported waste categories.

## Recording results

Run each test against the integrated application. Record the actual response and mark whether it meets the expected behavior. If a test fails, describe the problem and the correction needed.

Do not mark a test as passed before running it. Expected behavior is a testing target, not a claim that the chatbot already behaves this way.

