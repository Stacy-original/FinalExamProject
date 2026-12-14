CREATE DATABASE "RoleInAnLMS";
\c "RoleInAnLMS"

DROP TABLE IF EXISTS role;

CREATE TABLE role (
    id                 SERIAL PRIMARY KEY,
    name               VARCHAR(50)  NOT NULL UNIQUE,
    description        VARCHAR(255),
    access_level       INTEGER      NOT NULL CHECK (access_level BETWEEN 1 AND 10),
    can_manage_courses BOOLEAN      NOT NULL DEFAULT FALSE
);

INSERT INTO role (name, description, access_level, can_manage_courses) VALUES
    ('Administrator', 'Full access to the whole LMS, manages users and settings', 10, TRUE),
    ('Instructor',    'Creates courses, uploads materials and grades students',   7,  TRUE),
    ('Teaching Assistant', 'Helps the instructor with grading and the forum',     5,  FALSE),
    ('Student',       'Takes courses, submits assignments, sees own grades',      2,  FALSE),
    ('Guest',         'Can only look at public course pages',                     1,  FALSE);
