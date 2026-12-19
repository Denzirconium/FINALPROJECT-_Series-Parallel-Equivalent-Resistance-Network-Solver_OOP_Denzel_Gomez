# FINALPROJECT-_Series-Parallel-Equivalent-Resistance-Network-Solver_OOP_Denzel_Gomez
Name: Denzel Gomez
Course: Programming Logic and Design (CpE and ECE)
Project: #18, Series & Parallel Equivalent Resistance Network Solver

What this program does

You type in a bunch of resistors and a battery voltage, pick whether the resistors are wired in series or parallel, and the program figures out:

the equivalent resistance (Req) of the whole bank
how much current flows in total
the voltage drop, current and power of each resistor

It also has two sweep tables, one where the source voltage changes and one where a single resistor's value changes, so you can watch how the circuit reacts.

How I organized the code

I split it into two files because the assignment asks for a model class and a driver class.

File	What it does
ResistorNetwork.java	The model. It holds the resistors, the voltage and the mode, and it does all the math. It never asks the user for anything.
Main.java	The driver. It shows the menu, reads what the user types and prints the tables. It never does the circuit math itself.

Inside ResistorNetwork, everything is private, so the only way to change a value is through a setter. The setters check the input first. A negative or zero resistance, a negative voltage or a bad mode name gets an error message and a safe default, so the program never crashes.

How to run it
javac ResistorNetwork.java Main.java
java Main

(Or just open both files in NetBeans and run Main.)

The formulas

Series: Req = R1 + R2 + ... + Rn. The same current flows through every resistor (I = Vs / Req), and each one drops Vi = I x Ri.

Parallel: 1/Req = 1/R1 + 1/R2 + ... + 1/Rn. Every resistor sees the full source voltage, and each branch current is Ii = Vs / Ri.

Power: Pi = Vi x Ii for each resistor, and the total is Vs x I.


How I checked that it works
I did a parallel example by hand. 100, 200 and 1000 Ohms give 1/Req = 0.01 + 0.005 + 0.001 = 0.016, so Req = 62.5 Ohms. The program printed the same thing.
I did a series example by hand. The same three resistors give 1300 Ohms, and 12 V / 1300 Ohms = 9.231 mA. The program matched.
The program has its own self-check (verifyConservation). In series, the voltage drops have to add up to the source voltage. In parallel, the branch currents have to add up to the total current. It prints PASS or FAIL.
I tried bad input on purpose: negative resistance, letters instead of numbers, a wrong mode name and a resistor number that doesn't exist. It showed an error each time and kept running.

AI assistance disclosure

I wrote the code and structure for ResistorNetwork.java, Main.java, and this README myself. I used an AI assistant (Claude) as a study and debugging aid during development:

Debugging & error fixes: It helped me troubleshoot and fix errors I ran into in NetBeans (a nested class, a missing brace, and a package mismatch).

Step-by-step guidance: It walked me through a step-by-step breakdown of the process—showing previews of how concepts like classes, constructors, setters, and circuit formulas fit together so I could understand and implement them properly.

Additional learning resources: I also asked it to recommend YouTube videos so I could watch tutorials and reinforce my understanding of the concepts.

Verification: All circuit formulas and program outputs were verified by hand against the calculations described above.


THIS IS MY FINAL PROGRAMMING PROJECT FOR MY 1ST YEAR PROGRAMMING JOURNEY AS A ENGINEERING STUDENT  IF MY FUTURE SELF READING THIS... KEEP GOING AND KNOW THAT YOU ARE WHO YOU ARE. AND IF YOU THINK ABOUT QUITTING JUST REMEMBER WHY YOU STARTED. AND TO ENGR. JAMIE THANK YOU AND HAVE A WONDERFUL CHRISTMAS  :) !!! 
(PLEASE ENGR. JAMIE ALLOW ME TO PUT THIS DESCRIPTION TO REMIND ME TO PERSUE MY ENGINEERING JOURNEY AND TO REMIND ME TO KEEP GOING EVEN THOUGH I REALLY WANT TO QUIT, BECAUSE I REALLY DON'T BELIEVE IN MY OWN CAPABILITIES.)
