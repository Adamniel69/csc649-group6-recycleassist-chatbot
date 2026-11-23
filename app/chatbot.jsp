<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Domain Chatbot</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; font-family: Arial, sans-serif; background: #f3f4f6; color: #1f2937; }
        .chat-card { width: min(700px, calc(100% - 32px)); margin: 48px auto; padding: 24px; background: white; border-radius: 14px; box-shadow: 0 8px 28px rgba(0,0,0,.08); }
        h1 { margin-top: 0; font-size: 25px; }
        p { color: #6b7280; }
        textarea { width: 100%; min-height: 110px; resize: vertical; padding: 12px; border: 1px solid #d1d5db; border-radius: 8px; font: inherit; }
        button { margin-top: 12px; padding: 11px 20px; border: 0; border-radius: 8px; background: #4f46e5; color: white; font-weight: 600; cursor: pointer; }
        button:hover { background: #4338ca; }
        .answer { margin-top: 22px; padding: 16px; background: #f9fafb; border: 1px solid #e5e7eb; border-radius: 8px; white-space: pre-wrap; overflow-wrap: anywhere; }
    </style>
</head>
<body>
    <main class="chat-card">
        <h1>Domain-Specific AI Assistant</h1>
        <p>Ask a question related to this project's domain.</p>
        <form action="ChatbotServlet" method="post">
            <textarea name="question" placeholder="Type your question here..." required></textarea>
            <button type="submit">Send question</button>
        </form>
        <%
            String answer = (String) session.getAttribute("answer");
            if (answer != null) {
                String safeAnswer = answer.replace("&", "&amp;")
                        .replace("<", "&lt;")
                        .replace(">", "&gt;")
                        .replace("\"", "&quot;")
                        .replace("'", "&#39;");
        %>
            <section class="answer">
                <strong>Assistant</strong>
                <p><%= safeAnswer %></p>
            </section>
        <%
                session.removeAttribute("answer");
            }
        %>
    </main>
</body>
</html>
