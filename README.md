# AI Chatbot (JavaBot)

> Developed as part of the **CodeAlpha Java Programming Internship** (Task 3)

## 📌 Description
JavaBot is a Java-based chatbot that answers frequently asked questions. It uses an NLP pipeline (lower-casing, tokenisation, stop-word removal and light stemming) and is "trained" on a FAQ knowledge base using TF-IDF vectors and cosine similarity to find the best matching question. It also includes rule-based features such as remembering your name and telling the time and date. It has a Swing GUI for real-time chat and a console mode.

## ✨ Features
- NLP preprocessing: tokenisation, stop-word removal, stemming
- Machine-learning-style intent matching with TF-IDF + cosine similarity (confidence threshold 0.30)
- Answers FAQs on courses, fees, admission, refunds, payment methods, certificates, timings, contact and location
- Rule-based answers: remembers the user's name ("my name is ..."), current time and date
- Friendly fallback message when the question is not understood
- Swing GUI with Send button and Enter key support, plus a small typing delay for a real-time feel
- Console mode, and automatic fallback to console if no display is available

## 🛠️ Technologies Used
- Java (JDK 8 or above)
- Java Swing (GUI)
- Regular expressions, Collections (`HashMap`, `HashSet`, `List`)
- NLP techniques: tokenisation, stop-word filtering, stemming, TF-IDF, cosine similarity

## ▶️ How to Run
```bash
git clone https://github.com/bhavanibhashitha/CodeAlpha_ArtificialIntelligenceChatbot.git
cd CodeAlpha_ArtificialIntelligenceChatbot
javac AIChatbot.java

# GUI mode
java AIChatbot

# Console mode
java AIChatbot --console
```

## 💬 Example Questions to Try
- "Hello"
- "My name is Ravi"
- "What courses do you offer?"
- "How much does it cost?"
- "What is your refund policy?"
- "What time is it?"
- "Bye"

## 🙏 Acknowledgement
Thanks to **CodeAlpha** for the internship opportunity.
