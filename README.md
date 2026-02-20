### Terminal Task Master

A feature-rich Java command-line task manager with:

- Colored terminal UI
- Priorities (LOW, MEDIUM, HIGH)
- Optional due dates
- Completion tracking
- Search by keyword
- Smart views (overdue, due today, high priority)
- Automatic saving/loading to a JSON file (`tasks.json`)

---

#### 📦 Features

- **Add tasks** with:
  - Title
  - Optional description
  - Priority level
  - Optional due date (`YYYY-MM-DD`)
- **List all tasks** with:
  - Colored status (TODO / DONE)
  - Priority highlighting
  - Due date and description
- **Mark tasks as completed**
- **Delete tasks**
- **Search** tasks by keyword (title or description)
- **Smart views**:
  - Overdue tasks
  - Tasks due today
  - High-priority tasks
- **Persistence**:
  - All tasks are saved to `tasks.json` in the project root
  - Automatically loaded on startup

---

#### 🛠 Tech

- Java (no external dependencies)
- Simple JSON-like storage using `java.nio.file` and a tiny custom parser
- ANSI escape codes for colors in supported terminals

---

#### 🚀 Getting Started

1. **Clone the repo**

```bash
git clone https://github.com/<your-username>/terminal-task-master.git
cd terminal-task-master
