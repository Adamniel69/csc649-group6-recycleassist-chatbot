<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recycling Assistant</title>
    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: #f3f4f6;
            color: #1f2937;
        }

        .chat-card {
            width: min(750px, calc(100% - 32px));
            margin: 48px auto;
            padding: 24px;
            background: white;
            border-radius: 14px;
            box-shadow: 0 8px 28px rgba(0,0,0,.08);
        }

        .chat-header {
            padding-bottom: 18px;
            border-bottom: 1px solid #e5e7eb;
        }

        h1 {
            margin: 0;
            font-size: 26px;
        }

        .subtitle {
            margin-bottom: 0;
            color: #6b7280;
        }

        .chat-messages {
            display: flex;
            flex-direction: column;
            gap: 14px;
            min-height: 300px;
            margin-top: 24px;
            padding: 18px;
            background: #f9fafb;
            border: 1px solid #e5e7eb;
            border-radius: 10px;
        }

        .message {
            max-width: 80%;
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

        .welcome-message {
            color: #6b7280;
            text-align: center;
            padding: 90px 10px;
        }

        .answer {
            margin-top: 16px;
            padding: 16px;
            background: #eef2ff;
            border-radius: 10px;
            white-space: pre-wrap;
            overflow-wrap: anywhere;
        }

        .chat-form {
            margin-top: 18px;
        }

        textarea {
            width: 100%;
            min-height: 90px;
            resize: vertical;
            padding: 14px;
            border: 1px solid #d1d5db;
            border-radius: 10px;
            font: inherit;
        }

        textarea:focus {
            outline: none;
            border-color: #4f46e5;
        }

        button {
            margin-top: 12px;
            padding: 12px 24px;
            border: none;
            border-radius: 8px;
            background: #4f46e5;
            color: white;
            font-weight: 600;
            cursor: pointer;
        }

        button:hover {
            background: #4338ca;
        }
    </style>
</head>
<body>
    <main class="chat-card">
        <header class="chat-header">
            <h1>Recycling Assistant</h1>
            <p class="subtitle">
                Your AI assistant for waste classification and recycling information.
            </p>
        </header>

        <section class="chat-messages">
            <div class="welcome-message">
                <h3>Welcome to Recycling Assistant!</h3>
                <p>Ask me anything about recycling and waste management.</p>
            </div>

            <%
                String answer = (String) session.getAttribute("answer");
                if (answer != null) {
                    String safeAnswer = answer.replace("&", "&amp;")
                            .replace("<", "&lt;")
                            .replace(">", "&gt;")
                            .replace("\"", "&quot;")
                            .replace("'", "&#39;");
            %>
                <div class="answer">
                    <strong>Assistant</strong>
                    <p><%= safeAnswer %></p>
                </div>
            <%
                    session.removeAttribute("answer");
                }
            %>
        </section>

        <form class="chat-form" action="ChatbotServlet" method="post">
            <textarea
                name="question"
                placeholder="Ask a question about recycling..."
                required></textarea>

            <button type="submit">Send Message</button>
        </form>
    </main>
</body>
</html>
