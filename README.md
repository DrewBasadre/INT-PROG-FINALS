# Project LIKHA Swing

Project LIKHA is a pure Java Swing desktop application for offline learning. It uses pipe-delimited `.txt` files as its local database and accepts uploaded `.txt` files as module content.

## Features

- Student dashboard based on the supplied wireframe
- Student registration and login using `data/users.txt`
- Module library with Create, Read, Update, Delete operations
- `.txt` content upload for learning modules
- Structured `.txt` import that creates one module and a 10-item quiz
- Content reader for uploaded/offline module files
- Quiz taking with score recording
- Quiz question CRUD per module
- Pipe-delimited text database stored in `data/`
- No internet, server, package manager, or external database required

## Text Database Files

- `data/subjects.txt`
- `data/users.txt`
- `data/modules.txt`
- `data/quizzes.txt`
- `data/progress.txt`
- `data/content/*.txt`

## Module + Quiz Import

Open `Module Library`, click `Import Module+Quiz`, then choose a structured `.txt` file.

Sample import file:

```text
import-samples/science-earth-and-space-10-item-quiz.txt
```

The importer expects:

```text
SUBJECT=SCIENCE
TITLE=Module title
DESCRIPTION=Short description

CONTENT_START
Lesson text here.
CONTENT_END

QUIZ_START
1|Question|Option A|Option B|Option C|Option D|B
...
10|Question|Option A|Option B|Option C|Option D|A
QUIZ_END
```

Records are pipe-delimited. Example:

```text
math-m1|mathematics|MATH Module 1|Numbers and operations.|math-m1-numbers.txt|2026-05-06|2026-05-06
```

## Run

From this folder:

```bash
javac -d bin $(find src -name '*.java')
java -cp bin likha.App
```

Sample login:

```text
Username: student
Password: student123
```

To use a different database folder:

```bash
java -Dlikha.dataDir=/path/to/data -cp bin likha.App
```

## Suggested Group Task Breakdown

- UI developer: dashboard, navigation, Swing layouts
- Backend developer: text-file repositories and validations
- Content manager: sample modules and `.txt` upload testing
- QA member: CRUD, quiz workflow, and backup/restore testing
