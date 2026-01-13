## JUnit 5 Testomat Reporter

This project is a JUnit 5 extension that allows you to send test execution results to the Testomat.io platform automatically during test runs.

#### The extension listens to JUnit test lifecycle events and reports:

```test run start and finish```  
```individual test results```  
```test statuses, errors, and stack traces```

### Requirements

Before using this extension, make sure the following requirements are met:

```Java 17 or higher```  
```Gradle```  
```A valid Testomat.io API key```

### Build

Build the executable JAR file using Gradle:

```./gradlew shadowJar```

After the build is complete, the JAR file will be available in:

```build/libs/```

### Installation

You can use the generated JAR in one of the following ways:

```Upload the JAR to your artifact repository (Artifactory, Nexus, etc.)```
```and add it as a dependency to your test project.```  
```Attach the JAR directly to your test project as a library dependency.```

### Configuration

In your test project, define the following environment variables:

```API_KEY         – Your Testomat.io API key```  
```TEST_RUN_NAME   – Name of the test run displayed in Testomat.io```

### Running Tests

Once the JAR is added and environment variables are set, run your tests

### The extension will automatically:

```create a test run in Testomat.io```
```report test results during execution```
```finalize the test run after completion```