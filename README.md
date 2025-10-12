# Telegram Bot (Feedback analyzer)

A Java-based Telegram bot that that receives employee feedback,evaluates it (by OpenAI), saves it to the database, and also duplicates it in Google Docs.

## ✨ Features
- Collects feedback from employees via Telegram.

- Analyzes sentiment, criticality, and provides recommendations using OpenAI.

- Stores feedback in a database for record-keeping.

- Automatically saves feedback in Google Docs for easy sharing and documentation.

- Handles different user states (new user, awaiting branch, awaiting feedback).

## 🚀 Technologies
- Java 17+

- Spring Boot

- Telegram Bots API

- OpenAI API (for feedback analysis)

- Google Docs API

- Database: PostgreSQL / any relational DB

- Other tools: Maven, Dotenv for configuration

## 📦 Installation
1. Clone the repository:
`https://github.com/StoneBlood-bit/telegram-java-bot`
2. Set up `.env` file with required environment variables:
````
TELEGRAM_BOT_API_KEY=your_telegram_bot_token
OPEN_AI_KEY=your_openai_api_key
````
3. Add `credentials.json` from Google Cloud for OAuth2 access to Google Docs API in `src/main/resources`.
4. Build and run the application:
````
mvn clean install
mvn spring-boot:run
````
