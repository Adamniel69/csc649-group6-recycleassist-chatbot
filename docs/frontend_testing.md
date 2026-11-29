# Frontend Testing Documentation

## 1. Purpose

This document describes how the RecycleAssist chatbot interface should be tested.

The tests focus on usability, accessibility, responsiveness and user interaction.

## 2. Testing Areas

### 2.1 Chat Interface

- Chat messages appear correctly.
- User and assistant messages use different styles.
- Long messages do not overflow the page.
- Chat history is displayed correctly.

### 2.2 Input Field

- Users can enter a question.
- Empty questions are rejected.
- The character counter updates correctly.
- The input field prevents more than 1000 characters.

### 2.3 Buttons

- The send button submits the question.
- The loading indicator appears during submission.
- The clear history button removes saved messages.

### 2.4 Error Handling

- Error messages are displayed clearly.
- Error messages disappear when users start entering a new question.
- The interface remains usable after an error.

### 2.5 Responsive Design

- The chatbot works on desktop screens.
- The chatbot works on mobile screens.
- Text and buttons remain visible.
- No unnecessary horizontal scrolling occurs.

### 2.6 Accessibility

- The question input has a clear label.
- Buttons have descriptive text.
- Chat updates use an accessible live region.
- Keyboard users can navigate the interface.

## 3. Testing Procedure

1. Open the chatbot page.
2. Test the question input field.
3. Submit a normal question.
4. Check the loading indicator.
5. Check the displayed response.
6. Test empty and long inputs.
7. Test the clear history button.
8. Resize the browser to a mobile screen size.
9. Check keyboard navigation.

## 4. Test Results

Record actual results in the frontend test case file.

Do not mark tests as passed without executing them.

## 5. Limitations

- Chat history is stored in the current browser using localStorage.
- Chat history is not shared between different devices.
- The frontend depends on the backend Servlet to generate chatbot responses.
- A successful interface test does not guarantee that the Gemini API is working.
**
