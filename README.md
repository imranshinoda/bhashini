# Bhashini Language Translation Service

A Spring Boot-based REST API application integrated with the **BHASHINI (National Language Translation Mission)** ecosystem to provide multilingual translation capabilities. The application enables users to translate text, text files, and Excel documents between supported Indian languages through a unified REST API.

The solution leverages BHASHINI's AI-powered language technology infrastructure to facilitate seamless multilingual communication and promote digital inclusion.

## 🚀 Key Features

- **Text Translation:** Translate text between supported source and target languages.
- **Text File Translation:** Upload `.txt` files and receive translated text files.
- **Excel Translation:** Upload Excel `.xls` and `.xlsx` files and receive translated workbooks.
- **BHASHINI Integration:** Integrates with the Government of India's BHASHINI language technology ecosystem.
- **RESTful APIs:** Exposes simple REST endpoints for application and system integration.
- **Input Validation:** Validates language parameters and uploaded file formats before processing.
- **Performance Monitoring:** Captures request processing time and translation activity through application logs.
- **Error Handling:** Provides structured error responses for unexpected application exceptions.

## 🏗️ Architecture Overview

The application follows a layered Spring Boot architecture, separating REST API handling, business logic, external BHASHINI integration, and validation.

```text
              Client / Consumer Application
                         |
                         |
                  REST API Layer
                  BhashiniController
                         |
             +-----------+-----------+
             |           |           |
          Text       Text File     Excel
       Translation  Translation  Translation
             |           |           |
             +-----------+-----------+
                         |
                  ValidationUtils
                         |
                         |
               BhashiniTranslateService
                         |
                         |
                BHASHINI Integration
                         |
              BHASHINI Language APIs
                         |
                         |
               Translated Response
                         |
             +-----------+-----------+
             |           |           |
          Text       Text File     Excel
         Response    Download     Download
```

### Technology Stack

| Component | Technology |
|---|---|
| Backend Framework | Spring Boot |
| Programming Language | Java 17 |
| API Architecture | REST |
| External Integration | BHASHINI APIs |
| Request Handling | Spring Web |
| File Upload | MultipartFile |
| File Response | FileSystemResource |
| Logging | SLF4J / Logback |
| Build Tool | Maven |

## 🌐 BHASHINI Integration

The application integrates with the **BHASHINI platform**, an initiative under the Government of India's National Language Translation Mission (NLTM), to enable AI-powered language translation.

BHASHINI provides access to language technology services through its API ecosystem, enabling applications to leverage AI-based language models for Indian language processing.

### Integration Workflow

1. The client submits a translation request with the source language, target language, and input content.
2. The application validates the request parameters and input file, where applicable.
3. The translation service processes the input and interacts with the BHASHINI ecosystem.
4. BHASHINI processes the translation request and returns the translated content.
5. The application prepares the translated output and returns it to the client.

### Supported Translation Operations

- Text-to-text translation.
- Text file translation.
- Excel document translation.

*Actual language availability depends on the language pairs and translation services enabled in BHASHINI.*

## 📡 REST API Documentation

Base URL:

```text
http://localhost:8080/bhasini
```

### 1. Text Translation

**Endpoint**

```http
POST /bhasini/translate/text
```

**Content-Type:** `application/json`

**Request Body**

```json
{
  "text": "Welcome to the digital banking experience.",
  "sourceLang": "en",
  "targetLang": "hi"
}
```

**Sample cURL**

```bash
curl -X POST http://localhost:8080/bhasini/translate/text \
-H "Content-Type: application/json" \
-d '{
  "text": "Welcome to the digital banking experience.",
  "sourceLang": "en",
  "targetLang": "hi"
}'
```

**Response:** Translated text as a plain string.

### 2. Text File Translation

**Endpoint**

```http
POST /bhasini/translate/textfile
```

**Content-Type:** `multipart/form-data`

**Request Parameters**

