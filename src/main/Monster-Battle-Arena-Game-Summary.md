# Monster Battle Arena

## Game Overview

**Monster Battle Arena** is a 2D, turn-based fantasy battle game
developed in Java using Java Swing. Players choose an elemental
guardian and compete against a computer-controlled opponent in
one-on-one battles.

The game focuses on strategic combat, where players decide when to
attack, use special abilities, defend, or restore health. Each guardian
has its own attributes and abilities, giving players different ways to
approach a battle.

## Main Concept

Players enter a fantasy arena and select one of four elemental
guardians:

-   **Fire Guardian:** High attack power. Fireball deals double damage.
-   **Water Guardian:** Balanced fighter. Tidal Guard deals damage and
    heals the user.
-   **Earth Guardian:** Highest health. Regrow restores health.
-   **Air Guardian:** Fast and lucky. Normal attacks can land critical
    hits, and its special skill has a chance to deal triple damage.

The selected guardian faces a randomly chosen AI-controlled guardian of
a different type. The player and opponent take turns until one
guardian's health reaches zero.

## Battle Actions

During a battle, the player can choose from the following actions:

-   **Attack:** Perform a normal attack with a small random damage
    bonus.
-   **Special Skill:** Use the guardian's unique ability, subject to
    mana and cooldown rules.
-   **Defend:** Halve the damage received from the opponent's next
    attack.
-   **Use Potion:** Restore 30 health. Each guardian starts with two
    potions.

The game displays each guardian's health, mana, potions, and skill
cooldown, along with a battle log that explains the actions and
results. When a battle ends, the game displays a victory or defeat
message and lets the player play again or return to the main menu.

## Main Features

-   Main menu with game navigation.
-   Selection of four elemental guardians with color-coded buttons.
-   One-on-one, turn-based battles.
-   Different guardian statistics, attacks, and special abilities.
-   Computer-controlled enemy that attacks, defends, uses special
    skills, and drinks potions when its health is low.
-   Health and mana management.
-   Defending and potion mechanics.
-   Victory and defeat screens with replay option.
-   Delayed enemy turns using a Java Swing `Timer`, and turn-based
    skill cooldowns.
-   Pixel-art guardian sprites and arena background.
-   Console-based test mode for verifying battle logic without GUI.

Additional features, such as experience, coins, guardian collection,
saving progress, and sound effects, may be added if development time
allows.

## Object-Oriented Programming

The project is designed to demonstrate the four main pillars of Java
Object-Oriented Programming:

-   **Encapsulation:** Guardian data, such as health, mana, and attack
    power, is kept private and accessed or changed through controlled
    methods.
-   **Inheritance:** `FireGuardian`, `WaterGuardian`, `EarthGuardian`,
    and `AirGuardian` inherit shared attributes and behaviors from the
    `Guardian` parent class.
-   **Polymorphism:** Each guardian provides its own version of
    `attack()`, `useSpecialAttack()`, `getColor()`, and `getSpriteName()`.
-   **Abstraction:** The abstract `Guardian` class defines common
    properties and required methods, leaving guardian-specific actions
    to its subclasses.

## Project Structure

-   `model`: the `Guardian` parent class and the four guardian
    subclasses.
-   `game`: `BattleManager` (controls turns, enemy AI, win/lose) and
    `ConsoleTest` (text-only battle tester). Contains no Swing code.
-   `ui`: the Swing screens (`MainFrame`, `MenuPanel`, `SelectPanel`,
    `BattlePanel`), which only display information and pass button
    clicks to `BattleManager`.

## Technology and Visual Style

-   **Language:** Java (JDK 8+ compatible, written with 2nd-year-level syntax)
-   **GUI framework:** Java Swing
-   **Game format:** 2D, turn-based, one-on-one combat
-   **Visual direction:** Pixel art with a fantasy arena theme
-   **Timed events:** Java Swing `Timer` for delayed enemy actions
-   **Graphics:** Custom `paintComponent` with sprite images, fallback to colored shapes

The interface uses pixel-art guardian sprites, a fantasy-themed
arena background, clear health and mana bars, color-coded guardian
selection buttons, and easy-to-use action buttons.

## Code Design Notes (Student-Friendly)

This project intentionally avoids advanced Java features to remain
understandable for a 2nd-year student:

-   **No lambdas or method references** — uses anonymous inner classes
    for `ActionListener` and `Runnable`
-   **No `Supplier` or functional interfaces** — uses `String` type
    identifiers and factory `if/else` blocks
-   **No `CardLayout`** — screens swapped manually with
    `removeAll()` / `add()` / `revalidate()` / `repaint()`
-   **No classpath resource loading** — images loaded via
    `new ImageIcon("src/main/images/...").getImage()` (works in IDE)
-   **No `AlphaComposite`** — death fade done with simple semi-transparent `fillRect`
-   **Explicit result objects** — `BattleManager.BattleResult` returns
    both message and `turnUsed` flag instead of hidden field mutation
-   **Clear probability ranges** — enemy AI uses explicit `roll >= X && roll <= Y`
    comments instead of magic numbers

## Project Goal

The goal of Monster Battle Arena is to deliver a complete,
understandable, and enjoyable Java game while demonstrating proper
object-oriented design. The project prioritizes functional combat,
meaningful differences between guardian classes, and a clear graphical
interface. Its scope is intentionally limited so the essential features
can be completed and tested within a one-week development period.