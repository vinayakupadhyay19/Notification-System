# 🚀 Event-Driven Notification System — Spring Boot + Kafka

Microservices-based notification platform with full **Java LLD Design Patterns** implementation.

---

## 🧠 Architecture

```
User Service (port 8080)
     │
     │  Feign Client (Proxy Pattern — sync HTTP)
     ▼
Notification Service (port 8081)
     │  Builder → Factory → Strategy → Persist (PENDING) → Kafka Publish
     │  Observer Pattern notifies audit/metrics on success
     ▼
Kafka Topics
  ├── email-topic          (3 partitions)
  └── email-topic.DLT      (Dead Letter Topic)
     │
     ▼
Email Service (port 8082)
     │  Strategy Pattern selects SMTP sender
     │  DeliveryStatusHandler updates DB: PENDING → SENT / FAILED / DLQ
     ▼
MySQL Databases
  ├── user_db
  ├── notification_db
  └── email_db
```

---

## 🎨 LLD Design Patterns Used

| Pattern | Where | Purpose |
|---|---|---|
| **Builder** | `NotificationEventBuilder` | Constructs `NotificationEvent` from request cleanly |
| **Factory** | `NotificationChannelFactory` | Resolves correct `Strategy` by `NotificationType` |
| **Strategy** | `EmailChannelStrategy`, `SmsChannelStrategy`, `SmtpEmailSenderStrategy` | Interchangeable algorithms per channel |
| **Observer** | `AuditLogObserver`, `MetricsObserver` | Side-effects after Kafka publish, zero coupling |
| **Proxy / Facade** | `NotificationFeignClient` | Hides HTTP transport behind a clean interface |
| **Template Method** | `DeliveryStatusHandler` | Skeleton for markSent/markFailed/markDlq lifecycle |
| **Singleton** | Spring `@Configuration` beans | KafkaTemplate, MailSender shared app-wide |
| **Enum State Machine** | `NotificationStatus` | PENDING → SENT / FAILED → DLQ lifecycle |
| **Chain of Responsibility** | `GlobalExceptionHandler` | Centralized HTTP error translation |
| **Dependency Inversion** | All service interfaces | Controllers/consumers depend on abstractions |
| **Constants Class** | `KafkaTopicConstants` | Single source of truth for topic names |

---

## 📂 Project Structure

```
notification-system/
├── pom.xml                          # Parent POM (multi-module)
├── docker-compose.yml
├── init-db.sql
├── .env
│
├── common-lib/                      # Shared across all services
│   └── src/main/java/com/common/
│       ├── dto/NotificationEvent.java
│       ├── enums/NotificationType.java
│       ├── enums/NotificationStatus.java
│       └── constants/KafkaTopicConstants.java
│
├── user-service/                    # Port 8080
│   └── src/main/java/com/userservice/
│       ├── controller/UserController.java
│       ├── service/UserService.java (interface)
│       ├── service/UserServiceImpl.java
│       ├── client/NotificationFeignClient.java  ← Proxy Pattern
│       ├── model/User.java
│       ├── repository/UserRepository.java
│       ├── dto/CreateUserRequest.java
│       ├── dto/NotificationRequest.java
│       └── config/GlobalExceptionHandler.java
│
├── notification-service/            # Port 8081
│   └── src/main/java/com/notificationservice/
│       ├── controller/NotificationController.java
│       ├── service/NotificationService.java (interface)
│       ├── service/NotificationServiceImpl.java   ← Orchestrator
│       ├── builder/NotificationEventBuilder.java  ← Builder Pattern
│       ├── factory/NotificationChannelFactory.java ← Factory Pattern
│       ├── strategy/NotificationChannelStrategy.java (interface)
│       ├── strategy/EmailChannelStrategy.java     ← Strategy
│       ├── strategy/SmsChannelStrategy.java       ← Strategy
│       ├── observer/NotificationObserver.java (interface)
│       ├── observer/AuditLogObserver.java         ← Observer
│       ├── observer/MetricsObserver.java          ← Observer
│       ├── kafka/NotificationKafkaProducer.java   ← Subject (Observer)
│       ├── model/Notification.java
│       ├── repository/NotificationRepository.java
│       ├── dto/NotificationRequest.java
│       └── config/
│           ├── KafkaProducerConfig.java           ← Singleton
│           ├── KafkaTopicConfig.java
│           └── GlobalExceptionHandler.java        ← Chain of Responsibility
│
└── email-service/                   # Port 8082
    └── src/main/java/com/emailservice/
        ├── consumer/EmailKafkaConsumer.java  ← @RetryableTopic + DLT listener
        ├── service/EmailService.java (interface)
        ├── service/EmailServiceImpl.java
        ├── strategy/EmailSenderStrategy.java (interface)
        ├── strategy/SmtpEmailSenderStrategy.java  ← Strategy
        ├── strategy/EmailSendException.java
        ├── handler/DeliveryStatusHandler.java     ← Template Method
        ├── controller/EmailDeliveryController.java
        ├── model/EmailDeliveryLog.java
        ├── repository/EmailDeliveryLogRepository.java
        └── config/
            ├── KafkaConsumerConfig.java   ← Retry + DLQ wiring
            └── GlobalExceptionHandler.java
```

