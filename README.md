Project structure
Project modules:

app: Target backend application, packaged as executable jar and Docker-container
api: Public API of backend application (OpenAPI-schema, DTO-classes)
domain: Database-related stuff (entities, repositories, DAOs)
service: Implementation of API (business logic)
integration/*: Clients to external services (REST, DB, etc.)