# Database migrations

Run migrations explicitly in order. There is no automatic migration runner.

For a new database, from the project root:

```sh
docker compose exec -T db psql -U postgres -d postgres -v ON_ERROR_STOP=1 < backend/migrations/001_create_rounds.sql
docker compose exec -T db psql -U postgres -d postgres -v ON_ERROR_STOP=1 < backend/migrations/002_round_username_timestamp.sql
```

If tables already exist, run only migration 002 once. It adds username and changes
date to TIMESTAMPTZ without removing rounds or hole scores. Existing rounds get
username `unknown` and midnight UTC because their original names and times were
not stored. New API requests require a username and RFC 3339 timestamp with timezone.
Timestamps are returned in UTC, preserving the instant from the CSV offset.

## Course lookup and unknown par

Apply `003_course_location_and_unknown_par.sql` to the current database after
the `course`, `course_layout`, `course_layout_holes`, and `round_hole_score`
tables exist. Migrations 001 and 002 create the older schema and do not
provision those tables.

Set both coordinates on an existing course using a verified reference point in
WGS 84 decimal degrees. For a test database, this example places a course near
the coordinates sent by your test request and adds a short playable layout.
Replace course ID 42 with an existing test course ID.

```sql
UPDATE course
SET latitude = 59.3293, longitude = 18.0686
WHERE course_id = 42;

INSERT INTO course_layout (layout_name, course_id, par)
VALUES ('Test Loop', 42, 7)
ON CONFLICT (layout_name, course_id) DO NOTHING;

INSERT INTO course_layout_holes (layout_name, course_id, hole_nr, hole_par)
VALUES ('Test Loop', 42, 1, 3), ('Test Loop', 42, 2, 4)
ON CONFLICT DO NOTHING;
```

Use a pre-existing username to test saving from the watch. Provide the API base
URL and username through the debug watch app's `test_api_url` and
`test_username` intent extras. The watch position is used for the lookup only.
