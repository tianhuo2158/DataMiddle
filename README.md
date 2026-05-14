# Supply Chain Data Platform

A full-stack supply chain management system built with Spring Boot 3 + Vue 3 + WeChat Mini Program.

## Project Structure

```
DataMiddle/
├── platform-system/        # Backend (Spring Boot 3 + MyBatis-Plus)
├── platform-frontend/      # Web frontend (Vue 3 + Element Plus)
└── platform-miniapp/       # WeChat Mini Program
```

## Tech Stack

**Backend**
- Java 17 + Spring Boot 3.x
- MyBatis-Plus 3.x
- MySQL 8.0 + Apache Doris (OLAP)
- Redis (cache & distributed lock)
- Druid connection pool
- Knife4j (Swagger UI)
- JWT authentication

**Frontend**
- Vue 3 + Vite
- Element Plus
- ECharts

**Mini Program**
- WeChat Native Mini Program

## Features

- **Inventory Management** - Stock in/out, batch tracking, alert rules
- **Procurement Management** - Purchase orders, receiving, quality inspection
- **Sales & Outbound** - Sales orders, delivery, logistics tracking
- **OMS Integration** - Multi-platform inventory sync (Taobao, JD, Pinduoduo, etc.)
- **Member System** - Points, coupons, membership levels
- **Mall** - Shopping cart, orders, refunds
- **Data Analytics** - Sales forecast, budget drilldown (Apache Doris)
- **WeChat Mini Program** - Mobile storefront

## Quick Start

### Prerequisites

- JDK 17+
- MySQL 8.0+
- Redis 6+
- Node.js 18+
- Maven 3.8+

### Backend Setup

1. Create database:
```sql
CREATE DATABASE hy_dt CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Run schema SQL files in order:
```
platform-system/src/main/resources/sql/
```

3. Configure environment variables (or edit `application.yml`):
```bash
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=your_jwt_secret_min_32_chars
export WECHAT_APPID=your_wechat_appid
export WECHAT_SECRET=your_wechat_secret
```

4. Start the backend:
```bash
cd platform-system
mvn spring-boot:run
```

API docs available at: http://localhost:8080/api/doc.html

### Frontend Setup

```bash
cd platform-frontend
npm install
npm run dev
```

### Mini Program Setup

1. Open `platform-miniapp` in WeChat DevTools
2. Set your AppID in `project.config.json`
3. Configure API base URL in `utils/request.js`

## Configuration

All sensitive configuration uses environment variables. See:
`platform-system/src/main/resources/application.yml.example`

Key variables:

| Variable | Description |
|----------|-------------|
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | JWT signing key (32+ chars) |
| `WECHAT_APPID` | WeChat Mini Program AppID |
| `WECHAT_SECRET` | WeChat Mini Program AppSecret |
| `REDIS_HOST` | Redis host (default: localhost) |

## License

MIT
