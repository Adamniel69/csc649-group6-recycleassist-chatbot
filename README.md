
# RecycleAssist – Recycling Assistant Chatbot

## 1. Project Overview

RecycleAssist is a domain-specific chatbot developed to provide information about waste classification and recycling. It helps users understand different types of waste, learn how to prepare recyclable materials, and understand how to find nearby recycling facilities.

This project is based on the FYP titled **"AI-Based Mobile Application for Waste Classification and Recycling Facility Location Using CNN and Geolocation."**

The chatbot uses Google's Gemini API to generate responses based on a custom recycling FAQ dataset.

## 2. Project Domain

The domain of this project is waste management and recycling.

The chatbot focuses on six waste categories:

1. Plastic
2. Paper
3. Cardboard
4. Glass
5. Metal
6. Organic waste

It also covers recycling practices, waste preparation, GPS, geolocation, recycling facilities, and general waste management information.

## 3. Team Members

| Name | GitHub Username | Role |
|---|---|---|
| Member 1 | Adam | Project Leader / Backend |
| Member 2 | Raja | Dataset Development |
| Member 3 | Arif | Frontend Development |
| Member 4 | Nurman | Testing and Documentation |

Replace the sample details with your actual group members and their assigned roles.

## 4. Technologies Used

| Component | Technology |
|---|---|
| Programming Language | Java |
| Frontend | JSP, HTML, CSS, JavaScript |
| Backend | Java Servlet |
| AI Model | Google Gemini API |
| Dataset | CSV |
| Web Server | Apache Tomcat |
| Version Control | Git and GitHub |

## 5. Dataset Description

The chatbot uses a custom CSV dataset named `recycling_faq.csv`.

The dataset contains 41 question-and-answer pairs related to waste classification and recycling.

The questions cover:
- General waste classification
- Plastic waste
- Paper and cardboard waste
- Glass waste
- Metal waste
- Organic waste
- Recycling practices
- Recycling facility information
- GPS and geolocation
- CNN-based waste classification

The dataset was manually prepared using general recycling knowledge and the defined scope of the project.

## 6. Model Details

This project uses Google's Gemini API to generate chatbot responses.

The Gemini model receives the user's question together with relevant information retrieved from the custom recycling FAQ dataset.

The dataset provides reference information to help the chatbot answer questions related to waste classification and recycling.

The chatbot does not directly perform image classification. Image classification using a Convolutional Neural Network (CNN) is part of the proposed mobile application in the FYP.

## 7. System Architecture

The chatbot follows a simple user-request and response process.

1. The user enters a question through the chatbot interface.
2. The backend receives the question.
3. The system searches the recycling FAQ dataset for relevant information.
4. The retrieved information is provided to the Gemini API as context.
5. Gemini generates a response.
6. The response is displayed on the chatbot interface.

## 8. How to Run the Project

### Requirements

- Java Development Kit (JDK) 17 or later
- Apache Tomcat 10 or later
- Internet connection
- Google Gemini API key

### Setup Instructions

1. Clone this repository:

   ```bash
   git clone https://github.com/YOUR-USERNAME/csc649-groupXX-recycleassist.git
   ```

2. Open the project in your Java IDE.

3. Configure the project to use Apache Tomcat.

4. Obtain a Gemini API key from Google AI Studio:

   https://aistudio.google.com/

5. Set the `GEMINI_API_KEY` environment variable with your API key.

6. Configure the application to access the `data/recycling_faq.csv` dataset.

7. Run the application using Apache Tomcat.

8. Open the chatbot page in your browser.

## 9. Limitations

- The chatbot focuses only on waste classification and recycling-related questions.
- The quality of responses depends on the information provided by the dataset and Gemini API.
- Recycling rules may differ between facilities and locations.
- The chatbot does not guarantee that a particular recycling facility accepts a specific material.
- The chatbot does not classify uploaded waste images.
- An internet connection is required to communicate with the Gemini API.

## 10. Generative AI Usage

Generative AI was used to assist with project planning, code development, dataset preparation, and documentation.

Google Gemini API is integrated into the chatbot to generate responses to user questions.

All generated content and code are reviewed and tested by the project team before being included in the final submission.
