# FixKarachi

**FixKarachi** is a civic problem reporting and resolution platform for Karachi. Citizens report problems in their area, such as potholes, broken streetlights, garbage, and water leakage. An AI model rates how urgent each one is, so the most serious problems are shown and handled first. Solved problems are recorded with a before and after picture, and an admin can undo a solve.

Built as a Semester III Data Structures and Algorithms project in Java.

## Features

- **Report a problem:** name, area, category, description, and a before picture.
- **AI urgency rating:** Google Gemini gives each report an urgency score (1 to 10), a priority level, a reason, and the Karachi agency that should respond. If the AI is unavailable, keyword rules give the same kind of result.
- **Priority feed:** active problems are shown most urgent first.
- **Solve and undo:** mark a problem solved with an after picture, or undo the last solve.
- **Solved gallery:** before and after pictures of resolved problems.
- **Fund a problem:** pledge support for a problem (Fund page).
- **Persistent storage:** all reports are saved in MySQL. If MySQL is not running, the app keeps working in memory for the session.

## Data structures used

| Structure | Where | Used for |
|---|---|---|
| Priority queue (binary heap) | `ds/PriorityComplaintQueue.java` | Ordering active problems by urgency |
| Binary search tree | `ds/ComplaintBST.java` | Finding a problem by its ID. Loaded balanced, so lookups are O(log n) |
| Stack | `ds/ActionHistoryStack.java` | Undo of the last solved problem |
| Graph with Dijkstra | `ds/KarachiAreaGraph.java` | Areas as nodes, roads as weighted edges, shortest route between areas |

## Technologies

- Java 17 or newer, Swing for the user interface
- MySQL 8 (or MariaDB 10.6+) with JDBC (`mysql-connector-j`)
- Google Gemini API (`gemini-2.5-flash`) through `java.net.http`

## Project structure

```
FixKarachi/
├── src/
│   ├── main/      App entry point (FixKarachiApp)
│   ├── ui/        Swing screens
│   ├── service/   ComplaintManager: connects the database and data structures
│   ├── ds/        Data structures (priority queue, BST, stack, graph)
│   ├── db/        MySQL connection and storage (DBConnection, ComplaintDAO)
│   ├── ai/        Gemini urgency rating (GeminiTriageService)
│   ├── model/     Complaint data class
│   └── util/      Image generator for the default pictures
├── db/
│   └── schema.sql Database table definition
├── lib/
│   └── mysql-connector-j-9.7.0.jar   MySQL driver
└── .vscode/       VS Code settings
```

## Requirements

- JDK 17 or newer (JDK 21 tested)
- MySQL 8 or MariaDB 10.6+ running on `localhost:3306`
- Optional: a Google Gemini API key (the app works without one)

## Setup

### 1. Create the database login

The app needs a MySQL user name and password. They are read from environment variables, so no password is stored in the code.

**Windows (Command Prompt, run once):**

```bat
setx FIXKARACHI_DB_USER root
setx FIXKARACHI_DB_PASSWORD "your_mysql_password"
```

Then close and reopen VS Code or NetBeans.

**Mac / Linux (add to `~/.zshrc` or `~/.bashrc`, then restart the terminal):**

```bash
export FIXKARACHI_DB_USER=root
export FIXKARACHI_DB_PASSWORD="your_mysql_password"
```

The app creates the `fixkarachi_db` database and the `complaints` table on its own the first time it runs. `db/schema.sql` has the same table definition if you want to create it by hand.

### 2. (Optional) Set the Gemini API key

**Windows:** `setx GEMINI_API_KEY "your_key"`
**Mac / Linux:** `export GEMINI_API_KEY="your_key"`

Without a key, urgency is rated with keyword rules.

## Run in VS Code

1. Install the **Extension Pack for Java**.
2. Open the `FixKarachi` folder (**File → Open Folder**).
3. Open a terminal and run:

**Windows:**

```bat
javac -encoding UTF-8 -cp lib/mysql-connector-j-9.7.0.jar -sourcepath src -d bin src/main/FixKarachiApp.java
java -cp "bin;lib/mysql-connector-j-9.7.0.jar" main.FixKarachiApp
```

**Mac / Linux:**

```bash
javac -encoding UTF-8 -cp lib/mysql-connector-j-9.7.0.jar -sourcepath src -d bin src/main/FixKarachiApp.java
java -cp "bin:lib/mysql-connector-j-9.7.0.jar" main.FixKarachiApp
```

## Run in NetBeans

1. **File → New Project → Java with Ant → Java Application with Existing Sources.**
2. Source folder: select the `src` folder. Finish.
3. Right-click the project → **Properties → Libraries → Add JAR/Folder** → select `lib/mysql-connector-j-9.7.0.jar`.
4. **Properties → Run → Main Class:** `main.FixKarachiApp`.
5. Press **F6**.

## Troubleshooting

- **"Could not set up MySQL" in the console:** MySQL is not running, or `FIXKARACHI_DB_USER` or `FIXKARACHI_DB_PASSWORD` is wrong. The app still runs, but data is not saved after it closes.
- **"javac is not recognized":** Install a JDK and restart the terminal.
- **Encoding errors or broken symbols:** Compile with `-encoding UTF-8` as shown above.

## Team

Semester III, Data Structures and Algorithms (Java) project.
<!-- Add your team member names here -->

## License

<!-- Choose a license, for example MIT, or remove this section. -->
