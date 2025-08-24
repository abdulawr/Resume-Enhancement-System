# Resume Enhancer
A Spring Boot web application that uses DeepSeek AI to enhance resumes by analyzing job descriptions and optimizing resume content for better ATS (Applicant Tracking System) compatibility and job matching.

## Features
- **AI-Powered Resume Enhancement**: Leverages DeepSeek AI to analyze and improve resume content
- **Job Description Matching**: Tailors resumes to specific job requirements and keywords
- **Multiple File Format Support**: Accepts PDF, DOC, DOCX, and TXT files
- **Professional PDF Generation**: Creates beautifully formatted PDF outputs
- **ATS Optimization**: Ensures resumes pass through Applicant Tracking Systems
- **Test Mode**: Demo functionality without API key for development/testing
- **Drag & Drop Interface**: User-friendly file upload experience
- **Real-time Preview**: Instant preview of enhanced resume content

## Technology Stack
- **Backend**: Java 17, Spring Boot 2.7+
- **Frontend**: HTML5, CSS3, Bootstrap 5, JavaScript
- **Document Processing**: Apache Tika, PDFBox
- **PDF Generation**: iText7
- **AI Integration**: DeepSeek API
- **Build Tool**: Maven

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- DeepSeek API key (optional - test mode available)

## Installation
1. Clone the repository
   ```bash
   git clone https://github.com/yourusername/resume-enhancer.git
   cd resume-enhancer
   ```
2. Configure the application
   Create `application.yml` in `src/main/resources/`:
   ```yaml
   deepseek:
     api:
       url: https://api.deepseek.com/v1/chat/completions
       key: ${DEEPSEEK_API_KEY:sk-your-api-key-here}
       model: deepseek-chat
       test-mode: ${DEEPSEEK_TEST_MODE:false}
       max-tokens: 2000
       temperature: 0.7

   spring:
     servlet:
       multipart:
         max-file-size: 10MB
         max-request-size: 10MB
     thymeleaf:
       cache: false

   server:
     port: 8080

   logging:
     level:
       com.resumeenhancer: INFO
   ```
3. Set environment variables (optional)
   ```bash
   export DEEPSEEK_API_KEY=your-actual-api-key-here
   export DEEPSEEK_TEST_MODE=false
   ```
4. Build the application
   ```bash
   mvn clean compile
   ```
5. Run the application
   ```bash
   mvn spring-boot:run
   ```
6. Access the application
   Open your browser and navigate to `http://localhost:8080`

## Usage
### Basic Usage
1. **Upload Resume**: Drag and drop or select your resume file (PDF, DOC, DOCX, or TXT)
2. **Add Job Description**: Paste the target job description in the text area
3. **Enhance**: Click "Enhance Resume" to process with AI
4. **Review**: Preview the enhanced resume content
5. **Download**: Generate and download the professional PDF

### Test Mode
For development or demonstration without an API key:
```bash
export DEEPSEEK_TEST_MODE=true
mvn spring-boot:run
```
Test mode generates realistic mock data for all resume sections.

## API Endpoints
- `GET /` - Home page
- `GET /upload` - Upload interface
- `GET /config` - Configuration status
- `POST /api/resume/enhance` - Process resume enhancement
- `POST /api/resume/generate-pdf` - Generate PDF from enhanced data
- `GET /api/resume/config-status` - API configuration status

## Configuration
### Environment Variables
| Variable | Description | Default |
|----------|-------------|---------|
| DEEPSEEK_API_KEY | Your DeepSeek API key | sk-your-api-key-here |
| DEEPSEEK_TEST_MODE | Enable test mode (true/false) | false |
| SERVER_PORT | Application port | 8080 |

### Application Properties
Key configuration options in `application.yml`:
- `deepseek.api.url` - DeepSeek API endpoint
- `deepseek.api.model` - AI model to use
- `deepseek.api.max-tokens` - Maximum tokens per request
- `deepseek.api.temperature` - AI creativity level (0.0-1.0)
- `spring.servlet.multipart.max-file-size` - Maximum upload size

