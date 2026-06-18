# SaaSFlow: Multi-Tenant SaaS Task &amp; Workflow Engine

SaaSFlow is an enterprise-grade, microservices-based B2B task and workflow management engine built with **Java Spring Boot**. It implements strict data boundaries between corporate tenants, role-based access controls (RBAC), customizable state transitions, and asynchronous auditing.

The project features a sleek, responsive Single Page Application (SPA) dashboard styled with modern glassmorphism that interfaces with the backend microservices.

---

## 🏗️ Architecture Overview

The system consists of three independent microservices communicating synchronously via REST HTTP APIs:

```mermaid
graph TD
    Client[Browser / Frontend SPA Dashboard]
    
    subgraph "Spring Boot Microservices"
        UTS[User Tenant Service :8081]
        TWS[Task Workflow Service :8082]
        NAS[Notification Audit Service :8083]
    end
    
    subgraph "Persistent H2 Engines"
        DB1[(saas_user_tenant)]
        DB2[(saas_task_workflow)]
        DB3[(saas_notification_audit)]
    end
    
    Client -->|1. Authenticate / Admin Profile| UTS
    Client -->|3. Kanban / Transitions| TWS
    TWS -->|2. Validate JWT Tokens| UTS
    TWS -->|4. Post Logs & Audits| NAS
    
    UTS --> DB1
    TWS --> DB2
    NAS --> DB3
```

1. **User Tenant Service (Port 8081):** Manages registrations for company tenants, user profiles, handles JWT creation, and validates requests from downstream services.
2. **Task Workflow Service (Port 8082):** Manages workflows and tasks. Enforces multi-tenancy constraints via a custom `ThreadLocal` context.
3. **Notification Audit Service (Port 8083):** Captures audit histories and simulated user notifications dispatched by the workflow service.

---

## 🛠️ Technology Stack

*   **Backend:** Java 23 (target compatible with JDK 17+), Spring Boot 3.3.4 (Web, JPA, Validation)
*   **Security:** Spring Security Crypto (BCrypt password hashing), JSON Web Tokens (JJWT 0.12.5)
*   **Database:** H2 Database Engine (Local file-based persistent storage, zero install)
*   **Frontend UI:** Vanilla HTML5, CSS3 (Glassmorphism layout, Flexbox/Grid), JavaScript ES6 (Asynchronous Fetch, LocalStorage)

---

## 📂 Project Structure

```
saas-workflow-engine/
├── pom.xml                                   # Parent POM
├── requests.http                             # REST Integration test suite
├── user-tenant-service/                      # Port 8081 (Authentications & Tenants)
│   └── src/main/resources/static/            # Frontend Web Dashboard (HTML/CSS/JS)
├── task-workflow-service/                    # Port 8082 (Task Kanban Board)
└── notification-audit-service/               # Port 8083 (Audit Trails & Alerts)
```

---

## 🚀 Getting Started (How to Run)

### 1. Prerequisites
You need **Java 17 or newer** installed (Java 23 is recommended and fully supported).

### 2. Compilation and Packaging
Open a terminal in the root project folder `C:\Users\ankus\Desktop\New folder (8)` and compile the modules:
```powershell
.\maven\bin\mvn.cmd clean package -DskipTests
```
*(This command builds executable JAR files in each module's `target/` directory and packages the static frontend assets).*

### 3. Startup the Services
Open three separate terminal tabs in your workspace directory and run the following commands:

*   **Terminal 1: Start User Tenant Service**
    ```powershell
    java -jar user-tenant-service/target/user-tenant-service-1.0.0-SNAPSHOT.jar
    ```
*   **Terminal 2: Start Notification Audit Service**
    ```powershell
    java -jar notification-audit-service/target/notification-audit-service-1.0.0-SNAPSHOT.jar
    ```
*   **Terminal 3: Start Task Workflow Service**
    ```powershell
    java -jar task-workflow-service/target/task-workflow-service-1.0.0-SNAPSHOT.jar
    ```

---

## 🧪 Verification & Testing Flow

### Option A: Testing in Google Chrome (Recommended)
Open Google Chrome and navigate to:
👉 **`http://localhost:8081`**

This will load the interactive dashboard. You can perform the following verification workflow:
1.  **Register a Tenant (Admin Mode):** Select the "New Tenant" tab, check "Register as Admin", fill in your company details (e.g. `ACME Corp`, domain `acme.com`), and register.
2.  **Register a Teammate (User Mode):** Sign out, go to "New Tenant" ➔ "Register with User Email", type in the new Tenant ID (e.g., `1`), set their role as `MEMBER`, and register them.
3.  **Define a Custom Workflow:** Log in as the Admin user, navigate to "Workflows" tab, and add a custom workflow (e.g., Name: `Dev Flow`, States: `DRAFT, IN_PROGRESS, REVIEW, DEPLOYED`).
4.  **Create and Assign Tasks:** Go back to the "Tasks Board" tab, click "+ Create Task", fill in the title/details, and assign it to your teammate's email.
5.  **Transition Task Status:** Choose states from the task card dropdown. Watch tasks dynamically jump across the Kanban columns.
6.  **Audit Ledger Review:** Switch to the "Audit Logs" or "Notification Logs" tab to inspect the real-time, immutable business audit records created by your actions.

### Option B: Command Line Verification (cURL)
You can also test the endpoints line-by-line using the [`requests.http`](file:///C:/Users/ankus/Desktop/New%20folder%20(8)/requests.http) file or by running terminal queries:
```bash
# Get all active tenants
curl http://localhost:8081/api/tenants
```

---

## 🔒 Multi-Tenant Security & Context Isolation
Downstream services ensure tenant-level data security using thread-safe, local storage interceptors:
*   When a request arrives, the `TenantInterceptor` parses the `Bearer` token and queries the `UserTenantClient` validation endpoint.
*   Once validated, the `tenantId`, user `email`, and `role` are loaded into a `ThreadLocal` `TenantContext`.
*   All JPA repositories use queries filtered by `findByTenantId(tenantId)` to guarantee that no user can access data from another tenant.
*   Upon request completion, `afterCompletion()` clears the context to prevent thread reuse memory leaks.
