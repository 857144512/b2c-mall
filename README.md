# 🛍 B2C Mall

Full-stack e-commerce platform built with Spring Boot and Vue 3.

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.5-blue)](https://vuejs.org)
[![Java](https://img.shields.io/badge/Java-24-orange)](https://openjdk.org/projects/jdk/24/)

## Features

**Customer**
- Browse products across 6 categories with 15 sub-categories
- Search & filter by keyword, category, and brand
- Shopping cart with quantity management
- Order placement with shipping info + pay/confirm/cancel flow
- User registration & login (JWT)
- Personal profile management
- Product favorites / wishlist
- Browse history tracking
- Coupon center (claim & use)
- Product reviews & ratings
- Member points & loyalty levels

**Admin**
- Dashboard with revenue, order, and user stats + category distribution chart
- Product CRUD with image upload
- Brand management (add / edit / delete)
- Category management (parent & sub-categories)
- Order management with status filtering & shipping
- User management (enable / disable accounts)
- Banner carousel management
- Coupon management
- Return/refund approval

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.5.16, Java 24, Maven |
| Frontend | Vue 3, TypeScript, Element Plus, Vite |
| Database | PostgreSQL 17 |
| Cache | Redis |
| Security | Spring Security + JWT (HS384) |
| ORM | MyBatis-Plus 3.5.16 |
| State | Pinia |

## Project Structure

```
shopping mall/
├── backend/                    # Spring Boot
│   ├── src/main/java/com/b2cmall/
│   │   ├── controller/        # REST API
│   │   ├── service/           # Business logic
│   │   ├── mapper/            # MyBatis-Plus
│   │   ├── entity/            # Database entities
│   │   ├── dto/               # Request DTOs
│   │   ├── vo/                # Response VOs
│   │   ├── config/            # Spring config
│   │   ├── security/          # JWT + Security
│   │   └── common/            # Shared utils
│   └── src/main/resources/
│       ├── application.yml
│       └── db/schema.sql
└── frontend/                   # Vue 3 + Vite
    └── src/
        ├── views/             # Page components
        │   └── admin/         # Admin panel
        ├── components/        # Shared components
        ├── router/            # Vue Router
        ├── stores/            # Pinia stores
        ├── api/               # Axios API layer
        ├── types/             # TypeScript types
        └── utils/             # Helpers
```

## Quick Start

### Prerequisites

- Java 24
- Maven 3.9+
- Node.js 24+
- PostgreSQL 17
- Redis

```bash
# Start PostgreSQL & Redis (Homebrew)
brew services start postgresql@17
brew services start redis

# Create database
psql -U $(whoami) -d postgres -c "CREATE DATABASE mall_db;"
psql -U $(whoami) -d postgres -c "CREATE USER admin WITH PASSWORD '123456';"
psql -U $(whoami) -d postgres -c "GRANT ALL PRIVILEGES ON DATABASE mall_db TO admin;"

# Import schema & seed data
psql -U admin -d mall_db -f backend/src/main/resources/db/schema.sql
```

### Backend

```bash
cd backend
mvn spring-boot:run
# Runs on http://localhost:8080/api
```

### Frontend

```bash
cd frontend
npm install
npm run dev
# Runs on http://localhost:5174
```

Open **http://localhost:5174** in your browser.

## Default Accounts

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| User | Register via UI | - |

## API Endpoints

### Public
| Method | Path | Description |
|---|---|---|
| POST | `/user/login` | User login |
| POST | `/user/register` | User registration |
| GET | `/product/list` | Product list (paginated) |
| GET | `/product/{id}` | Product detail |
| GET | `/category/tree` | Category tree |
| GET | `/brand/list` | Brand list |
| GET | `/content/banners` | Homepage banners |
| GET | `/review/product/{id}` | Product reviews |

### Authenticated
| Method | Path | Description |
|---|---|---|
| GET | `/user/current` | Current user info |
| PUT | `/profile` | Update profile |
| POST | `/order/create` | Place order |
| GET | `/order/list` | My orders (with status filter) |
| POST | `/order/{id}/pay` | Pay order |
| POST | `/order/{id}/cancel` | Cancel order |
| POST | `/order/{id}/confirm` | Confirm receipt |
| GET | `/favorite/list` | My favorites |
| POST | `/favorite/toggle` | Toggle favorite |
| GET | `/coupon/available` | Available coupons |
| POST | `/coupon/claim/{id}` | Claim coupon |
| GET | `/coupon/my` | My coupons |
| POST | `/review` | Write review |
| POST | `/return` | Apply return |
| GET | `/return/my` | My return requests |

### Admin (requires ROLE_ADMIN)
| Method | Path | Description |
|---|---|---|
| GET | `/admin/stats` | Dashboard statistics |
| GET | `/admin/orders` | All orders (with status filter) |
| POST | `/admin/orders/{id}/ship` | Ship order |
| GET/POST/PUT/DELETE | `/admin/products` | Product CRUD |
| POST | `/admin/upload` | Upload product image |
| GET/POST/PUT/DELETE | `/admin/brands` | Brand CRUD |
| GET/POST/PUT/DELETE | `/admin/categories` | Category CRUD |
| GET/POST/DELETE | `/content/admin/banners` | Banner management |
| GET | `/admin/users` | User list |
| PUT | `/admin/users/{id}/status` | Toggle user status |
| GET/PUT | `/return/admin` | Return request management |

## Design System

Custom design tokens based on CSS variables:
- **Primary**: orange gradient `#FF6B35 → #F7931E`
- **Dark**: deep navy `#1A1A2E → #2D2D3F`
- **Typography**: PingFang SC + Inter, DIN Alternate for prices
- **Spacing**: 8px grid system
- **Animations**: page transitions, card stagger, micro-interactions

## License

MIT
