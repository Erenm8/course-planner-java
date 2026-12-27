# University Course Planner

Student: Eren Mustafa

## Requirements
- Java (JDK 25)
- algs4.jar from https://algs4.cs.princeton.edu/code/

## How to run
1. Open the project in IntelliJ IDEA.
2. Add algs4.jar (File > Project Structure > Libraries).
3. Run Main. The file courses.txt must be in the project root.

## Menu
1 Show prerequisites, 2 Eligible courses, 3 Add prerequisite,
4 Remove prerequisite, 5 Add course, 6 Remove course,
7 Show order, 0 Exit

## Tests
| Input | Result |
|---|---|
| 1, abc | Unknown course! |
| 2, Math, done | Lists eligible courses, e.g. DiscreteMath, Physics |
| 3, SeniorProject Programming | Warning: this creates a cycle! |
| 4, Math DiscreteMath | Removed. |
| 6, abc | Unknown course! |

## Own code and library code
Own project code: kahn method and menu (written with AI guidance).
Library (algs4): Digraph, Topological, DirectedCycle,
SeparateChainingHashST, Queue.

## AI assistance
Most of the code was provided by an AI assistant (Claude) and typed
and tested by me. Part of the sample course data was also AI-generated.