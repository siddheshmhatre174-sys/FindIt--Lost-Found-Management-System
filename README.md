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

## Prerequisites

- Java version compatible with the Maven compiler configuration in `backend/findIt-L&F/pom.xml`.
- Maven (or use the included Maven wrapper).
- Node.js and npm.
- A database supported by the configured Spring datasource.

## Configuration

### Backend

1. Open `backend/findIt-L&F`.
2. Copy `.env.example` to a local environment file or configure the equivalent environment variables in your deployment platform.
3. Set the database URL, username, password, JWT secret, and any other values required by `src/main/resources/application.properties`.
4. Do not commit real credentials, production secrets, or private environment files.

Run locally:

```bash
cd "backend/findIt-L&F"
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

### Frontend

1. Open `frontend`.
2. Copy `.env.example` to `.env` and set `VITE_API_BASE_URL` to the backend API base URL expected by `src/api.js`. Set `VITE_SERVER_BASE_URL` to the backend origin when uploaded images are served from a different host; otherwise it is derived from the API URL.
3. Install dependencies and start the development server.

```bash
cd frontend
npm install
npm run dev
```

Create a production build:

```bash
npm run build
```

The production assets are generated in `frontend/dist`.

## Deployment notes

- Deploy the Spring Boot backend and React static frontend as separate services unless your hosting architecture intentionally serves the frontend through the backend.
- Configure the frontend API base URL for the deployed backend; do not leave a production build pointing to localhost.
- Configure backend CORS to allow the deployed frontend origin.
- Provide persistent storage for uploaded item images and ensure the configured upload directory is writable. The included `uploads` directory contains development/sample assets; production uploads should use persistent storage.
- Configure the production database, JWT secret, and administrator bootstrap credentials through secure environment variables or the hosting provider's secret manager.
- Use HTTPS for both frontend and backend.
- Review the hosting provider's build/start commands and health-check requirements before deployment.

## Security and repository hygiene

- Keep `.env` files, database dumps, logs, build output, IDE metadata, and generated runtime uploads out of version control unless deliberately required.
- Never publish real JWT secrets, database passwords, or administrator credentials.
- Rotate any credentials that may previously have been committed.

## UI refresh

The frontend presentation has been refreshed with a consistent typography scale, clearer form controls, responsive user pages, improved item cards and tables, and a more structured administrator console. Existing routes, API calls, and backend implementation have been retained.

## License

Add the license appropriate for your project before distributing it publicly.
