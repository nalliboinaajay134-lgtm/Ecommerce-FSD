# E-Commerce Web Application (Java Servlets)

A lightweight, full-featured E-Commerce web application built **purely using Java Servlets (Java classes)** without any JSP files, using **minimal, clean CSS** embedded directly in the Java HTML generator.

---

## 🚀 Key Highlights & Requirements Met

- **100% Java Servlets (Classes)**: All web pages, forms, and responses are rendered dynamically through Java Servlets (`HttpServlet`). **No JSP files are used.**
- **No Heavy CSS**: Minimal, fast, responsive CSS (~1.5 KB) embedded directly within [`HtmlBuilder.java`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/util/HtmlBuilder.java). No bulky external libraries (Bootstrap, Tailwind, etc.).
- **Dynamic Context Path Resolution**: All URL routing, form actions, and redirects use `request.getContextPath()`, making the app portable across any servlet container or root path (`/` or `/ecommerce`).
- **Complete E-Commerce Flow**:
  - 🏠 **Home Page**: Featured products grid and category navigation
  - 🔍 **Product Catalog & Search**: Full search and category filtering
  - 📄 **Product Details**: Detailed specifications, stock status, and quantity picker
  - 🛒 **Shopping Cart**: Add, update quantity, remove items, live total calculation
  - 🔐 **Authentication**: User registration, login with session persistence, and logout
  - 💳 **Checkout**: Order summary review and shipping address form
  - ✅ **Order Confirmation**: Order confirmation screen with unique order IDs
  - 📦 **Order History**: "My Orders" list showing items, status, dates, and amounts

---

## 📁 Project Architecture & File Structure

```text
ecommerce/
├── pom.xml                                           # Maven build configuration
├── build.bat                                         # Windows Batch 1-click build script
├── build.ps1                                         # PowerShell build script
├── schema.sql                                        # MySQL database creation & seed script
├── README.md                                         # Project documentation
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── ecommerce/
│       │           ├── data/
│       │           │   ├── DBUtil.java               # Central MySQL connection settings (URL, user, password)
│       │           │   └── DataStore.java            # Data layer (MySQL JDBC + in-memory fallback)
│       │           ├── model/
│       │           │   ├── CartItem.java             # Shopping cart item model
│       │           │   ├── Order.java                # Customer order model
│       │           │   ├── Product.java              # Product model
│       │           │   └── User.java                 # User account model
│       │           ├── servlet/
│       │           │   ├── CartServlet.java          # Handles cart operations (/cart)
│       │           │   ├── CheckoutServlet.java      # Handles checkout flow (/checkout)
│       │           │   ├── HomeServlet.java          # Landing page (/, /home)
│       │           │   ├── LoginServlet.java         # User login (/login)
│       │           │   ├── LogoutServlet.java        # Session invalidation (/logout)
│       │           │   ├── OrderServlet.java         # Orders & confirmation (/orders, /order-confirmation)
│       │           │   ├── ProductDetailServlet.java # Single item view (/product)
│       │           │   ├── ProductListServlet.java   # Catalog & search (/products)
│       │           │   └── RegisterServlet.java      # User registration (/register)
│       │           └── util/
│       │               └── HtmlBuilder.java          # HTML generator & lightweight CSS
│       └── webapp/
│           └── WEB-INF/
│               └── web.xml                           # Web application deployment descriptor
└── target/
    └── ecommerce.war                                 # Packaged WAR ready for deployment
```

---

## 🌐 Application URL Endpoints

| URL Pattern | Servlet Class | Description |
|:---|:---|:---|
| `/` or `/home` | [`HomeServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/HomeServlet.java) | Home landing page with banner, featured items, and categories |
| `/products` | [`ProductListServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/ProductListServlet.java) | Searchable catalog with category filter pills |
| `/product?id={id}` | [`ProductDetailServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/ProductDetailServlet.java) | Product view with description, stock, and add-to-cart |
| `/cart` | [`CartServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/CartServlet.java) | Shopping cart: quantity update, item deletion, total calculation |
| `/checkout` | [`CheckoutServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/CheckoutServlet.java) | Secure checkout (requires login), shipping input, order placement |
| `/order-confirmation` | [`OrderServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/OrderServlet.java) | Order success receipt showing order ID |
| `/orders` | [`OrderServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/OrderServlet.java) | User's order history with order statuses and line items |
| `/login` | [`LoginServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/LoginServlet.java) | User authentication form with redirect memory |
| `/register` | [`RegisterServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/RegisterServlet.java) | Account registration |
| `/logout` | [`LogoutServlet`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/servlet/LogoutServlet.java) | Invalidate session and redirect to home |

---

## 👤 Pre-Configured Demo Account

You can register a new account on the `/register` page, or log in immediately using the pre-seeded account:
- **Username:** `john`
- **Password:** `password123`
*(This demo account already has a sample completed order in `My Orders` for instant testing).*

---

## 🗄️ SQL Database Configuration (MySQL)

All database connection settings are located in a single file:
👉 **[`src/main/java/com/ecommerce/data/DBUtil.java`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/src/main/java/com/ecommerce/data/DBUtil.java)**

```java
private static final String DB_URL      = "jdbc:mysql://localhost:3306/ecommerce_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
private static final String DB_USER     = "root";
private static final String DB_PASSWORD = "root"; // <-- Change to your MySQL password
```

### Steps to set up MySQL:
1. Open **MySQL Workbench** or command line and run the included [`schema.sql`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/schema.sql) file:
   ```cmd
   mysql -u root -p < schema.sql
   ```
2. Enter your MySQL password in `DBUtil.java`.
3. If the database is not configured or offline, the app **automatically and safely falls back to in-memory mode** without errors.

---

## 🛠️ How to Run & See Output

### ⚡ Method 1: Instant 1-Click Run (No Tomcat Setup Required!)
You don't need to install or configure Apache Tomcat. A built-in JDK development server is included:
- **Double-click:** [`run.bat`](file:///c:/Users/gowth/OneDrive/Desktop/ecommerce/run.bat) (or run `.\run.ps1` in PowerShell)
- **Or via Command Prompt:**
  ```cmd
  run.bat
  ```
- **What happens:**
  1. It automatically compiles all Java classes.
  2. Starts the web server on `http://localhost:8081/ecommerce/home`.
  3. **Automatically launches your web browser** directly to the application!

---

### 📦 Method 2: Building the WAR
To compile and build `target/ecommerce.war`:
- **PowerShell:** `.\build.ps1`
- **Command Prompt:** `build.bat`
- **Or Maven:** `mvn clean package`

---

### 🚢 Method 3: Deploying to Apache Tomcat (Production / Server)

1. Download and extract **Apache Tomcat** (Version 9.x or 10.x with Tomcat migration tool / 9.x native `javax.servlet`).
2. Copy `target/ecommerce.war` into your Tomcat `webapps/` folder:
   ```cmd
   copy target\ecommerce.war <TOMCAT_DIR>\webapps\
   ```
3. Start Tomcat:
   ```cmd
   <TOMCAT_DIR>\bin\startup.bat
   ```
4. Open your browser and navigate to:
   ```
   http://localhost:8081/ecommerce/
   ```

