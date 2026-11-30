# Study Tracker
### Overview
A tool for tracking study time

## The Problem

I have difficulty keeping track of my study habits and how I spend my time. I wanted a way to record my study sessions and keep track of my habits over time. This project is an attempt to solve that problem.

## How It Works

Study Tracker is a command-line application that allows users to record and manage study sessions. Users interact 
with the program through commands to track time spent studying, organize sessions by subject, and review historical data.
![System diagram](docs/StudyTrackerSequenceDiagram.png)

## Tech Stack

- **Language:** Java 
- **Libraries:** Gradle, JUnit, picocli
- **External tools:** GraalVM

## Setup

Precompiled releases are available on the
[GitHub Releases page](https://github.com/BenS11/study-tracker/releases).

Download the appropriate executable for your operating system.

### Prerequisites
- Supported OS (Windows until further notice)
- That's it! No further requirements when running using the natively compiled executable

#### Alternative Options
- Instead of the exe, the user can compile and run the code - requires java 25  

##### Steps:
1. Download a java 25 distribution 
    - I recommend [Eclipse Temurin](https://adoptium.net/temurin/releases)
2. Clone the repo using `git clone https://github.com/BenS11/study-tracker.git`
    - or download and unzip the zip file from [GitHub](https://github.com/BenS11/study-tracker)
3. Using the command line, cd into the newly created directory: `cd study-tracker`
4. Use Gradle to compile and run 
   - Windows: `./gradlew.bat run --console=plain`
   - Mac/Linux: `./gradlew run --console=plain`
   - Note: --console=plain prevents Gradle's dynamic console output from mixing with program output



## Usage

All available commands are documented in [Commands.md](docs/Commands.md). You can also type help in the CLI to get started. The most commonly used commands are begin {subject} and end, at the beginning and end of the study session. The program does not need to run during this time, but you will need to run exit using exit to save.  

Usage Example: ![Usage.png](docs/Usage.png)


### Notes - Important!
- A directory called .study-tracker will be created in the user's home directory.
- Make sure to exit the application using the exit command, rather than force closing the program. I am working on implementing shutdown hooks, but to be safe and protect your data, use exit.
## Roadmap

- [x] CLI Interface
- [x] Data Storage
- [x] Statistical Analysis
- [x] Testing
- [x] Study Subject Tracking
- [ ] GUI Interface
- [ ] Homework Tracking
- [ ] Misc. fun features
## Author

Benjamin Simpson - [Github](https://github.com/BenS11)
