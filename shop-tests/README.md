# Shop Tests – Lab 06: Testing in Java Web Applications

**Course:** Software Engineering  
**Project:** Shop Tests  
**Topic:** JUnit 6, Mockito and Spring Boot Testing  
**Student Group:** Group 4
**Institution:** Institute of Technology of Cambodia (ITC)

---

## 1. Project Overview

This project is a small Shop REST API application developed with Spring Boot 4.1.1.

The main objective of this lab is to learn and practise different testing techniques in Java web applications using JUnit 6, Mockito, Spring Boot Test, and Testcontainers.

The project includes unit tests, parameterized tests, Mockito tests, Spring test-slice tests, and integration tests.

### Technologies Used

| Technology | Version / Purpose |
|---|---|
| Java JDK | 25 |
| Spring Boot | 4.1.1 |
| Maven | 3.9+ |
| JUnit | 6.1.3 |
| Mockito | 5.23.0 |
| AssertJ | Testing assertions |
| H2 Database | In-memory testing |
| PostgreSQL | Integration testing |
| Testcontainers | PostgreSQL container testing |
| JaCoCo | Code coverage |
| GitHub Actions | Continuous Integration |
| Playwright | End-to-end testing |

## 2. Requirements

Before running the project, make sure the following tools are installed:

- JDK 25
- Git
- Docker Desktop (required for PostgreSQL Testcontainers tests)
- Maven Wrapper (included in the project)

Check your Java installation:

```bash
java -version
```

Check Git:

```bash
git --version
```

Check Docker:

```bash
docker version
```

## 3. Project Structure

```text
shop-tests/
├── .github/
│   └── workflows/
│       └── ci.yml
├── src/
│   ├── main/
│   │   ├── java/edu/itc/shop/
│   │   │   ├── domain/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── web/
│   │   │   ├── security/
│   │   │   └── util/
│   │   └── resources/
│   └── test/
│       ├── java/edu/itc/shop/
│       │   ├── domain/
│       │   ├── service/
│       │   ├── repository/
│       │   ├── web/
│       │   ├── security/
│       │   └── testing/
│       └── resources/
│           ├── application-test.yml
│           └── fixtures/
│               ├── tax-rates.csv
│               └── products.sql
├── mvnw
├── mvnw.cmd
├── pom.xml
├── NOTES.md
└── README.md
```

## 4. Running the Application

First, clone the repository:

```bash
git clone <your-repository-url>
cd shop-tests
```

Build the project:

**Windows PowerShell:**

```powershell
.\mvnw.cmd clean verify
```

**Linux/macOS:**

```bash
./mvnw clean verify
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

The application uses an in-memory H2 database in the development profile.

Three demo products are available:

| SKU | Product |
|---|---|
| KB-01 | Mechanical Keyboard |
| MS-01 | Mouse |
| CB-01 | Coffee Beans |

## 5. REST API Endpoints

The application provides the following REST API endpoints:

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/products` | Get all products | USER |
| GET | `/api/products?q=key` | Search products | USER |
| GET | `/api/products/{id}` | Get product by ID | USER |
| POST | `/api/products` | Create a product | ADMIN |
| PATCH | `/api/products/{id}/stock?delta=-2` | Update product stock | ADMIN |
| GET | `/products/{sku}` | View product HTML page | Public |

### Authentication

The API uses JWT authentication.

A valid JWT token must be included in the request header:

```http
Authorization: Bearer YOUR_TOKEN
```

There are two demo roles:

- `ROLE_USER`: Can view and search products.
- `ROLE_ADMIN`: Can view, create, and update products.

## 6. Testing Implementation

This lab contains five main testing tasks.

### Task 1: Unit Testing with JUnit 6

Test the Money and PricingService classes.

Testing techniques:

- `@Test`
- `@Nested`
- `@BeforeAll`
- `@BeforeEach`
- `@AfterEach`
- `@DisplayName`
- `assertAll()`
- `assertThrows()`
- AssertJ assertions

### Task 2: Parameterized and Repeated Tests

Test tax rates, discounts, product validation, order statuses, and ID generation.

Testing techniques:

- `@ParameterizedTest`
- `@CsvSource`
- `@CsvFileSource`
- `@MethodSource`
- `@EnumSource`
- `@NullAndEmptySource`
- `@ValueSource`
- `@RepeatedTest`

The IdGenerator test checks the format and uniqueness of 200 generated order IDs.

