# Monster Battle Arena

## Game Overview

**Monster Battle Arena** is a 2D, turn-based fantasy battle game
developed in Java using Java Swing. Players choose an elemental monster
and compete against a computer-controlled opponent in one-on-one
battles.

The game focuses on strategic combat, where players decide when to
attack, use special abilities, defend, or restore health. Each monster
has its own attributes and abilities, giving players different ways to
approach a battle.

## Main Concept

Players enter a fantasy arena and select one of four elemental monsters:

-   **Inferno (Fire):** Focuses on high damage and aggressive attacks.
-   **Aqua (Water):** Has balanced offensive and defensive abilities.
-   **Thorn (Nature):** Focuses on high health and healing.
-   **Volt (Electric):** Specializes in critical hits and fast attacks.

The selected monster faces an AI-controlled monster in a one-on-one
battle. The player and opponent take turns until one monster's health
reaches zero.

## Battle Actions

During a battle, the player can choose from the following actions:

-   **Attack:** Perform a normal attack against the opponent.
-   **Special Skill:** Use the monster's unique ability, subject to mana
    and cooldown rules.
-   **Defend:** Reduce damage received from the opponent's next attack.
-   **Use Potion:** Restore some of the monster's health, if a potion is
    available.

The game displays each monster's health and mana, along with a battle
log that explains the actions and results. When a battle ends, the game
displays a victory or defeat screen.

## Main Features

-   Main menu with game navigation.
-   Selection of four elemental monsters.
-   One-on-one, turn-based battles.
-   Different monster statistics, attacks, and special abilities.
-   Computer-controlled enemy opponent.
-   Health and mana management.
-   Defending and potion mechanics.
-   Victory and defeat screens.
-   Timed enemy turns and skill cooldowns using Java Swing timers.

Additional features, such as experience, coins, monster collection,
saving progress, and sound effects, may be added if development time
allows.

## Object-Oriented Programming

The project is designed to demonstrate the four main pillars of Java
Object-Oriented Programming:

-   **Encapsulation:** Monster data, such as health, mana, and attack
    power, is kept private and accessed or changed through controlled
    methods.
-   **Inheritance:** Specific monster classes inherit shared attributes
    and behaviors from a common `Monster` parent class.
-   **Polymorphism:** Each monster provides its own implementation of
    actions such as `attack()` and `useSpecialSkill()`.
-   **Abstraction:** The shared `Monster` class defines common
    properties and required behaviors while leaving monster-specific
    actions to its subclasses.

## Technology and Visual Style

-   **Language:** Java
-   **GUI framework:** Java Swing
-   **Game format:** 2D, turn-based, one-on-one combat
-   **Visual direction:** Pixel art with a fantasy arena theme
-   **Timed events:** Java Swing `Timer` for delayed enemy actions and
    skill cooldowns

The interface will use pixel-art monster sprites, a fantasy-themed
arena, clear health and mana bars, and easy-to-use action buttons.

## Project Goal

The goal of Monster Battle Arena is to deliver a complete,
understandable, and enjoyable Java game while demonstrating proper
object-oriented design. The project prioritizes functional combat,
meaningful differences between monster classes, and a clear graphical
interface. Its scope is intentionally limited so the essential features
can be completed and tested within a one-week development period.