| Parameter | Type | Description |
|---|---|---|
| file | File | Input `.txt` file |
| sourceLang | String | Source language code |
| targetLang | String | Target language code |

**Sample cURL**

```bash
curl -X POST http://localhost:8080/bhasini/translate/textfile \
-F "file=@input.txt" \
-F "sourceLang=en" \
-F "targetLang=hi" \
-o translated.txt
```

**Response:** Translated text file as a downloadable attachment.

### 3. Excel File Translation

**Endpoint**

```http
POST /bhasini/translate/excelfile
```

**Content-Type:** `multipart/form-data`

**Request Parameters**

| Parameter | Type | Description |
|---|---|---|
| file | File | Input `.xls` or `.xlsx` file |
| sourceLang | String | Source language code |
| targetLang | String | Target language code |

**Sample cURL**

```bash
curl -X POST http://localhost:8080/bhasini/translate/excelfile \
-F "file=@input.xlsx" \
-F "sourceLang=en" \
-F "targetLang=hi" \
-o translated.xlsx
```

**Response:** Translated Excel workbook as a downloadable attachment.

## ⚙️ Installation & Setup

### Prerequisites

- Java 17 or later.
- Maven 3.8+ (or use the included Maven wrapper).
- BHASHINI API access and valid integration credentials.
- Internet/network connectivity to the configured BHASHINI services.

### 1. Clone the Repository

```bash
git clone https://github.com/imranshinoda/bhashini.git
```

```bash
cd bhashini
```

### 2. Configure Application Properties

Update the application configuration with the required BHASHINI integration credentials and service settings.

Example (`application.properties`):

```properties
server.port=8080

# BHASHINI Integration
# Configure these using your actual service credentials
bhashini.api.base-url=${BHASHINI_API_BASE_URL}
bhashini.api.key=${BHASHINI_API_KEY}
```

*Note: Configuration property names should match the actual properties used by the integration service.*

Set the corresponding environment variables before starting the application. Never commit API keys or credentials to GitHub.

### 3. Build the Application

Using Maven:

```bash
mvn clean install
```

Or using the Maven wrapper:

```bash
./mvnw clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

Alternatively:

```bash
java -jar target/*.jar
```

The application will be available at:

```text
http://localhost:8080
```

## 📁 Project Structure

```text
bhashini/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/language/translation/
│   │   │       ├── controller/
│   │   │       │   └── BhashiniController.java
│   │   │       │
│   │   │       ├── DTO/
│   │   │       │   └── UserRequest.java
│   │   │       │
│   │   │       ├── service/
│   │   │       │   └── BhashiniTranslateService.java
│   │   │       │
│   │   │       └── util/
│   │   │           └── ValidationUtils.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 🛡️ Validation & Exception Handling

The application incorporates request validation and centralized exception handling.

- Validates source and target language parameters.
- Validates uploaded text and Excel file formats.
- Handles missing or invalid translation input.
- Captures unexpected exceptions and returns HTTP 500 responses.
- Maintains application logs for request tracking and performance monitoring.

## 📊 API Summary

| Operation | HTTP Method | Endpoint | Response |
|---|---|---|---|
| Text Translation | POST | `/bhasini/translate/text` | String |
| Text File Translation | POST | `/bhasini/translate/textfile` | File |
| Excel Translation | POST | `/bhasini/translate/excelfile` | File |

## 🇮🇳 About BHASHINI

**BHASHINI (Bhasha Interface for India)** is the Government of India's initiative to build a National Language Translation Mission ecosystem, enabling digital services and applications to be accessible in multiple Indian languages.

Official Website: https://bhashini.gov.in/

## 👨‍💻 Author

**Imran Ahmed Barbhuiya**

Backend Developer | Java | Spring Boot | Microservices | API Integrations

GitHub: https://github.com/imranshinoda

---

*Built with Java, Spring Boot, and India's BHASHINI language technology ecosystem.*