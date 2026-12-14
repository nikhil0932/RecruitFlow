# RecruitFlow Postman collection

## Import

In Postman, choose **Import**, select
[`RecruitFlow.postman_collection.json`](./RecruitFlow.postman_collection.json),
then open the **RecruitFlow API** collection.

The collection variable `baseUrl` defaults to:

```text
http://localhost:8080/api
```

Change it in the collection's **Variables** tab if your server uses a
different host, port, or context path.

## Start the API

Run the app with your Java 25 JDK and the development profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
