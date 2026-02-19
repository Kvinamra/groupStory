# GroupStory - Collaborative Storytelling Platform

A democratic storytelling web application where users contribute one-line story continuations, the community votes via upvotes, and authors append winning entries to build collaborative narratives.

**🚀 Zero Setup Required**: Uses H2 in-memory database - just run and start building stories!

## Features

- **Collaborative Storytelling**: Users start stories with opening lines, others contribute continuations
- **Democratic Voting**: Community upvotes decide which continuation gets added to the story
- **Real-time Updates**: WebSocket-powered live vote counts and new submissions
- **Hybrid Authentication**: 5 anonymous comments per session, then login required
- **Dynamic Time Windows**: Story authors control when rounds close
- **Content Moderation**: Flag/report system with admin dashboard
- **User Profiles**: Track contributions, winning lines, and created stories

## Tech Stack

- **Backend**: Spring Boot 3.2.2 (Java 17+)
- **Frontend**: Thymeleaf templates + Bootstrap 5
- **Database**: PostgreSQL
- **Caching**: Redis
- **Real-time**: Spring WebSocket with STOMP
- **Build Tool**: Gradle
- **Migration**: Flyway

## Prerequisites

- Java 17 or higher
- Nothing else! (H2 database runs in-memory, Redis and PostgreSQL optional)

## Quick Start

**Quick Start (H2 Only - No External Dependencies Required)**:
```bash
# Just run the application - H2 database runs in-memory
gradlew.bat bootRun   # Windows
./gradlew bootRun     # Linux/Mac
```

### 1. Clone the repository

```bash
cd groupStory
```

### 2. Start Redis (optional, for caching)

**Note**: Redis is optional for development. The application works without it, but caching features will be disabled.

```bash
# Using Docker
docker run -d -p 6379:6379 redis:latest

# Or skip Redis - app will run without caching
```

### 3. Run the application

```bash
# Using Gradle wrapper (Windows)
gradlew.bat bootRun

# Using Gradle wrapper (Linux/Mac)
./gradlew bootRun

# Or build and run JAR
./gradlew build
java -jar build/libs/groupStory-0.0.1-SNAPSHOT.jar
```

### 4. Access the application

Open your browser to: http://localhost:8080

**H2 Console**: Access at http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:groupstory`
- Username: `sa`
- Password: (leave empty)

## Project Structure

```
groupStory/
├── src/
│   ├── main/
│   │   ├── java/com/groupstory/
│   │   │   ├── config/           # Configuration classes
│   │   │   ├── controller/       # REST & MVC controllers
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── model/            # JPA entities
│   │   │   ├── repository/       # Spring Data repositories
│   │   │   ├── security/         # Security filters & services
│   │   │   ├── service/          # Business logic services
│   │   │   └── GroupStoryApplication.java
│   │   │
│   │   └── resources/
│   │       ├── db/migration/     # Flyway SQL migrations
│   │       ├── static/           # CSS, JS, images
│   │       ├── templates/        # Thymeleaf HTML templates
│   │       └── application.yml   # Configuration
│   │
│   └── test/                     # Unit & integration tests
│
├── build.gradle                  # Gradle build configuration
├── docker-compose.yml            # Docker services setup
├── Dockerfile                    # Application containerization
└── README.md
```

## Key Features Explained

### Anonymous Users
- Visitors can submit up to 5 comments without logging in
- Random usernames generated (e.g., "WanderingDreamer_1234")
- After 5 comments, prompted to register
- Session-based tracking

### Story Lifecycle
1. Author creates story with opening line
2. Sets time window (30 min - 48 hours)
3. Users submit continuation comments
4. Community upvotes best continuations
5. Author closes round (or auto-closes on expiry)
6. Highest voted comment appends to story
7. Process repeats until story marked complete

### Real-time Updates
- Vote counts update instantly via WebSocket
- New comments broadcast to all viewers
- Countdown timer for round expiration
- Uses STOMP protocol over SockJS

### Content Moderation
- Users can report offensive content
- Admin dashboard for reviewing reports
- Soft-delete mechanism preserves data integrity
- Future: Automated profanity filtering

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Homepage with story feed |
| GET | `/stories/{id}` | View story details |
| POST | `/stories/create` | Create new story |
| POST | `/stories/{id}/close-round` | Close round & select winner |
| POST | `/stories/{storyId}/comments` | Submit continuation |
| POST | `/comments/{id}/vote` | Upvote a comment |
| POST | `/reports` | Report content |
| GET | `/users/{username}` | User profile |
| GET | `/admin/reports` | Admin dashboard |

## Migrating to PostgreSQL (Production)

When ready for production, migrate from H2 to PostgreSQL:

1. **Update build.gradle**: Uncomment PostgreSQL dependency
   ```gradle
   runtimeOnly 'org.postgresql:postgresql'
   ```

2. **Install PostgreSQL**:
   ```bash
   # Create database
   psql -U postgres
   CREATE DATABASE groupstory;
   ```

3. **Update application-prod.yml**:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/groupstory
       username: postgres
       password: your_password
     jpa:
       hibernate:
         ddl-auto: validate
       properties:
         hibernate:
           dialect: org.hibernate.dialect.PostgreSQLDialect
     flyway:
       enabled: true
   ```

4. **Enable Flyway migrations**: Set `spring.flyway.enabled=true`

## Environment Variables (Production)

```bash
DATABASE_URL=jdbc:postgresql://host:5432/dbname
DATABASE_USERNAME=user
DATABASE_PASSWORD=pass
REDIS_HOST=redis-host
REDIS_PORT=6379
REDIS_PASSWORD=redis-pass
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
```

## Docker Deployment

```bash
# Build and run with Docker Compose
docker-compose up -d

# Or build manually
docker build -t groupstory .
docker run -p 8080:8080 \
  -e DATABASE_URL=... \
  -e REDIS_HOST=... \
  groupstory
```

## Testing

```bash
# Run all tests
./gradlew test

# Run with coverage
./gradlew test jacocoTestReport
```

## Future Enhancements

- **Branching Stories**: Multiple continuation paths (choose-your-own-adventure style)
- **Story Categories**: Genre tags and filtering
- **Advanced Search**: Full-text search with Elasticsearch
- **Gamification**: Badges, achievements, karma system
- **Social Features**: Follow users, share stories
- **AI Moderation**: Automated content filtering
- **Mobile App**: Native iOS/Android apps

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

## License

This project is licensed under the MIT License.

## Contact

For questions or support, please open an issue on GitHub.

---

**Happy Collaborative Storytelling! 📖✨**