### Task 3: Mockito Unit Testing

Test ProductService independently by mocking its dependencies.

Testing techniques:

- `@Mock`
- `@Captor`
- `@Spy`
- `MockitoExtension`
- `ArgumentCaptor`
- `InOrder`
- `thenReturn()`
- `thenAnswer()`
- `thenThrow()`
- `verify()`
- `verifyNoInteractions()`

ProductBuilder and Products are used to create reusable test objects.

### Task 4: Spring Boot Test Slices

Test individual Spring application layers.

**Controller testing:**

- `@WebMvcTest`
- `MockMvcTester`
- `@MockitoBean`
- HTTP status validation
- Authentication and authorization
- Problem detail responses

**Repository testing:**

- `@DataJpaTest`
- `TestEntityManager`
- `@Sql`
- Derived query testing
- Unique constraint validation

**Security testing:**

- JWT authentication
- Invalid or expired token
- User authorization
- HTTP 401 and 403 responses

### Task 5: Integration Testing, Coverage and CI

Test the application with real application components.

Testing techniques:

- `@SpringBootTest`
- `TestRestTemplate`
- Random HTTP port
- Testcontainers
- PostgreSQL
- `@ServiceConnection`
- `@RestClientTest`
- `MockRestServiceServer`

JaCoCo is configured to enforce a minimum of **80% line coverage**.

GitHub Actions automatically runs the test suite when code is pushed or a pull request is created.

## 7. Running Tests

Run all unit and Spring slice tests:

```powershell
.\mvnw.cmd test
```

Run one specific test class:

```powershell
.\mvnw.cmd test -Dtest=MoneyTest
```

Run parameterized tests:

```powershell
.\mvnw.cmd test "-Dtest=*ParamTest,IdGeneratorTest"
```

Run the complete verification process, including integration tests and the coverage gate:

```powershell
.\mvnw.cmd verify
```

**Note:** Docker must be running for the PostgreSQL Testcontainers integration test. When Docker is unavailable, the PostgreSQL integration test is configured to be skipped.

## 8. End-to-End Testing

The challenge includes a Playwright end-to-end test.

The purpose of E2E testing is to verify the complete user workflow through the application interface.

After implementing the Playwright test, document the installation and execution commands here.

Example command structure:

```bash
npm install
npx playwright install
npx playwright test
```

The exact commands and test configuration should match the Playwright setup in the project.

## 9. Code Coverage

JaCoCo measures the percentage of executed Java source code during testing.

The minimum required line coverage is:

```text
80%
```

After running:

```powershell
.\mvnw.cmd verify
```

Open the coverage report:

```text
target/site/jacoco/index.html
```

The report provides information about:

- Instruction coverage
- Branch coverage
- Line coverage
- Method coverage
- Class coverage

## 10. Continuous Integration (GitHub Actions)

The project uses GitHub Actions to automatically build and test the application.

Workflow file:

```text
.github/workflows/ci.yml
```

The CI workflow runs when:

- Code is pushed to the configured branches.
- A pull request is created.

The workflow performs the following steps:

1. Checks out the repository.
2. Sets up JDK 25.
3. Runs Maven verification.
4. Executes unit and integration tests.
5. Checks the JaCoCo coverage requirement.
6. Uploads test and coverage reports as artifacts.

CI workflow:

[View GitHub Actions](https://github.com/ThyRathanak/se-gic-group4/actions/workflows/ci.yml)

## 11. Expected Results

After completing the lab, the expected result is:

- All unit tests pass.
- All parameterized and repeated tests pass.
- Mockito service tests pass.
- Spring controller, repository, and security tests pass.
- Integration tests pass when Docker is available.
- PostgreSQL tests are skipped when Docker is unavailable.
- JaCoCo achieves at least 80% line coverage.
- GitHub Actions completes successfully.

## 12. Conclusion

Through this lab, I practised different testing techniques used in Java web application development.

I learned how to write unit tests using JUnit 6, isolate service dependencies using Mockito, test Spring MVC controllers and JPA repositories, verify JWT security, and perform integration testing using Testcontainers.

I also learned how to measure code coverage with JaCoCo and automate the testing process using GitHub Actions.

These testing techniques help improve application quality, detect bugs early, and make software easier to maintain and develop.

---

**Project:** Shop Tests – Lab 06  
**Course:** Software Engineering  
**Institution:** Institute of Technology of Cambodia