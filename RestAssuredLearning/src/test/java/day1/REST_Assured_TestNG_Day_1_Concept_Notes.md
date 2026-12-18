# REST Assured + TestNG --- Day 1 Concept Notes

> **Purpose:** A self-contained revision guide for the concepts
> practised while writing GET, POST, PUT and DELETE API tests with REST
> Assured and TestNG. Reopen this later and use it to recall what you
> learned, why it matters and how the code works.

## 1. Learning outcome

Today you practised: - REST Assured's `given()`, `when()` and `then()`
flow. - TestNG's `@Test`, `priority` and `dependsOnMethods`. - Java
static imports. - Creating a JSON request body with `HashMap`. - Setting
`Content-Type`. - Sending GET, POST, PUT and DELETE requests. -
Extracting a value from a JSON response using `jsonPath()`. - Reusing a
generated resource ID in later requests. - Validating status codes and
response fields.

## 2. CRUD and HTTP methods

  CRUD operation   HTTP method   Purpose
  ---------------- ------------- ------------------------------------------
  Create           POST          Submit data to create a resource
  Read             GET           Retrieve resource data
  Update           PUT           Replace/update a resource representation
  Delete           DELETE        Request deletion of a resource

The exact behaviour and expected status codes are defined by the API
contract.

## 3. REST Assured request flow

``` java
given()
    // Prepare the request
.when()
    // Send the HTTP request
.then()
    // Validate the response
```

### `given()` --- prepare the request

Use it for request prerequisites and configuration.

  -----------------------------------------------------------------------
  Method                              Purpose
  ----------------------------------- -----------------------------------
  `contentType("application/json")`   Describes the format of the request
                                      body

  `accept("application/json")`        States the response format the
                                      client can accept

  `header("name", "value")`           Adds a request header

  `headers(...)`                      Adds multiple headers

  `cookie("name", "value")`           Adds a cookie

  `queryParam("page", 2)`             Adds a query parameter

  `pathParam("id", 5)`                Supplies a path parameter

  `body(data)`                        Supplies request payload data

  `auth()`                            Configures authentication
  -----------------------------------------------------------------------

Only configure what the API requires.

### `when()` --- send the request

``` java
.when()
    .get("/users")
```

Common methods are `get()`, `post()`, `put()`, `patch()` and `delete()`.

### `then()` --- validate the response

``` java
.then()
    .statusCode(200)
    .body("page", equalTo(2));
```

Examples:

  ------------------------------------------------------------------------
  Assertion                            Meaning
  ------------------------------------ -----------------------------------
  `statusCode(200)`                    HTTP status must be 200

  `contentType("application/json")`    Response content type must match

  `body("page", equalTo(2))`           Root JSON field `page` must equal 2

  `body("data.size()", equalTo(6))`    `data` array must contain six
                                       entries

  `header("name", equalTo("value"))`   Response header must match
  ------------------------------------------------------------------------

Every assertion in a test method must pass for that test method to pass.

## 4. Static imports

The imports used in this lesson include:

``` java
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
```

A static import allows you to use accessible static methods without
writing the class name each time.

Without the REST Assured static import:

``` java
io.restassured.RestAssured.given();
```

With it:

``` java
given();
```

The Hamcrest static import lets you write:

``` java
equalTo(2);
```

instead of qualifying the matcher with its class name.

Other imports:

  -------------------------------------------------------------------------------------------
  Import                                                  Why it is used
  ------------------------------------------------------- -----------------------------------
  `org.testng.annotations.Test`                           Provides `@Test`

  `java.util.HashMap`                                     Provides the HashMap data structure

  `static io.restassured.matcher.RestAssuredMatchers.*`   Provides certain additional REST
                                                          Assured matchers; it is not used by
                                                          the shown code
  -------------------------------------------------------------------------------------------

Remove unused imports using Eclipse **Source → Organize Imports**.

## 5. TestNG concepts

### `@Test`

``` java
@Test
void getUsers() {
    // test steps
}
```

`@Test` tells TestNG to treat the method as a test method. In the
example, `getUsers()` is one test method, regardless of how many
assertions it contains.

### `priority`

``` java
@Test(priority = 1)
void getUsers() { }
```

Priority influences the order in which TestNG runs methods in the
applicable test run. Lower numeric values run before higher values.
Priority is an ordering aid; it does not express that one method
requires another method to succeed.

### `dependsOnMethods`

``` java
@Test(priority = 3, dependsOnMethods = {"createUser"})
void updateUser() { }
```

This declares that `updateUser()` depends on `createUser()`. If the
required method fails or is skipped, TestNG normally skips the dependent
method.

Use dependencies when one test genuinely needs the output or successful
completion of another. Do not rely only on priority for that
relationship.

## 6. HashMap as request data

``` java
HashMap<String, String> data = new HashMap<>();
data.put("name", "vivek");
data.put("job", "software Engineer");
```

A `HashMap` stores key-value pairs: - Keys: `name`, `job` - Values:
`vivek`, `software Engineer` - `<String, String>` means both keys and
values are strings.

