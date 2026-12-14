# RecruitFlow Database Schema

## Relationship Mapping

```text
candidates (1)
  |-- candidate_preferences     (0..1, planned)
  |-- candidate_locations       (0..many, planned)
  |-- candidate_experience      (0..many, planned)
  |-- candidate_education       (0..many, planned)
  |-- candidate_skills          (0..many)
  |-- candidate_languages       (0..many)
  |-- candidate_recognitions    (0..many, planned)
  |-- candidate_online_profiles (0..many, planned)
  |-- candidate_attachments     (0..many, planned)
  `-- candidate_recommendations (0..many, planned)
```

Each child table links `candidate_id` to `candidates.id`.

## candidates
```
id, version, full_name, email, phone, gender, profile_picture_url
email_verified, phone_verified, email_verified_at, phone_verified_at, willing_to_work
notice_period_days, willing_to_relocate, willing_to_travel_percentage
current_company, current_designation, current_location
current_salary, current_industry
minimum_expected_salary, preferred_role, total_experience_years
profile_summary, resume_file_url
created_at, updated_at, last_active_at
```

## candidate_preferences
```
id, candidate_id
preferred_roles, minimum_salary, maximum_salary
willing_to_relocate, notice_period_days, available_from_date
created_at, updated_at
```

## candidate_locations
```
id, candidate_id
location_name, is_current_location, preference_order
created_at
```

## candidate_experience
```
id, candidate_id
company_name, designation, employment_type
start_date, end_date, is_current_job
job_description, location, technologies_used
created_at, updated_at
```

## candidate_education
```
id, candidate_id
institution_name, degree, major_field
passing_year, grade_score
created_at, updated_at
```

## candidate_skills
```
id, candidate_id
skill_name, skill_category, proficiency_level
years_of_experience, is_endorsed, endorsement_count
created_at, updated_at
```

## candidate_languages
```
id, candidate_id
language_name, proficiency_level
created_at
```

## candidate_recognitions
```
id, candidate_id
recognition_type, title, description, issuer_name
issued_date, expiry_date
credential_url, certificate_file_url, is_verified
created_at, updated_at
```

## candidate_online_profiles
```
id, candidate_id
platform_name, profile_url, profile_username
is_verified
created_at, updated_at
```

## candidate_attachments
```
id, candidate_id
attachment_type, file_name, file_url
file_size_kb, mime_type
created_at, updated_at
```

## candidate_recommendations
```
id, candidate_id
recommended_by, recommendation_text, relationship
rating, is_verified
created_at, updated_at
```
