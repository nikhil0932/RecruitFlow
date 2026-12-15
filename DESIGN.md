# RecruitFlow: Technical Design

## Overview

RecruitFlow is a REST API for managing and searching candidates. It uses
Java 25, Spring Boot, Maven and MySQL. JPA maps Java objects to database
tables, and Flyway applies database migrations.

## Application structure

Requests follow this path:

```text
Client → Controller → Service → Repository → MySQL
```

- [Controllers](src/main/java/com/recruit/controller) handle HTTP requests.
- [Services](src/main/java/com/recruit/service) contain business logic.
- [Repositories](src/main/java/com/recruit/repository) access the database.
- [Models](src/main/java/com/recruit/model) represent database records.
- [DTOs](src/main/java/com/recruit/dto) define API requests and responses.

## Data and APIs

A candidate can have multiple related records, such as skills, experience
and languages. Each related record has a `candidate_id` foreign key.
Deleting a candidate also deletes its related database records. See the
[database schema](DATABASE_SCHEMA.md).

The API supports candidate CRUD, individual related-record APIs and a full
profile API. Creating or updating a full profile uses a transaction: if a
part fails, the changes are rolled back.

Candidate updates require the current candidate version to help prevent
overwriting another candidate update. Related records do not have their own
version checks. Attachment records store a file URL and metadata only; the
application does not upload or delete the actual file.

## Search

`GET /api/v1/candidates/search` combines optional filters such as name or
email, skills, current location, experience, preferred role and notice period.
When multiple skills are supplied, a candidate must have all of them.
Results are paginated and ordered by ID.

The optional `fullText` filter uses a MySQL full-text index on candidate name
and email. It matches words using MySQL's natural-language rules, including
stopwords and minimum word length; it is not a substring search. The existing
`q` filter still supports partial matching. Full-text search requires MySQL;
the H2 test database returns `501` for this filter.

## Validation and tests

The API validates input and returns HTTP errors, such as `400` for invalid
input, `404` for missing records and `409` for conflicts. Automated tests
cover API behavior and migrations using H2; additional MySQL tests are
available. See the [run instructions](README.md).

## Security

The current API has no authentication or authorization and is intended for
local development. Before using real candidate data, add access controls and
secure transport, and protect sensitive data and logs.

## Scalability considerations

### Current design

- MySQL stores candidates and related records in separate tables; H2 is used
  for tests.
- The application runs as a single instance locally.
- Candidate lists and search are paginated. MySQL full-text search has an
  index on candidate name and email.

### Stage 1: More users

- Monitor performance, load-test the API and scale application instances and
  MySQL resources as needed.
- Review slow queries and add indexes based on actual search patterns.
- Paginate related records if full profiles become too large.

### Stage 2: More data

- Consider caching frequently accessed data, with an invalidation strategy.
- Optimize search based on measured query performance and requirements.
- Consider database partitioning if data volume and query patterns justify it.

### Stage 3: Larger deployment

- Consider an API gateway for centralized access management.
- Use events for workloads that benefit from asynchronous processing.
- Consider a separate analytics store if reporting affects operational queries.
