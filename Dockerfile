FROM gradle:9.9.2-jdk17 AS builder

WORKDIR /home/gradle/app

COPY --chown=gradle:gradle app/src ./app/src
COPY --chown=gradle:gradle app/build.gradle ./app/
COPY --chown=gradle:gradle gradle ./gradle
COPY --chown=gradle:gradle settings.gradle .
COPY --chown=gradle:gradle gradle.properties .

RUN gradle installDist --no-daemon -Dhttps.protocols=TLSv1.2,TLSv1.3

FROM alpine/java:17-jre

COPY --from=builder /home/gradle/app/app/build/install/MnemosyneDB /app

WORKDIR /app/data

EXPOSE 5445

ENTRYPOINT [ "/app/bin/MnemosyneDB" ]
