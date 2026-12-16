# DevConnect — Group C, Lab 01

Starter: https://github.com/ayushsharmasst/DevConnectGroupC

This copy finishes the Developer and Project APIs. Controllers take request DTOs and return response DTOs. Services save through JPA. The entity classes from the group starter are unchanged apart from two fixes needed to run: `Skill` had no getters, and `Project.memberIds` was mapped onto the same `project_members` table as `ProjectMember`.

## Database

PostgreSQL on localhost, database `devconnect`, user `devconnect_user`.

The password is not in the repo. Set it before starting:

```powershell
$env:DB_PASSWORD = "your-password"
.\mvnw.cmd spring-boot:run
```

Optional overrides: `DB_URL`, `DB_USERNAME`.

`spring.jpa.hibernate.ddl-auto=update` creates or updates the tables.

## Developer — `/api/v1/developers`

| Method | Path | Status |
| --- | --- | --- |
| POST | `/api/v1/developers` | 201, or 409 if email or phone is already used |
| GET | `/api/v1/developers` | 200, list. Empty list is still 200 |
| GET | `/api/v1/developers/{id}` | 200, or 404 |
| PUT | `/api/v1/developers/{id}` | 200. Replaces the profile. id and createdAt stay |
| PATCH | `/api/v1/developers/{id}` | 200. Fields left out of the JSON stay as they are |
| GET | `/api/v1/developers/search?skill=` | 200. Match is on `Skill.name`, case-insensitive. No match is `[]` |

Create body: `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skillIds`.

`skillIds` are ids from the `skills` table. The server sets `id`, `createdAt`, and `updatedAt`.

PUT sends the same profile fields plus `city`. A missing required field (`name`, `email`, `phoneNumber`, `bio`) is 400.

PATCH: omitted field = unchanged. `null` clears `city`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, and `skillIds`. `null` for `name`, `email`, `phoneNumber`, or `bio` is 400.

Response: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `createdAt`, `updatedAt`, `skillIds`, `skillNames`. No project list, so the JSON does not loop back into projects.

## Project — `/api/v1/projects`

| Method | Path | Status |
| --- | --- | --- |
| POST | `/api/v1/projects` | 201 |
| GET | `/api/v1/projects` | 200 |
| GET | `/api/v1/projects/{projectId}` | 200, or 404 |
| PUT | `/api/v1/projects/{projectId}` | 200. projectId and projectCreatedAt stay |
| PATCH | `/api/v1/projects/{projectId}` | 200 |
| GET | `/api/v1/projects/search?skill=` | 200. Matches the string skill list or the tech-stack `Skill.name` |
| GET | `/api/v1/projects/developer/{developerId}` | 200. Owner or member. Unknown developer is 404 |

Create / PUT body: `projectTitle`, `projectDescription`, `gitHubUrl`, `ownerId`, `memberIds`, `skillIds`, `skills`.

`ownerId` and each `memberIds` entry must be an existing developer. Members are stored as `ProjectMember` with role `MEMBER`. The owner is not inserted again as a member. Unknown developer or skill id is 404.

PATCH follows the same omitted-versus-null rule. `null` for title, description, or `ownerId` is 400. `null` clears `gitHubUrl`, `memberIds`, `skillIds`, and `skills`.

Response: `projectId`, `projectTitle`, `projectDescription`, `gitHubUrl`, `projectCreatedAt`, `ownerId`, `ownerName`, `memberIds`, `skills`, `skillIds`, `skillNames`.

## Checks

A Postman collection is in `DevConnect.postman_collection.json`.

Checked against a local Postgres after a restart:

- create a skill, create a developer with that skill, fetch it, list developers
- PUT changes the bio and leaves the id
- PATCH changes only the city
- skill search hits and misses
- duplicate email returns 409
- unknown developer id returns 404
- create a project with that owner, fetch projects by developer id
- PUT the project title, PATCH the github url, confirm the title is unchanged by the patch
- search projects by skill
- restart the app and the same rows are still returned