The data represents this JSON structure:

``` json
{
  "name": "vivek",
  "job": "software Engineer"
}
```

When you pass the map to `.body(data)` with a JSON content type and a
compatible JSON serializer available, REST Assured serializes the Java
data structure into JSON.

### `Content-Type` versus `Accept`

``` java
.contentType("application/json")
.accept("application/json")
```

-   `Content-Type` describes the format of the request body being sent.
-   `Accept` describes the response format the client is willing to
    receive.

Use `application/json` (slash), not `application.json` (dot).

### `body()`

``` java
.body(data)
```

This supplies the payload. It does not send the request by itself; the
HTTP method in the `when()` section sends it.

## 7. Extracting an ID from a JSON response

Your create method used:

``` java
id = given()
    .contentType("application/json")
    .body(data)
.when()
    .post("https://reqres.in/api/users")
    .jsonPath()
    .getInt("id");
```

What happens: 1. `post(...)` sends the POST request. 2. The API returns
a response. 3. `jsonPath()` lets you access JSON fields. 4.
`getInt("id")` reads the `id` field as an integer. 5. The returned
integer is assigned to the class variable `id`.

For example, if the response contains `"id": 123`, then `getInt("id")`
returns `123`. This is only an example; use the ID actually returned by
the API.

The class-level variable:

``` java
int id;
```

makes the value available to other methods on the same test class
instance. TestNG's test-instance configuration matters, so understand
how your suite is configured if you later run tests in parallel or use
different instance settings.

**Important improvement:** Validate the POST response status and
expected fields before relying on the extracted ID. Do not let later
tests continue as if creation succeeded when the POST failed.

## 8. Understand each CRUD method

### GET --- Read users

``` java
@Test(priority = 1)
void getUsers() {
    given()
    .when()
        .get("https://reqres.in/api/users?page=2")
    .then()
        .statusCode(200)
        .body("page", equalTo(2))
        .log().all();
}
```

-   Sends GET for page 2.
-   Checks HTTP 200.
-   Checks root JSON field `page` equals 2.
-   Logs the response.

### POST --- Create a user

``` java
@Test(priority = 2)
void createUser() {
    HashMap<String, String> data = new HashMap<>();
    data.put("name", "vivek");
    data.put("job", "software Engineer");

    id = given()
        .contentType("application/json")
        .body(data)
    .when()
        .post("https://reqres.in/api/users")
        .jsonPath()
        .getInt("id");
}
```

-   Builds request data.
-   Sets JSON content type.
-   Supplies the body.
-   Sends POST.
-   Extracts the response `id` and stores it.

Add explicit status and response-body assertions before extracting the
ID in a robust test.

### PUT --- Update a user

``` java
@Test(priority = 3, dependsOnMethods = {"createUser"})
void updateUser() {
    HashMap<String, String> data = new HashMap<>();
    data.put("name", "gudulu");
    data.put("job", "software Engineer");

    given()
        .contentType("application/json")
        .body(data)
    .when()
        .put("https://reqres.in/api/users/" + id)
    .then()
        .statusCode(200)
        .log().all();
}
```

-   Builds updated data.
-   Uses the stored ID in the URL.
-   Sends PUT.
-   Checks HTTP 200.
-   Logs the response.

### DELETE --- Delete a user

``` java
@Test(priority = 4, dependsOnMethods = {"createUser"})
void deleteUser() {
    given()
    .when()
        .delete("https://reqres.in/api/users/" + id)
    .then()
        .statusCode(204);
}
```

-   Uses the ID returned by create.
-   Sends DELETE.
-   Checks HTTP 204.

HTTP 204 means the request was successfully processed and the response
has no content. Do not expect a JSON response body for a typical 204
response.

For a strict create → update → delete sequence, make delete depend on
`updateUser` instead:

``` java
@Test(priority = 4, dependsOnMethods = {"updateUser"})
```

## 9. Assertion, extraction and logging are different

  -----------------------------------------------------------------------
  Code                                Role
  ----------------------------------- -----------------------------------
  `.statusCode(201)`                  Assertion: checks the status

  `.body("id", notNullValue())`       Assertion: checks a JSON field

  `.jsonPath().getInt("id")`          Extraction: reads a JSON field into
                                      Java

  `.log().all()`                      Logging: prints details; does not
                                      validate them
  -----------------------------------------------------------------------

A log appearing in the console does not mean a test passed. Assertions
determine pass/fail.

## 10. A clearer CRUD example

This example validates the POST response before extracting the ID and
makes deletion depend on update. It assumes the API accepts these
requests and returns the expected fields/status codes.

