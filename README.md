# FindIt — Lost & Found Community Platform

FindIt is a full-stack lost-and-found platform that helps people report missing belongings, publish found items, discover possible matches, and submit ownership claims. It includes separate user and administrator experiences.

## Features

### User
- Register and sign in with role-aware navigation.
- View a personal dashboard and report statistics.
- Create lost-item and found-item reports, including optional photos.
- Browse and filter community listings by item, type, category, location, and date.
- View possible item matches and submit ownership claims.
- Track personal reports and claim decisions.

### Administrator
- View platform-level dashboard metrics.
- Manage users and account status.
- Review and manage item reports.
- Review ownership claims and record decisions/remarks.
- Manage item categories.

## Technology

- **Frontend:** React 18, React Router, Vite, Axios, Bootstrap 5
- **Backend:** Java, Spring Boot, Spring Security, JWT, Spring Data JPA, Maven
- **API:** REST

## Repository structure

```text
FindIt-main/
├── backend/
│   └── findIt-L&F/
│       ├── src/main/java/       # Spring Boot application
│       ├── src/main/resources/  # Backend configuration
│       ├── src/test/            # Backend tests
│       ├── pom.xml
│       └── .env.example
├── frontend/
│   ├── src/                    # React application and styles
│   ├── index.html
│   ├── package.json
│   └── .env.example
└── README.md
```

