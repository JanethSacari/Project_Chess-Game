# ♟️ Chess Game - Java Chess Game

An educational project implementing a **complete chess game** in Java, with support for all official game rules. It can be played through the terminal using coordinates or through the JavaFX graphical interface.

## 📋 Features

✅ **Complete Chess Implementation**
- All 6 pieces (Pawn, Knight, Bishop, Rook, Queen, King)
- Piece movement and capture with validation
- **Automatic check and checkmate** detection
- **Castling** - kingside and queenside
- **En passant** - special pawn capture
- **Pawn promotion** - promote a pawn into four different piece types

✅ **Two interfaces for the same engine**
- JavaFX graphical interface with square selection, visible chess coordinates, and possible-move highlighting
- Terminal interface kept as an alternative

✅ **Professional Architecture**
- Model-View-Controller (MVC) pattern
- Clear separation between game logic and interface
- Robust exception handling

✅ **Comprehensive Tests**
- 150+ unit and integration tests
- 85–90% code coverage
- Critical scenarios covered

---

## 🚀 Getting Started

### 📋 Prerequisites

```bash
Java 21 or newer
Maven 3.6 or newer
Git (optional)
```

### 💾 Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd Project_Chess-Game
```

2. **Compile the project**
```bash
mvn clean install
```

3. **Run the application**
```bash
# JavaFX graphical interface
mvn javafx:run

# Terminal interface
mvn exec:java -Dexec.mainClass="com.repliforce.chessgame.game.ChessMainSystem"
```

---

## 🧪 Tests

### Run all tests
```bash
mvn clean test
```

### Run specific tests
```bash
# ChessMatch tests only
mvn test -Dtest=ChessMatchTest

# New/expanded tests only
mvn test -Dtest=*ExtendedTest

# Integration tests only
mvn test -Dtest=ChessMatchIntegrationTest
```

### Generate a coverage report
```bash
mvn clean test jacoco:report
# Open: target/site/jacoco/index.html
```

### 📊 Test Statistics
- **Total tests:** 150+
- **Coverage:** 85–90%
- **Execution time:** 15–20 seconds

---

## 🎮 How to Play

### Movement Example
```
Input: e2 e4  (Move pawn from e2 to e4)
Input: e7 e5  (Opponent move)
```

### Coordinate Notation
- **Columns:** a-h (left to right)
- **Rows:** 1-8 (bottom to top)

### Implemented Rules
- ✅ Basic piece movement
- ✅ Double pawn movement only from the starting row, with an empty intermediate square and destination
- ✅ Legal move validation
- ✅ Check and checkmate detection
- ✅ Stalemate detection and draw handling
- ✅ Threefold repetition detection and draw handling
- ✅ Insufficient material detection and draw handling
- ✅ Automatic draw after 100 half-moves (50 moves per side) without a pawn move or capture
- ✅ Castling, blocked when the king is in check or crosses/lands on an attacked square
- ✅ En passant
- ✅ Pawn promotion

---

## 📁 Project Structure

```
src/
├── main/java/com/repliforce/chessgame/
│   ├── boardgame/          # Base board logic
│   │   ├── Board.java
│   │   ├── Position.java
│   │   └── Piece.java
│   ├── chess/              # Chess-specific logic
│   │   ├── ChessMatch.java
│   │   ├── ChessPiece.java
│   │   └── pieces/         # Piece implementations
│   │       ├── Pawn.java
│   │       ├── Knight.java
│   │       ├── Bishop.java
│   │       ├── Rook.java
│   │       ├── Queen.java
│   │       └── King.java
│   └── game/               # Interface and application
│       ├── ChessMainSystem.java
│       ├── UserInterface.java
│       └── fx/             # JavaFX interface
│           ├── ChessFxApplication.java
│           ├── ChessGameController.java
│           └── ChessBoardView.java
└── test/java/              # Comprehensive tests
```

---

## 🛠️ Technologies Used

- **Language:** Java 21+
- **Build tool:** Maven
- **Testing framework:** JUnit 5 (Jupiter)
- **Architectural pattern:** MVC

---

## 📚 Test Documentation

See the following files for more information:

- **[TEST_COVERAGE_REPORT.md](TEST_COVERAGE_REPORT.md)** - Complete coverage report
- **[INDICE_TESTES.md](INDICE_TESTES.md)** - Detailed index of all tests
- **[GUIA_EXECUCAO_TESTES.md](GUIA_EXECUCAO_TESTES.md)** - Practical test execution guide
- **[SUMARIO_TECNICO.md](SUMARIO_TECNICO.md)** - Technical summary

---

## 📈 Test Coverage by Area

| Feature | Status | Tests |
|---|---|---|
| Piece Movement | ✅ 100% | 70+ |
| Check/Checkmate | ✅ 100% | 12+ |
| Pawn Promotion | ✅ 100% | 8+ |
| En Passant | ✅ 100% | 6+ |
| Castling | ✅ 100% | 4+ |
| Validations | ✅ 100% | 20+ |
| Edge Cases | ✅ 100% | 18+ |

---

## 🎓 Applied Concepts

- **Object-Oriented Programming:** Inheritance, polymorphism, encapsulation
- **Design patterns:** MVC, Strategy
- **Exceptions:** Robust handling with custom exceptions
- **Testing:** Unit tests, integration tests, and edge cases
- **Best practices:** SOLID, Clean Code

---

## 🐛 Known Issues

No critical issues at this time. The game is functional and thoroughly tested.

---

## 📝 License

This project is for educational use and is freely available.

---

## 👨‍💻 Author

Developed as an educational project for Java and Object-Oriented Programming.

---

## 📞 Support

For questions or issues:
1. Check the documentation in `docs/`
2. Run the tests with `mvn test` to validate the installation
3. Consult the test coverage guides

---

**Last updated:** November 2026  
**Status:** ✅ Complete and Ready to Use