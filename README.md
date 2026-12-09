
# PubStock

## Project Overview

PubStock is a web-based stock management application designed
for pubs and bars.

The project was inspired by my experience working in a pub,
where managing stock deliveries, removals and waste is an
important part of daily operations.

The application provides a centralised system for managing
products, monitoring stock levels and recording stock movements.

## Main Features

### Product Management

- Add, view, update and delete products
- Organise products by category
- Monitor low stock levels
- Archive and restore products
- Protect products with existing movement history from deletion

### Stock Movement Management

- Record stock deliveries
- Record stock removals
- Record wasted stock
- Automatically update product quantities
- Prevent movements that would result in negative stock
- Maintain a history of stock movements

### User Management

- Create individual staff accounts
- Activate and deactivate staff accounts
- Reset staff passwords
- Prevent unauthorised access to administrative features
- Expire existing sessions after account deactivation
  or password reset

## Technologies Used

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- Thymeleaf
- PostgreSQL
- HTML and CSS
- Maven
- JUnit 5
- Mockito
- Git and GitHub

## Application Architecture

The application follows the Model-View-Controller (MVC)
architecture with separate service and repository layers.

- Model: Represents application entities and database tables
- View: Displays the user interface using Thymeleaf
- Controller: Handles HTTP requests and user interactions
- Service: Contains business logic and validation rules
- Repository: Handles database operations using Spring Data JPA

This structure separates responsibilities and makes the
application easier to maintain and test.

## Database

The application uses PostgreSQL to store persistent data.

The main database tables are:

- products
- stock_movements
- users

Each stock movement is associated with a product through
a many-to-one relationship.

Archived products remain in the database to preserve
their movement history.

## Authentication and Authorisation

The application provides two user roles.

| Feature | Manager | Staff |
|---|---|---|
| View dashboard | Yes | Yes |
| View stock movements | Yes | Yes |
| Register stock movements | Yes | Yes |
| Manage products | Yes | No |
| Archive and restore products | Yes | No |
| Manage user accounts | Yes | No |

Passwords are hashed using BCrypt before being stored
in the database.

Spring Security provides authentication, role-based access
control, CSRF protection and session management.

## Installation and Setup

### Requirements

- Java 21
- PostgreSQL
- Maven or the included Maven Wrapper

### Database Setup

Create a PostgreSQL database named `pubstock` and a database
user named `pubstock_user`.

The database user must have permission to connect to the
database and create tables in the public schema.

Hibernate creates and updates the required tables when
the application starts.

### Environment Variables

Configure the following environment variables before
running the application.

| Variable | Description |
|---|---|
| DB_PASSWORD | PostgreSQL user password |
| MANAGER_PASSWORD | Initial manager account password |
| STAFF_PASSWORD | Optional initial staff account password |
| DB_URL | Optional database connection URL |
| DB_USERNAME | Optional database username |
| PORT | Optional application port |

The default database connection is:

    jdbc:postgresql://localhost:5432/pubstock

The initial accounts are created automatically if they
do not already exist and their passwords are provided.

Existing account passwords are not overwritten when
the application restarts.

### Running the Application

Run the PubstockApplication class using IntelliJ IDEA
or execute the following command:

    ./mvnw spring-boot:run

On Windows:

    mvnw.cmd spring-boot:run

Open the application in a web browser:

    http://localhost:8080

## Testing

The application includes 23 automated tests using
JUnit and Mockito.

| Test Class | Number of Tests |
|---|---:|
| ProductServiceTest | 6 |
| StockMovementServiceTest | 6 |
| UserServiceTest | 10 |
| PubstockApplicationTests | 1 |
| Total | 23 |

The tests cover product management, stock validation,
account creation, username validation, password resets,
account deactivation and session expiration.

Manual testing was also performed to verify authentication,
role-based permissions and user interface functionality.

To execute the automated tests:

    ./mvnw test

The application context test requires a configured
PostgreSQL database connection.

## Error Handling and Logging

The application provides user-friendly feedback for
successful and unsuccessful operations.

Logging is used to record important application events
and support debugging without exposing user passwords.

## Future Improvements

Possible future improvements include:

- Stock movement reports
- Supplier management
- User activity auditing
- Email notifications for low stock
- Cloud deployment

## Conclusion

PubStock demonstrates the development of a database-driven
web application using Java and Spring Boot.

The project combines practical stock management requirements
with software development concepts such as MVC architecture,
database relationships, authentication, validation,
session management and automated testing.

## Academic Project

Developed as part of the Advanced Web Development module
at Dublin Business School.
