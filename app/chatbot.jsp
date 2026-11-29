<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recycling Assistant</title>
    <style>
        * { box-sizing: border-box; }

        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: #f3f4f6;
            color: #1f2937;
        }

        .chat-card {
            width: min(700px, calc(100% - 32px));
            margin: 48px auto;
            padding: 24px;
            background: white;
            border-radius: 14px;
            box-shadow: 0 8px 28px rgba(0, 0, 0, 0.08);
        }

        h1 { margin-top: 0; font-size: 25px; }
        .subtitle { color: #6b7280; }

        .chat-messages {
            display: flex;
            flex-direction: column;
            gap: 14px;
            margin: 24px 0;
        }

        .message {
            max-width: 85%;
            padding: 12px 16px;
            border-radius: 12px;
            line-height: 1.5;
            overflow-wrap: anywhere;
            white-space: pre-wrap;
        }

        .user-message {
            align-self: flex-end;
            background: #4f46e5;
            color: white;
            border-bottom-right-radius: 4px;
        }

        .assistant-message {
            align-self: flex-start;
            background: #f3f4f6;
            color: #1f2937;
            border-bottom-left-radius: 4px;
        }

        .chat-form {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }

        textarea {
            width: 100%;
            min-height: 100px;
            resize: vertical;
            padding: 12px;
            border: 1px solid #d1d5db;
            border-radius: 8px;
            font: inherit;
        }

        button {
            align-self: flex-end;
            padding: 11px 20px;
            border: 0;
            border-radius: 8px;
            background: #4f46e5;
            color: white;
            font-weight: 600;
            cursor: pointer;
        }

        button:hover { background: #4338ca; }
        button:disabled { opacity: 0.6; cursor: wait; }

        .loading {
            display: none;
            align-items: center;
            gap: 10px;
            color: #6b7280;
            margin-top: 16px;
        }

        .loading.visible { display: flex; }

        .spinner {
            width: 18px;
            height: 18px;
            border: 3px solid #e5e7eb;
            border-top-color: #4f46e5;
            border-radius: 50%;
            animation: spin 0.8s linear infinite;
        }

        @keyframes spin {
            to { transform: rotate(360deg); }
        }

        .error-message {
            display: none;
            margin-top: 12px;
            padding: 12px;
            border: 1px solid #fecaca;
            border-radius: 8px;
            background: #fef2f2;
            color: #b91c1c;
        }

        .error-message.visible { display: block; }

        .history-controls {
            display: flex;
            justify-content: flex-end;
            margin-top: 12px;
        }

        .clear-button {
            padding: 8px 12px;
            background: #e5e7eb;
            color: #374151;
        }

        .clear-button:hover { background: #d1d5db; }

        @media (max-width: 480px) {
            .chat-card {
                margin: 20px auto;
                padding: 18px;
            }

            .message { max-width: 95%; }
        }
    </style>
</head>
<body>
    <main class="chat-card">
        <h1>Recycling Assistant</h1>
        <p class="subtitle">Ask questions about waste classification and recycling.</p>

        <div id="chatMessages" class="chat-messages" aria-live="polite"></div>

        <%
            String answer = (String) session.getAttribute("answer");
            if (answer != null) {
                String safeAnswer = answer.replace("&", "&amp;")
                        .replace("<", "&lt;")
                        .replace(">", "&gt;")
                        .replace("\"", "&quot;")
                        .replace("'", "&#39;");
        %>
            <div id="serverAnswer" hidden><%= safeAnswer %></div>
        <%
                session.removeAttribute("answer");
            }
        %>

       <form id="chatForm" class="chat-form"
      action="${pageContext.request.contextPath}/ChatbotServlet"
      method="post">
            <textarea
                id="question"
                name="question"
                placeholder="Type your recycling question here..."
                required></textarea>
            <button id="sendButton" type="submit">Send Message</button>
        </form>

        <div id="errorMessage" class="error-message" role="alert"></div>

        <div id="loadingIndicator" class="loading" role="status" aria-live="polite">
            <span class="spinner" aria-hidden="true"></span>
            <span>Preparing your answer...</span>
        </div>

        <div class="history-controls">
            <button id="clearHistory" class="clear-button" type="button">
                Clear Chat History
            </button>
        </div>
    </main>

    <script>
        const historyKey = "recyclingAssistantHistory";
        const pendingQuestionKey = "recyclingAssistantPendingQuestion";
        const chatMessages = document.getElementById("chatMessages");
        const chatForm = document.getElementById("chatForm");
        const questionInput = document.getElementById("question");
        const sendButton = document.getElementById("sendButton");
        const loadingIndicator = document.getElementById("loadingIndicator");
        const errorMessage = document.getElementById("errorMessage");
        const clearHistoryButton = document.getElementById("clearHistory");

        function showError(message) {
            errorMessage.textContent = message;
            errorMessage.classList.add("visible");
        }

        function clearError() {
            errorMessage.textContent = "";
            errorMessage.classList.remove("visible");
        }

        function getHistory() {
            try {
                return JSON.parse(localStorage.getItem(historyKey)) || [];
            } catch (error) {
                showError("Chat history could not be loaded from this browser.");
                return [];
            }
        }

        function saveHistory(history) {
            try {
                localStorage.setItem(historyKey, JSON.stringify(history));
                return true;
            } catch (error) {
                showError("Chat history could not be saved in this browser.");
                return false;
            }
        }

        function addMessage(role, text) {
            const message = document.createElement("div");
            message.classList.add("message");
            message.classList.add(
                role === "user" ? "user-message" : "assistant-message"
            );
            message.textContent = text;
            chatMessages.appendChild(message);
        }

        function displayHistory() {
            chatMessages.replaceChildren();

            getHistory().forEach(function (message) {
                addMessage(message.role, message.text);
            });
        }

        chatForm.addEventListener("submit", function (event) {
            clearError();

            const question = questionInput.value.trim();

            if (!question) {
                event.preventDefault();
                showError("Please enter a question before sending.");
                questionInput.focus();
                return;
            }

            try {
                const history = getHistory();
                history.push({ role: "user", text: question });

                if (!saveHistory(history)) {
                    event.preventDefault();
                    return;
                }

                localStorage.setItem(pendingQuestionKey, question);
            } catch (error) {
                event.preventDefault();
                showError("Your question could not be saved. Please try again.");
                return;
            }

            sendButton.disabled = true;
            sendButton.textContent = "Sending...";
            loadingIndicator.classList.add("visible");
        });

        const serverAnswer = document.getElementById("serverAnswer");

        if (serverAnswer) {
            const answerText = serverAnswer.textContent.trim();

            if (answerText) {
                const history = getHistory();
                history.push({ role: "assistant", text: answerText });
                saveHistory(history);
            }

            localStorage.removeItem(pendingQuestionKey);
        }

        displayHistory();

        questionInput.addEventListener("input", clearError);

        clearHistoryButton.addEventListener("click", function () {
            try {
                localStorage.removeItem(historyKey);
                localStorage.removeItem(pendingQuestionKey);
                clearError();
                displayHistory();
            } catch (error) {
                showError("Chat history could not be cleared. Please try again.");
            }
        });
    </script>
</body>
</html>
