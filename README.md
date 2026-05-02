# SkillStack

SkillStack is a desktop application built entirely in Java AWT that helps students and professionals manage their technical skills and certifications. Users can register, log in, add skills and certifications, export a plain-text resume, and save serialized profile snapshots — all backed by a local SQLite database.

---

## Package Structure

```
src/
└── skillstack/
    ├── Main.java                    ← Entry point; initialises DB and launches MainFrame
    ├── model/
    │   ├── User.java                ← Serializable user with HashSet<Skill> and HashSet<Certification>
    │   ├── Skill.java               ← Serializable skill; equals/hashCode on (userId, name)
    │   └── Certification.java       ← Serializable cert; equals/hashCode on (userId, credentialId)
    ├── dao/
    │   ├── GenericDAO.java          ← Interface: save / findById / findAll / update / delete
    │   ├── DatabaseConnection.java  ← Singleton SQLite connection; creates tables on first run
    │   ├── UserDAO.java             ← CRUD for users table using PreparedStatement
    │   ├── SkillDAO.java            ← CRUD + findByUserId() returning HashSet<Skill>
    │   └── CertificationDAO.java    ← CRUD + findByUserId() returning HashSet<Certification>
    ├── service/
    │   ├── AuthService.java         ← register() and login() logic
    │   ├── SkillService.java        ← addSkill(), getSkillsForUser(), filterByCategory()
    │   ├── CertificationService.java← addCertification(), getCertificationsForUser()
    │   ├── ResumeService.java       ← Generates .txt resume via BufferedWriter (FILE HANDLING)
    │   └── SerializationService.java← Saves/loads .ser snapshots via ObjectOutputStream (SERIALIZATION)
    └── ui/
        ├── MainFrame.java           ← AWT Frame + CardLayout; hosts all panels
        ├── LoginPanel.java          ← Email/password login form
        ├── RegisterPanel.java       ← New account registration form
        ├── DashboardPanel.java      ← Summary counts + Export Resume + Save Snapshot buttons
        ├── SkillPanel.java          ← Add / view / delete skills
        └── CertificationPanel.java  ← Add / view / delete certifications
```

---

## Academic Requirements Mapping

| Requirement            | Satisfied By                                                                 |
|------------------------|------------------------------------------------------------------------------|
| **File Handling**      | `ResumeService.java` — uses `BufferedWriter` / `FileWriter` to write `.txt` files to `resumes/` |
| **Object Serialization** | `SerializationService.java` — uses `ObjectOutputStream` / `ObjectInputStream` to save/load `.ser` files in `snapshots/` |
| **Collections (HashSet)** | `User.java` has `HashSet<Skill>` and `HashSet<Certification>`; `Skill` and `Certification` override `equals()` and `hashCode()` for correct deduplication; `SkillDAO.findByUserId()` and `CertificationDAO.findByUserId()` return `HashSet` |
| **GUI using AWT only** | All UI classes in `skillstack.ui.*` use only `java.awt.*` — `Frame`, `Panel`, `Button`, `Label`, `TextField`, `TextArea`, `Choice`, `CardLayout`, `GridBagLayout`. Zero Swing imports. |

---

## IntelliJ IDEA Setup

1. **Open the project** — `File → Open` → select the `SkillStack/` root folder.

2. **Add the SQLite JDBC driver**:
   - Download `sqlite-jdbc-3.45.1.0.jar` from:
     https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/
   - Go to `File → Project Structure → Modules → Dependencies`.
   - Click `+` → `JARs or Directories` → select the downloaded JAR → `OK`.

3. **Mark Sources Root**:
   - In the Project panel, right-click `src/` → `Mark Directory As → Sources Root`.

4. **Set Run Configuration**:
   - `Run → Edit Configurations → + → Application`.
   - Set **Main class** to `skillstack.Main`.
   - Set **Working directory** to the project root (so `resumes/` and `snapshots/` are created there).
   - Click **OK**.

5. **Click Run** (▶).

---

## How to Run

After completing the IntelliJ setup above, press the green **Run** button or use `Shift+F10`. The AWT window will open immediately. On first launch the SQLite database file `skillstack.db` is created automatically in the project root.

---

## How Each Storage Layer Works

### JDBC (SQLite)
`DatabaseConnection` is a Singleton that opens a single `Connection` to `skillstack.db` via the `org.xerial.sqlite-jdbc` driver. On first connection it executes `CREATE TABLE IF NOT EXISTS` for `users`, `skills`, and `certifications`. Every DAO class calls `DatabaseConnection.getInstance().getConnection()` and uses `PreparedStatement` exclusively — no string concatenation in SQL. All JDBC calls are wrapped in `try-catch(SQLException)`.

### Object Serialization
`SerializationService.saveSnapshot(user)` opens an `ObjectOutputStream` on a new `.ser` file inside `snapshots/` and calls `oos.writeObject(user)`. Because `User`, `Skill`, and `Certification` all implement `java.io.Serializable`, the entire object graph (including the embedded `HashSet<Skill>` and `HashSet<Certification>`) is persisted in one call. `loadSnapshot(path)` reverses this with `ObjectInputStream`. All serialization calls are wrapped in `try-catch(IOException | ClassNotFoundException)`.

### File Handling (Resume Export)
`ResumeService.generateResume(user, skills, certs)` creates the `resumes/` directory if absent, then opens a `BufferedWriter` wrapping a `FileWriter` for `resumes/<Name>_resume.txt`. It writes sections for personal information, all skills, and all certifications, then closes the writer. All I/O is wrapped in `try-catch(IOException)`.

---

## Sample Resume Output

```
==========================================================
  SKILL STACK RESUME
  Generated: 2025-01-15
==========================================================

PERSONAL INFORMATION
--------------------
Name        : Jane Smith
Email       : jane@example.com
Career Goal : Senior Backend Engineer

TECHNICAL SKILLS (3 total)
--------------------
  Java                           | Backend Development  | ADVANCED
  Python                         | Data Science         | INTERMEDIATE
  Docker                         | DevOps               | BEGINNER

CERTIFICATIONS (2 total)
--------------------
  Title       : AWS Certified Solutions Architect
  Issuer      : Amazon Web Services
  Issued      : 2024-06-01
  Expires     : 2027-06-01
  Credential  : AWS-SAA-C03-12345
  --
  Title       : Oracle Certified Professional Java SE 17
  Issuer      : Oracle
  Issued      : 2024-09-10
  Expires     : No Expiry
  Credential  : OCP-JAVA17-67890
  --

==========================================================
  Generated by SkillStack Application
==========================================================
```

---

## Notes

- The database file `skillstack.db` is created in the **working directory** (project root by default in IntelliJ).
- The `resumes/` and `snapshots/` folders are also created in the working directory on first use.
- No external libraries are used except `sqlite-jdbc` — the app runs entirely on the Java Standard Library plus the JDBC driver.