## Development
### Project Structure
```
src/
├── main/
│   ├── java/com/resumeenhancer/
│   │   ├── config/           # Configuration classes
│   │   ├── controller/       # Web and API controllers
│   │   ├── dto/             # Data transfer objects
│   │   ├── exception/       # Custom exceptions
│   │   ├── service/         # Business logic
│   │   └── ResumeEnhancerApplication.java
│   └── resources/
│       ├── templates/       # Thymeleaf templates
│       ├── static/         # Static assets
│       └── application.yml
└── test/                   # Unit and integration tests
```

### Building for Production
1. Create production profile
   ```yaml
   # application-prod.yml
   spring:
     thymeleaf:
       cache: true
   logging:
     level:
       com.resumeenhancer: WARN
   ```
2. Build JAR
   ```bash
   mvn clean package -Pprod
   ```
3. Run production build
   ```bash
   java -jar target/resume-enhancer-1.0.0.jar --spring.profiles.active=prod
   ```

### Docker Deployment
1. Create `Dockerfile`
   ```dockerfile
   FROM openjdk:17-jre-slim
   COPY target/resume-enhancer-1.0.0.jar app.jar
   EXPOSE 8080
   ENTRYPOINT ["java", "-jar", "/app.jar"]
   ```
2. Build and run
   ```bash
   mvn clean package
   docker build -t resume-enhancer .
   docker run -p 8080:8080 -e DEEPSEEK_API_KEY=your-key resume-enhancer
   ```

## Security Considerations
- API keys are never logged or exposed in responses
- File uploads are validated for type and size
- Input sanitization prevents injection attacks
- HTTPS recommended for production deployment
- Consider rate limiting for public deployments

## Error Handling
The application includes comprehensive error handling:
- **File Processing Errors**: Invalid formats, corrupted files, size limits
- **API Errors**: Network issues, authentication failures, rate limits
- **Configuration Errors**: Missing API keys, invalid settings
- **Input Validation**: Empty files, malformed job descriptions

## Contributing
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Development Setup
```bash
# Clone your fork
git clone https://github.com/yourusername/resume-enhancer.git

# Create development branch
git checkout -b development

# Install dependencies
mvn clean install

# Run tests
mvn test

# Start in development mode
mvn spring-boot:run -Dspring.profiles.active=dev
```

## Troubleshooting
### Common Issues
- **"API key not configured"**
  - Set `DEEPSEEK_API_KEY` environment variable
  - Or enable test mode with `DEEPSEEK_TEST_MODE=true`
- **File upload fails**
  - Check file size (max 10MB)
  - Ensure supported format (PDF, DOC, DOCX, TXT)
  - Verify file is not corrupted
- **PDF generation fails**
  - Check server logs for iText errors
  - Ensure sufficient disk space
  - Verify enhanced resume data is valid
- **Port already in use**
  - Change port: `--server.port=8081`
  - Or kill process using port 8080

### Logs
Enable debug logging:
```yaml
logging:
  level:
    com.resumeenhancer: DEBUG
    org.springframework.web.client: DEBUG
```

## API Reference
### DeepSeek Integration
The application integrates with DeepSeek's chat completion API:
- **Endpoint**: `https://api.deepseek.com/v1/chat/completions`
- **Model**: `deepseek-chat`
- **Authentication**: Bearer token
- **Rate Limits**: Varies by plan

#### Request Format
```json
{
  "model": "deepseek-chat",
  "messages": [
    {
      "role": "user",
      "content": "Resume enhancement prompt..."
    }
  ],
  "max_tokens": 2000,
  "temperature": 0.7
}
```

## License
This project is licensed under the MIT License - see the LICENSE file for details.

## Support
- Create an issue for bug reports or feature requests
- Check existing issues before creating new ones
- Provide detailed information including logs and configuration

## Acknowledgments
- DeepSeek AI for providing the language model API
- Apache Tika for document parsing capabilities
- iText for PDF generation functionality
- Bootstrap team for the responsive UI framework

**Note**: This application requires a DeepSeek API key for full functionality. Test mode is available for development and demonstration purposes.
