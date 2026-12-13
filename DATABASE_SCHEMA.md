# RecruitFlow Database Schema

## Entity Relationship Diagram (ERD)

```
                        ┌─────────────────────┐
                        │    candidates       │
                        │  (Core Table)       │
                        └──────────┬──────────┘
                                   │
                ┌──────────────────┼──────────────────┐
                │                  │                  │
                ▼                  ▼                  ▼
        ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
        │preferences   │  │locations     │  │experience    │
        │(1 : 1)       │  │(1 : Many)    │  │(1 : Many)    │
        └──────────────┘  └──────────────┘  └──────────────┘
                │                  │                  │
                └──────────────────┼──────────────────┘
                                   │
                ┌──────────────────┼──────────────────┐
                │                  │                  │
                ▼                  ▼                  ▼
        ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
        │education     │  │skills        │  │recognitions  │
        │(1 : Many)    │  │(1 : Many)    │  │(1 : Many)    │
        └──────────────┘  └──────────────┘  └──────────────┘
                │                  │                  │
                └──────────────────┼──────────────────┘
                                   │
                ┌──────────────────┼──────────────────┐
                │                  │                  │
                ▼                  ▼                  ▼
        ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
        │languages     │  │attachments   │  │online_       │
        │(1 : Many)    │  │(1 : Many)    │  │profiles      │
        └──────────────┘  └──────────────┘  │(1 : Many)    │
                                             └──────────────┘
                                                     │
                                                     │
                                                     ▼
                                            ┌──────────────┐
                                            │recommend-    │
                                            │ations        │
                                            │(1 : Many)    │
                                            └──────────────┘
```

---

## Table Names

### Core Tables

| # | Table Name | Type | Records per Candidate |
|---|------------|------|----------------------|
| 1 | **candidates** | Main | 1 |
| 2 | **candidate_preferences** | Support | 1 |
| 3 | **candidate_locations** | Support | 2-5 |

### Professional History Tables

| # | Table Name | Type | Records per Candidate |
|---|------------|------|----------------------|
| 4 | **candidate_experience** | History | 3-10 |
| 5 | **candidate_education** | History | 1-3 |

### Skills & Expertise Tables

| # | Table Name | Type | Records per Candidate |
|---|------------|------|----------------------|
| 6 | **candidate_skills** | Detail | 10-30 |
| 7 | **candidate_languages** | Detail | 1-3 |

### Recognition & Online Tables

| # | Table Name | Type | Records per Candidate |
|---|------------|------|----------------------|
| 8 | **candidate_recognitions** | Achievement | 1-5 |
| 9 | **candidate_online_profiles** | Link | 1-3 |

### Support Tables

| # | Table Name | Type | Records per Candidate |
|---|------------|------|----------------------|
| 10 | **candidate_attachments** | File | 1-5 |
| 11 | **candidate_recommendations** | Review | 0-10 |

---

## Table Structure Overview

### 1. candidates
- Primary candidate information
- Contact details and verification
- Current professional status
- Job preferences and expectations

### 2. candidate_preferences
- Preferred job roles
- Salary expectations
- Availability and notice period
- Relocation willingness

### 3. candidate_locations
- Multiple preferred work locations
- Current location tracking
- Location preference ordering

### 4. candidate_experience
- Work history and job details
- Employment dates and type
- Job description and technologies used

### 5. candidate_education
- Educational institutions
- Degrees and majors
- Graduation year and grades

### 6. candidate_skills
- Technical and professional skills
- Skill categories and proficiency levels
- Experience in each skill
- Endorsement tracking

### 7. candidate_languages
- Languages known by candidate
- Language proficiency levels

### 8. candidate_recognitions
- Certifications and achievements
- Awards and articles published
- Badges and credentials
- Verification status

### 9. candidate_online_profiles
- Social media profiles (LinkedIn, GitHub, etc.)
- Online portfolio links
- Profile usernames and verification

### 10. candidate_attachments
- Resume and CV files
- Certificates and credentials
- Portfolio documents
- Other attachments

### 11. candidate_recommendations
- Professional recommendations
- Reviews from managers/colleagues
- Rating and verification
- Relationship type

---

## Relationship Mapping

```
candidates (1) ──┬─── (1) candidate_preferences
                 │
                 ├─── (Many) candidate_locations
                 │
                 ├─── (Many) candidate_experience
                 │
                 ├─── (Many) candidate_education
                 │
                 ├─── (Many) candidate_skills
                 │
                 ├─── (Many) candidate_languages
                 │
                 ├─── (Many) candidate_recognitions
                 │
                 ├─── (Many) candidate_online_profiles
                 │
                 ├─── (Many) candidate_attachments
                 │
                 └─── (Many) candidate_recommendations
```

---

## Key Fields in Each Table

### candidates
```
id, version, full_name, email, phone, gender, profile_picture_url
email_verified, phone_verified, willing_to_work
current_company, current_designation, current_location
current_salary, current_industry
minimum_expected_salary, preferred_role, total_experience_years
profile_summary, resume_file_url
created_at, updated_at, last_active_at
```

### candidate_preferences
```
id, candidate_id
preferred_roles, minimum_salary, maximum_salary
willing_to_relocate, notice_period_days, available_from_date
created_at, updated_at
```

### candidate_locations
```
id, candidate_id
location_name, is_current_location, preference_order
created_at
```

### candidate_experience
```
id, candidate_id
company_name, designation, employment_type
start_date, end_date, is_current_job
job_description, location, technologies_used
created_at, updated_at
```

### candidate_education
```
id, candidate_id
institution_name, degree, major_field
passing_year, grade_score
created_at, updated_at
```

### candidate_skills
```
id, candidate_id
skill_name, skill_category, proficiency_level
years_of_experience, is_endorsed, endorsement_count
created_at, updated_at
```

### candidate_languages
```
id, candidate_id
language_name, proficiency_level
created_at
```

### candidate_recognitions
```
id, candidate_id
recognition_type, title, description, issuer_name
issued_date, expiry_date
credential_url, certificate_file_url, is_verified
created_at, updated_at
```

### candidate_online_profiles
```
id, candidate_id
platform_name, profile_url, profile_username
is_verified
created_at, updated_at
```

### candidate_attachments
```
id, candidate_id
attachment_type, file_name, file_url
file_size_kb, mime_type
created_at, updated_at
```

### candidate_recommendations
```
id, candidate_id
recommended_by, recommendation_text, relationship
rating, is_verified
created_at, updated_at
```

---

## Total Tables: 11

**Core**: 1 table  
**Supporting**: 10 tables  
**Relationships**: 1-to-Many (10 relationships)  
**Primary Keys**: 11  
**Foreign Keys**: 10  

