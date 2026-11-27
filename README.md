
## UC13 – Centralized Arithmetic Logic (DRY Refactoring)

**What I did:**
- Introduced a private `ArithmeticOperation` enum for ADD, SUBTRACT, and DIVIDE.
- Created `validateArithmeticOperands()` to centralize input validation.
- Created `performBaseArithmetic()` to handle common arithmetic logic.
- Refactored addition, subtraction, and division to reuse these helpers.
- Preserved the existing public methods and UC12 behavior.
- Added tests for arithmetic operations, validation, null inputs, and immutability.

**What I learned:**
- DRY (Don't Repeat Yourself) principle.
- Enum-based operation handling.
- Code reusability and centralized validation.
- Refactoring without changing existing behavior.

**Issues Faced:**
- Ensuring all previous UC12 tests continued to pass after refactoring.
