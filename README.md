# javalin-jwtplugin

[![Maven Central](https://img.shields.io/maven-central/v/io.github.aisatriani/javalin-jwtplugin?label=Maven%20Central)](https://central.sonatype.com/artifact/io.github.aisatriani/javalin-jwtplugin)
[![License](https://img.shields.io/badge/License-MIT%20License-blue.svg)](LICENSE)

A lightweight JWT authentication plugin for [Javalin](https://javalin.io/) applications.

`javalin-jwtplugin` provides simple JWT integration for Javalin, including:

- JWT token generation
- JWT token verification
- Protected routes
- Role-based route protection
- Javalin context extensions for JWT operations

## Requirements

- Java
- Javalin **7.x.x or later**
- A secure JWT secret key

> **Note:** This library is designed for Javalin 7.x. The examples in this README use the Javalin 7 API.

## Installation

### Gradle Kotlin DSL

Add `javalin-jwtplugin` to your `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.aisatriani:javalin-jwtplugin:0.1.1")
}
```

Javalin is also required:

```kotlin
dependencies {
    implementation("io.javalin:javalin:7.2.3")
    implementation("io.github.aisatriani:javalin-jwtplugin:0.1.1")
}
```

### Maven

Add the following dependencies to your `pom.xml`:

```xml
<dependencies>

    <dependency>
        <groupId>io.javalin</groupId>
        <artifactId>javalin</artifactId>
        <version>7.2.3</version>
    </dependency>

    <dependency>
        <groupId>io.github.aisatriani</groupId>
        <artifactId>javalin-jwtplugin</artifactId>
        <version>0.1.1</version>
    </dependency>

</dependencies>
```

## Basic Usage

Register `JavalinJwtPlugin` when creating your Javalin application:

```java
Javalin app = Javalin.create(config -> {

    // Register JWT plugin
    config.registerPlugin(new JavalinJwtPlugin(jwtConfig -> {
        jwtConfig.secretKey =
            "secret-key-using-algorithm-hmac512-place-here";
    }));

    // Public route
    config.routes.get("/", ctx -> {
        ctx.result("welcome");
    });

    // Protected route
    config.routes.get(
        "/protected",
        ProtectedRoute::index,
        Role.AUTHENTICATED
    );
});
```

## Public Routes

A route without a `Role` definition is considered a **public route**.

```java
config.routes.get("/", ctx -> {
    ctx.result("welcome");
});
```

The JWT authentication check is not required for public routes.

## Protected Routes

To protect a route, specify a `Role`.

```java
config.routes.get(
    "/protected",
    ProtectedRoute::index,
    Role.AUTHENTICATED
);
```

When a role is specified, the plugin performs the authentication check before allowing access to the route.

## Generate JWT Token

The plugin provides a Javalin context extension for generating JWT tokens.

For example:

```java
String token = ctx
    .with(JavalinJwtPlugin.class)
    .generateToken(
        Map.of("email", req.email())
    );
```

You can include additional claims in the token:

```java
Map<String, Object> claims = Map.of(
    "email", req.email()
);

String token = ctx
    .with(JavalinJwtPlugin.class)
    .generateToken(claims);
```

The generated token can then be returned to the client:

```java
ctx.json(Map.of(
    "token", token
));
```

## Verify JWT Token

The plugin provides a context extension for verifying a JWT token:

```java
String token = ctx
    .with(JavalinJwtPlugin.class)
    .verify(token);
```

The token is verified using the configured secret key.

If the token cannot be verified, it should not be considered authenticated.

## Role-Based Access

Routes can define a role to indicate that authentication is required.

For example:

```java
config.routes.get(
    "/protected",
    ProtectedRoute::index,
    Role.AUTHENTICATED
);
```

Routes without a role are treated as public routes:

```java
config.routes.get("/", ctx -> {
    ctx.result("welcome");
});
```

This provides a simple way to separate public and authenticated endpoints.

## Complete Example

A complete Javalin application using `javalin-jwtplugin`:

```java
import io.javalin.Javalin;
import io.github.aisatriani.javalinjwtplugin.JavalinJwtPlugin;
import io.github.aisatriani.javalinjwtplugin.Role;

public class Application {

    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> {

            // Register JWT plugin
            config.registerPlugin(new JavalinJwtPlugin(jwtConfig -> {
                jwtConfig.secretKey =
                    "secret-key-using-algorithm-hmac512-place-here";
            }));

            // Public route
            config.routes.get("/", ctx -> {
                ctx.result("welcome");
            });

            // Protected route
            config.routes.get(
                "/protected",
                ctx -> {
                    ctx.result("You are authenticated");
                },
                Role.AUTHENTICATED
            );
        });

        app.start(7070);
    }
}
```


## Configuration

Configure the plugin when registering it:

```java
config.registerPlugin(new JavalinJwtPlugin(jwtConfig -> {
    jwtConfig.secretKey = "your-secret-key";
}));
```

### Secret Key

The `secretKey` is used to sign and verify JWT tokens.

Use a strong, randomly generated secret key in production.

**Do not hard-code production secrets in your source code.**

A better approach is to load the secret from an environment variable:

```java
config.registerPlugin(new JavalinJwtPlugin(jwtConfig -> {
    jwtConfig.secretKey = System.getenv("JWT_SECRET");
}));
```


## License

See the [LICENSE](LICENSE) file for license information.

## Repository

Source code and issue tracking:

[https://github.com/aisatriani/javalin-jwtplugin](https://github.com/aisatriani/javalin-jwtplugin)