# Gemini API Testing Guide

## 1. Purpose

This document describes how to test the Gemini API integration used by the recycling chatbot.

The tests focus on request handling, API configuration, response generation and error handling.

## 2. API Configuration

The application uses the GEMINI_API_KEY environment variable.

The API key must be configured before testing.

The key must not be committed to GitHub or included in public documentation.

## 3. Test Coverage

The Gemini API should be checked for:

- Normal question processing
- Empty prompts
- Long prompts
- Special characters
- Invalid or missing API keys
- Rate limit errors
- Network failures
- Empty responses
- Unsupported questions
- FAQ-supported questions

## 4. Testing Procedure

1. Start the Java web application.
2. Confirm that the Gemini API key is configured.
3. Open the chatbot page.
4. Submit a normal recycling question.
5. Check whether the chatbot returns an answer.
6. Test the error scenarios listed in gemini_api_test_cases.csv.
7. Record the actual result and test status.

## 5. Important Limitations

- Gemini responses may vary between requests.
- A successful API response does not guarantee factual accuracy.
- The assistant must not invent local recycling facility information.
- API availability depends on network access and service limits.
- Test results must be recorded only after actual execution.