``` java
package day1;

import java.util.HashMap;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class HttpRequests {

    private int id;

    @Test(priority = 1)
    void getUsers() {
        given()
        .when()
            .get("https://reqres.in/api/users?page=2")
        .then()
            .statusCode(200)
            .body("page", equalTo(2))
            .log().all();
    }

    @Test(priority = 2)
    void createUser() {
        HashMap<String, String> data = new HashMap<>();
        data.put("name", "vivek");
        data.put("job", "software Engineer");

        id = given()
            .contentType("application/json")
            .accept("application/json")
            .body(data)
        .when()
            .post("https://reqres.in/api/users")
        .then()
            .statusCode(201)
            .body("name", equalTo("vivek"))
            .body("job", equalTo("software Engineer"))
            .body("id", notNullValue())
            .extract()
            .jsonPath()
            .getInt("id");
    }

    @Test(priority = 3, dependsOnMethods = {"createUser"})
    void updateUser() {
        HashMap<String, String> data = new HashMap<>();
        data.put("name", "gudulu");
        data.put("job", "software Engineer");

        given()
            .contentType("application/json")
            .body(data)
        .when()
            .put("https://reqres.in/api/users/" + id)
        .then()
            .statusCode(200)
            .body("name", equalTo("gudulu"))
            .log().all();
    }

    @Test(priority = 4, dependsOnMethods = {"updateUser"})
    void deleteUser() {
        given()
        .when()
            .delete("https://reqres.in/api/users/" + id)
        .then()
            .statusCode(204);
    }
}
```

### Note about ReqRes

ReqRes is a hosted practice/demo API. Depending on its current
configuration, some operations may return simulated responses rather
than persistently creating, updating or deleting records in a database.
A successful status code proves the endpoint returned that status; it
does not by itself prove durable database persistence.

The API may also require an API key or authentication depending on its
current configuration. Follow its current documentation and inspect the
actual response.

## 11. Common mistakes to remember

  -----------------------------------------------------------------------
  Mistake                 Why it is a problem     Correction
  ----------------------- ----------------------- -----------------------
  `application.json`      Incorrect media type    `application/json`
                          spelling                

  Forgetting              Payload is not supplied Add `.body(data)`
  `.body(data)`                                   

  Forgetting              Request format may be   Set the API-required
  `contentType()`         unclear to the          content type
                          server/serializer       

  Using `id` before       It may still be the     Create first and
  creation                default value, such as  extract the returned ID
                          0                       

  Relying only on         Does not express a      Use `dependsOnMethods`
  priority                success dependency      when needed

  Extracting ID without   Failed response may not Validate response, then
  checking POST status    contain the expected    extract
                          field                   

  Treating `.log().all()` Logging only prints     Add explicit assertions
  as validation           details                 

  Expecting a body from   204 normally has no     Validate status 204
  HTTP 204                body                    
  -----------------------------------------------------------------------

## 12. Revision checklist

-   [ ] I can explain `given()`, `when()` and `then()`.
-   [ ] I know where request headers, content type, parameters and body
    are configured.
-   [ ] I can explain static imports.
-   [ ] I know what `@Test` does.
-   [ ] I can explain `priority` and `dependsOnMethods`.
-   [ ] I can create request data using `HashMap`.
-   [ ] I know the difference between `Content-Type` and `Accept`.
-   [ ] I can extract an ID using `jsonPath()`.
-   [ ] I understand why the ID is reused in PUT and DELETE.
-   [ ] I can distinguish assertions, extraction and logging.
-   [ ] I know what HTTP 200, 201 and 204 mean in these examples.

## 13. Mind map summary

``` text
REST ASSURED + TESTNG
|
+-- TestNG
|   +-- @Test
|   +-- priority
|   +-- dependsOnMethods
|
+-- REST Assured request flow
|   +-- given() -> prepare request
|   |   +-- contentType()
|   |   +-- accept()
|   |   +-- header() / cookie()
|   |   +-- queryParam() / pathParam()
|   |   +-- body()
|   |
|   +-- when() -> send request
|   |   +-- get()
|   |   +-- post()
|   |   +-- put()
|   |   +-- delete()
|   |
|   +-- then() -> verify response
|       +-- statusCode()
|       +-- body()
|       +-- header()
|       +-- log()
|
+-- Java
|   +-- static imports
|   +-- HashMap
|   +-- class variable: id
|
+-- Response handling
|   +-- jsonPath()
|   +-- getInt("id")
|   +-- reuse ID in PUT / DELETE
|
+-- CRUD
    +-- POST   -> Create
    +-- GET    -> Read
    +-- PUT    -> Update
    +-- DELETE -> Delete
```

## 14. One-minute revision

-   **TestNG** identifies and runs test methods using `@Test`.
-   **Static imports** let you call static methods such as `given()` and
    `equalTo()` without qualifying their class names.
-   **`given()`** prepares the request.
-   **`when()`** sends the HTTP request.
-   **`then()`** validates the response.
-   **`HashMap` + `body()`** can provide request data.
-   **`contentType("application/json")`** identifies the JSON request
    format.
-   **`jsonPath()`** reads values from a JSON response.
-   **The extracted ID** can identify a resource in later update/delete
    requests.
-   **`dependsOnMethods`** expresses a test dependency; priority alone
    does not.
