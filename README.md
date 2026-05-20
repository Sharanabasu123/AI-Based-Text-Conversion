# Smart Content Converter

A web-based application for converting textual content into PDF documents, PowerPoint presentations, and video explanation scripts.

## Technology Stack

- **Backend**: Java Servlets, JSP
- **Build Tool**: Maven
- **Application Server**: Apache Tomcat 9+
- **Database**: MySQL 8+
- **PDF Generation**: OpenPDF (free fork of iText)
- **PowerPoint Generation**: Apache POI
- **JSON Handling**: Gson

## Features

- User registration and login with session-based authentication
- Convert text to professional PDF documents
- Generate PowerPoint presentations from text
- Create video explanation scripts (English and Kannada)
- Dashboard with conversion analytics and history tracking
- Download generated files
- Feedback system

## Prerequisites

1. **Java Development Kit (JDK) 8 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Set JAVA_HOME environment variable

2. **Apache Maven 3.6+**
   - Download from: https://maven.apache.org/download.cgi
   - Add Maven bin directory to PATH

3. **Apache Tomcat 9+**
   - Download from: https://tomcat.apache.org/download-90.cgi
   - Extract to a local directory

4. **MySQL 8+**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Install and start MySQL service
   - Default credentials: root/root123 (can be changed in DBConnection.java)

## Database Setup

1. Start MySQL service
2. The application will automatically create the database and tables on first run
3. Database configuration is in `src/main/java/com/smartconverter/util/DBConnection.java`
   - Default database name: `smart_converter`
   - Default username: `root`
   - Default password: `root123`

## Building the Application

1. Navigate to the project directory:
   ```bash
   cd c:\Users\HP\OneDrive\Attachments\Desktop\AJ
   ```

2. Clean and build the project with Maven:
   ```bash
   mvn clean install
   ```

3. The WAR file will be created at: `target/SmartContentConverter.war`

## Deployment

### Option 1: Deploy to Tomcat

1. Copy the WAR file to Tomcat webapps directory:
   ```bash
   copy target\SmartContentConverter.war C:\path\to\tomcat\webapps\
   ```

2. Start Tomcat:
   ```bash
   C:\path\to\tomcat\bin\startup.bat
   ```

3. Access the application at:
   ```
   http://localhost:8080/SmartContentConverter/
   ```

### Option 2: Deploy using Maven Tomcat Plugin

1. Add the following to `pom.xml` (if not already present):
   ```xml
   <plugin>
       <groupId>org.apache.tomcat.maven</groupId>
       <artifactId>tomcat7-maven-plugin</artifactId>
       <version>2.2</version>
       <configuration>
           <path>/SmartContentConverter</path>
           <port>8080</port>
       </configuration>
   </plugin>
   ```

2. Deploy using Maven:
   ```bash
   mvn tomcat7:deploy
   ```

## Usage

1. **Register**: Create a new account on the registration page
2. **Login**: Use your email and password to log in
3. **Dashboard**: View your conversion statistics and history
4. **Convert Content**:
   - Enter your text content
   - Select conversion type (PDF, PPT, or Video Script)
   - For video scripts, select language (English or Kannada)
   - Click "Convert"
5. **Download**: Download the generated file from the result page or from history

## Project Structure

```
AJ/
├── pom.xml                          # Maven configuration
├── schema.sql                       # Database schema (for reference)
├── src/
│   └── main/
│       ├── java/
│       │   └── com/smartconverter/
│       │       ├── model/           # Data models
│       │       ├── service/         # AI service
│       │       ├── servlet/         # HTTP servlets
│       │       └── util/            # Utility classes
│       └── webapp/
│           ├── WEB-INF/
│           │   └── web.xml          # Web application configuration
│           ├── css/                 # Stylesheets
│           ├── js/                  # JavaScript files
│           ├── about.jsp
│           ├── dashboard.jsp
│           ├── feedback.jsp
│           ├── index.jsp
│           ├── login.jsp
│           ├── profile.jsp
│           ├── register.jsp
│           └── result.jsp
```

## Configuration

### Database Configuration

Edit `src/main/java/com/smartconverter/util/DBConnection.java` to change database credentials:

```java
private static final String USER = "root";
private static final String PASSWORD = "your_password";
```

### AI Service Configuration (Optional)

The application includes an optional AI service integration. To use it:

1. Set environment variables:
   ```
   SMARTCONVERTER_API_URL=https://your-ai-api-endpoint
   SMARTCONVERTER_API_KEY=your-api-key
   ```

2. The application will use the AI API if configured, otherwise it falls back to built-in content processing.

## Troubleshooting

### Database Connection Issues

- Ensure MySQL service is running
- Verify credentials in DBConnection.java
- Check if MySQL is listening on port 3306

### Build Errors

- Ensure JDK 8+ is installed and JAVA_HOME is set
- Ensure Maven is installed and in PATH
- Run `mvn clean` before `mvn install`

### Deployment Issues

- Ensure Tomcat is running
- Check Tomcat logs in `logs/catalina.out`
- Verify WAR file is in webapps directory
- Ensure port 8080 is not blocked by firewall

## License

This project is for educational purposes.

## Support

For issues or questions, please refer to the code documentation or contact the development team.