---

## ⚙️ Setup & Run

### 1. Start Infrastructure

```bash
docker-compose up -d
```

### 2. Create Kafka Topics

```bash
# notification topic
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
  --create --topic notification-topic \
  --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

# email topic (3 partitions = 3 consumer threads)
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
  --create --topic email-topic \
  --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1

# Dead Letter Topics
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
  --create --topic email-topic.DLT \
  --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

### 3. Configure `.env`

Edit `.env` with your MySQL credentials and Gmail App Password.

### 4. Build & Run Services

```bash
# Build all modules
mvn clean install -DskipTests

# Run each service (separate terminals)
cd user-service        && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd email-service       && mvn spring-boot:run
```

---

## 📡 API Reference

### User Service — POST /api/users
```json
{
  "name": "Vinayak Upadhyay",
  "email": "vinni@example.com",
  "phoneNumber": "+911234567890"
}
```
Creates user → auto-triggers welcome email notification via Feign Client.

---

### Notification Service — POST /api/notifications
```json
{
  "userId": 1,
  "email": "vinni@example.com",
  "subject": "Order Confirmed",
  "message": "Your order #1234 has been confirmed!",
  "type": "EMAIL"
}
```
Persists PENDING → publishes to Kafka → email-service delivers.

---

### Email Service — GET /api/email-logs
Returns all delivery logs.

```
GET /api/email-logs/user/{userId}    — logs for a user
GET /api/email-logs/status/SENT      — filter by status
GET /api/email-logs/event/{eventId}  — single event trace
```

---

## 🔄 Notification Lifecycle

```
POST /notifications
        │
        ▼
  [Builder] Build NotificationEvent (eventId=UUID, status=PENDING)
        │
        ▼
  [Factory] Resolve EmailChannelStrategy
        │
        ▼
  [Strategy] validate() + prepare() event
        │
        ▼
  DB: status = PENDING
        │
        ▼
  Kafka: publish to email-topic
        │
        ├── Success → [Observer] AuditLog + Metrics notified
        │
        ▼
  Email Service consumes event
        │
        ├── SMTP send OK  → DB: status = SENT
        ├── SMTP fail     → Retry (2s, 4s, 8s backoff)
        │       └── After 3 retries → email-topic.DLT
        └── DLT consumer  → DB: status = DLQ
```

---

## 🛡️ Fault Tolerance

- **@RetryableTopic**: 4 attempts with exponential back-off (2s → 4s → 8s)
- **DeadLetterPublishingRecoverer**: Failed messages routed to `email-topic.DLT`
- **DLT Consumer**: Separate listener logs terminal failures as `DLQ` status
- **Idempotent Producer**: `enable.idempotence=true` — no duplicate publishes
- **At-least-once delivery**: `acks=all` on producer side

---

## 🔐 Gmail App Password Setup

1. Enable 2FA on your Google account
2. Go to [myaccount.google.com/apppasswords](https://myaccount.google.com/apppasswords)
3. Create an "App Password" for "Mail"
4. Set `EMAIL_USERNAME` and `EMAIL_PASSWORD` in `.env`

---

## 👨‍💻 Author

**Vinayak Upadhyay (Vinni)**
