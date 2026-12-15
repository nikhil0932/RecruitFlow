# AI-Assisted Development

## Where and how AI was used

I developed RecruitFlow with help from GitHub Copilot in VS Code. I used it
to discuss requirements and design choices, write tests, prepare documentation,
and create requests in the [Postman collection](postman/RecruitFlow.postman_collection.json).

I asked follow-up questions about the implementation and requested changes
as the application evolved.

## Decisions and changes

I requested pagination for candidate search and required candidates to match
all selected skills. For full-text search, I chose a separate `fullText`
filter so that the existing partial-match `q` search would keep working.

## Validation

AI-generated changes were checked using the project's automated tests,
including H2 tests and MySQL-specific API and migration tests. For example,
the full-text search tests checked filtering, pagination and updates to
indexed candidate data. The [README](README.md) explains how to run tests.

## Recommendations not followed

I chose not to add separate version checks to related records such as skills
and experience. Only the candidate has a version check. This keeps version
handling simpler, but concurrent updates to related records are not
independently detected.
