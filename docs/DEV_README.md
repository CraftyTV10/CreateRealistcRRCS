# DEV DOCUMENTATION

## DEPENDENCIES

For those who don't understand the reason for every dependency:

- Neoforge(The best modloader)
- Create (This is a Create mod addon)
- JEI (Recipe book but if it was good)
- FootLib (The utility library used for almost everything)
  [FootLib source](https://github.com/Footdablit2310/FootLib)

## Building from Source

To compile the project, you need Java 21 and Gradle 9.2.1 or newer.

1. Install Java 21 and Gradle 9.2.1 or newer.
2. Open a terminal in the project root directory.
3. Generate the Gradle wrapper:
   `gradle wrapper`
4. On Linux, make the wrapper executable:
   `chmod +x gradlew`
5. Build the project:

   Linux:
   `./gradlew build`


   Windows:
   `.\gradlew.bat build`
6. The compiled jar can be found in `path_to_project/build/libs/` and it's respective checksums can be found in
   `path_to_project/build/libs/checksums/`.