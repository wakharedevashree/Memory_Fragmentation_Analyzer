Memory Fragmentation Analyzer

A Java Swing-based GUI application that simulates dynamic memory allocation and analyzes internal and external fragmentation using different allocation strategies.

📌 Project Overview

The Memory Fragmentation Analyzer is an interactive desktop application designed to help users understand how memory allocation works in operating systems.

It supports:

First Fit
Best Fit
Worst Fit

The application visually demonstrates how memory is allocated, deallocated, and fragmented over time.

🎯 Features
✅ Memory Allocation Algorithms
First Fit – Allocates the first suitable block
Best Fit – Allocates the smallest suitable block
Worst Fit – Allocates the largest available block
📊 Visualization
Graphical memory blocks (Free, Used, Fragmented)
Real-time memory usage bar
Internal fragmentation highlighted inside blocks
📈 Fragmentation Analysis
Internal Fragmentation (in KB and %)
External Fragmentation (in KB and %)
Largest Free Block
Number of Free Blocks
📋 Detailed Reports
Memory allocation table
Fragmentation analysis report
Process-wise internal fragmentation breakdown
🎛️ User Controls
Allocate memory to a process
Deallocate memory
Reset memory
Select allocation algorithm
🏗️ System Architecture
🔹 Core Classes
1. Block

Represents a memory block:

Start address
Size
Allocation status
Process name
Requested memory
2. MemoryManager

Handles:

Allocation logic
Deallocation
Fragmentation calculation
Block merging
3. MemoryVisualizer
Graphically displays memory blocks
Shows used, free, and fragmented regions
4. FragmentationMeter
Displays internal & external fragmentation percentages
5. MemoryFragmentationAnalyzer
Main GUI application
Integrates all components
⚙️ Technologies Used
Java
Java Swing (GUI)
AWT Graphics
Object-Oriented Programming (OOP)
🚀 How to Run
🔧 Prerequisites
Java JDK (8 or above)
Any IDE (IntelliJ, Eclipse, NetBeans) OR terminal
▶️ Steps

Copy the code into a file named:

MemoryFragmentationAnalyzer.java

Compile the program:

javac MemoryFragmentationAnalyzer.java

Run the application:

java MemoryFragmentationAnalyzer
🖥️ How to Use
Enter:
Process Name
Memory Size (KB)
Select allocation algorithm:
First Fit / Best Fit / Worst Fit
Click:
ALLOCATE → to assign memory
FREE → to deallocate memory
RESET → to clear all memory
📊 Output Explanation
🟢 Green Blocks
Free memory
🔴 Red Blocks
Allocated memory
🟡 Yellow Blocks
Internal fragmentation (wasted memory)
⚠️ Fragmentation Types
🔸 Internal Fragmentation
Unused space inside allocated blocks
Occurs when allocated memory > requested memory
🔸 External Fragmentation
Free memory split into small pieces
Total free memory is enough but not contiguous
📌 Example
Process	Requested	Allocated	Fragmentation
P1	100 KB	120 KB	20 KB
📈 Analysis Indicators
✅ Optimal → Low fragmentation
⚠️ Warning → Moderate fragmentation
❌ Critical → High fragmentation
🔮 Future Enhancements
Add Paging & Segmentation simulation
Support for memory compaction
Export reports (PDF/CSV)
Add animation for allocation steps
Web-based version using JavaScript