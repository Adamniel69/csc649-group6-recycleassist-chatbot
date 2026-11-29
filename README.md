# RecycleAssist – Recycling Assistant Chatbot

RecycleAssist is an AI-powered recycling chatbot that helps users understand waste categories, recycling methods, and proper waste disposal through natural-language questions.

## Team

| Name | GitHub username | Role |
|---|---|---|
| Adam | `Adamniel69` | Project Leader / Backend Developer |
| Raja | `Auriniadelio` | Frontend Developer |
| Nurman | `nurman-aiman` | Backend Developer / Model Integrator |
| Arif | `arif-fahmi17` | Domain Specialist |

## Domain and dataset

RecycleAssist focuses on waste management and recycling information.

The project uses a custom CSV dataset named `recycling_faq.csv`, containing approximately 50 question-and-answer pairs covering six waste categories:

- Plastic
- Paper
- Cardboard
- Glass
- Metal
- Organic waste

The dataset was manually prepared using general recycling knowledge. It provides information about waste classification, recycling methods, and preparation before recycling. The dataset source and preparation details are documented in `data/DATA_SOURCE.md`.

## Architecture

RecycleAssist uses a Java web application architecture. Users submit questions through the chatbot interface. The backend retrieves relevant information from the FAQ dataset and sends the question and retrieved context to the Gemini API. The generated response is then displayed to the user.

**System workflow:**

```mermaid
flowchart TD
    A[User] --> B[Chatbot Interface]
    B --> C[Java Servlet]
    C --> D[FAQ Retrieval Service]
    D --> E[Recycling FAQ CSV]
    E --> F[Relevant FAQ Context]
    F --> G[Prompt Service]
    C --> G
    G --> H[Gemini API]
    H --> I[Generated Response]
    I --> C
    C --> B
    B --> A
```

**Main components:**

- **Frontend:** JSP, HTML, CSS and JavaScript.
- **Backend:** Java Jakarta Servlet.
- **Dataset:** Custom CSV recycling FAQ.
- **Retrieval:** Keyword-based FAQ matching.
- **AI integration:** Google Gemini API.
- **Server:** Apache Tomcat.

## Model

RecycleAssist uses the Google Gemini API for natural-language response generation.

**Configured model:** `gemini-3.5-flash-lite`

The model is used because it supports conversational responses and can process the user's question together with relevant FAQ information.

**Main configuration:**

| Parameter | Configuration |
|---|---|
| AI provider | Google Gemini API |
| Model | `gemini-3.5-flash-lite` |
| API endpoint | Gemini `generateContent` |
| Retrieval method | Keyword-based FAQ matching |
| Dataset format | CSV |
| Conversation context | FAQ information and current user question |

The application uses the API's default generation settings unless otherwise configured. The API key is loaded through the `GEMINI_API_KEY` environment variable and is not stored in the source code.

## How to run

### Requirements

- JDK 17 or later
- Apache Tomcat 10.1 or later
- NetBeans IDE
- Internet connection
- Google Gemini API key

### Setup

1. Clone or download this GitHub repository.
2. Open the `RecycleAssist` project in NetBeans.
3. Configure Apache Tomcat as the project's server.
4. Make sure `recycling_faq.csv` is located in the application's `data` folder.
5. Obtain a Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey).
6. Set the `GEMINI_API_KEY` environment variable in your operating system.
7. Restart NetBeans so the environment variable is available.
8. Right-click the project and select **Clean and Build**.
9. Select **Run** to start the application.

Open the application in your browser:

`http://localhost:8080/RecycleAssist/`

The application context path may differ depending on the project configuration.

**Note:** This project uses a Java environment variable for API configuration. A `.env` file is not required by the current implementation. Never upload your actual API key to GitHub.

## Demo

**Demo video:** https://youtu.be/XrFIvAV6nnQ

**Application screenshots:**

- <img width="811" height="435" alt="image" src="https://github.com/user-attachments/assets/7f5676f2-bde4-4094-aedf-18ae21292d37" />

- <img width="749" height="660" alt="image" src="https://github.com/user-attachments/assets/436f5f96-9362-4caf-aadf-277bb5577195" />

- <img width="737" height="905" alt="image" src="https://github.com/user-attachments/assets/1ace4fa1-6ec6-4b21-92ad-194c36138265" />


## Limitations

- The chatbot depends on the information available in its custom FAQ dataset.
- Keyword-based retrieval may fail to identify relevant information when users use unusual wording, spelling mistakes, or unfamiliar terms.
- Gemini may generate inaccurate or incomplete responses despite the FAQ context.
- The chatbot cannot guarantee that a recycling facility accepts a particular material.
- The current chatbot interface accepts text questions and does not perform CNN-based image classification.
- Real-time recycling facility information and geolocation services are not included in the current chatbot implementation.
- The application requires an internet connection and a valid Gemini API key.
- Conversation history is not permanently stored in a database. Any session-based memory depends on the current implementation and session lifetime.

## GenAI use

**Google Gemini API**
- Generates natural-language responses to users' recycling questions.
- Uses the retrieved FAQ information as context when answering questions.

**ChatGPT**
- Assisted with Java JSP and Servlet development.
- Helped with debugging, code integration, and API configuration.
- Assisted with prompt design, testing procedures, and project documentation.

GenAI tools were used as development assistance. The project code, dataset integration, and application behaviour were reviewed and tested by the team.
