# GoFo: Football Playground Booking

A Java program for booking football playgrounds by the hour. Owners add playgrounds, an administrator approves them, and players search, book and cancel.

It began as a team project in a Software Engineering course in 2021. **This version is a 2027 rewrite** that corrects the booking and adds payment, search, cancelling and tests.

```
Free hours: [... 16, 17, 18, 19, 20 ...]
Booked: Star on 2027-01-04 at 18:00 for player1
Balance: 300 EGP
```

## Run it

Needs Java 17 or newer and nothing else. On Windows, use Git Bash for the first line.

```
javac -d out $(find src tests -name "*.java")
java -cp out gofo.GoFoTest
java -cp out gofo.Main
```

## Who can do what

| Person | Can |
| --- | --- |
| Player | Search by location, price, day and hour. Book, see and cancel bookings |
| Owner | Add playgrounds and earn from bookings |
| Administrator | Approve playgrounds of at least 800 square metres |

## The rules of a booking

Each one is checked before anything changes, so a refused booking never takes money:

1. The playground is approved.
2. The day has not passed.
3. Nobody has booked that hour on that day.
4. The player has enough balance. The money is pretend.

Cancelling frees the hour and returns the money.

## How the code is organised

| Class | Job |
| --- | --- |
| [`BookingSystem`](src/gofo/BookingSystem.java) | All the rules. It knows nothing about the screen, so the tests can use it directly |
| `User`, with `Player` and `Owner` | What both share is written once |
| `Playground`, `Booking`, `Team` | The information the system keeps. Teams are not in the menu yet |
| `Main` | The menu. It only asks and prints |

Everything is kept in memory, so it is lost when the program closes.

## What was corrected in 2027

- **Booking:** the original never removed the booked hour, so the same hour could be sold twice. It also had no days.
- **Lists:** playgrounds were never printed, because the text was created and not shown.
- **Crashes:** adding a playground before registering an owner stopped the program.
- **Passwords:** they were kept as plain text, printed with the owner's details and never checked. This version has no sign-in, so it does not ask for one.

The original code is in [`original_2021`](original_2021).
