# ============================
# README.md
# ============================

# Simple E-Commerce Web App (Java + MySQL)

A beginner-friendly e-commerce web application built using **Core Java (HttpServer)** and **MySQL**.  
Features include user registration, login, product listing, cart, and checkout.

---

## 🚀 Features
- User Registration & Login  
- Product Catalog  
- Add to Cart  
- View Cart & Total Price  
- Checkout (creates order & reduces stock)

---

## 🛠️ Tech Stack
- Java (JDK 8+)  
- MySQL  
- JDBC (MySQL Connector/J)  
- Java built-in `HttpServer`

---

## 📦 How to Run

### 1️⃣ Compile the project:
```
mkdir out
javac -d out -cp "libs/*" src/*.java
```

### 2️⃣ Start the server:
```
java -cp "out;libs/*" MainServer
```

Server runs on:  
👉 http://localhost:8080

---

## 🗄️ Database Setup (MySQL)

Run the following in MySQL Workbench:

```sql
CREATE DATABASE IF NOT EXISTS ecommerce_demo;
USE ecommerce_demo;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE,
  password VARCHAR(255)
);

CREATE TABLE products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100),
  description TEXT,
  price DOUBLE,
  stock INT
);

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT,
  total DOUBLE,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT,
  product_id INT,
  qty INT,
  price DOUBLE,
  FOREIGN KEY (order_id) REFERENCES orders(id),
  FOREIGN KEY (product_id) REFERENCES products(id)
);
```

Add sample products:
```sql
INSERT INTO products (name, description, price, stock) VALUES
('USB Cable', '1m cable', 199, 20),
('Wireless Mouse', 'Ergonomic mouse', 599, 10),
('Laptop Stand', 'Aluminum stand', 1299, 5);
```

---

## ⚙️ Configure Database Credentials

In `src/Database.java`, update:

```java
private static final String USER = "root";
private static final String PASS = "YOUR_MYSQL_PASSWORD";
```

---

## 📌 Notes
- Passwords stored in plain text (only for learning).  
- Sessions stored in memory.  
- Not for production use — this is a learning project.

---

## 👤 Author
**Your Name**  
GitHub: https://github.com/YOUR_USERNAME



# ============================
# .gitignore
# ============================

# Compiled output
out/
*.class

# Logs
*.log

# IDE files
.vscode/
.idea/

# OS files
.DS_Store
Thumbs.db

# Local libraries
libs/



# ============================
# LICENSE (MIT License)
# ============================

MIT License

Copyright (c) 2025 **YOUR NAME**

Permission is hereby granted, free of charge, to any person obtaining a copy  
of this software and associated documentation files (the \"Software\"), to deal  
in the Software without restriction, including without limitation the rights  
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell  
copies of the Software, and to permit persons to whom the Software is  
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all  
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR  
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,  
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE  
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER  
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,  
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE  
SOFTWARE.



# ============================
# RESUME PROJECT DESCRIPTION
# ============================

**E-Commerce Web Application — Java & MySQL**

Built a full backend-focused e-commerce web application using core Java (`HttpServer`) and MySQL.  
Implemented user registration/login, product catalog, cart management, and order checkout with transactional updates.  
Designed and created the full database schema (users, products, orders, order_items), integrated JDBC for data operations, and structured modular handler-based architecture.  
Used Git/GitHub for version control and documented the project with full setup instructions.

