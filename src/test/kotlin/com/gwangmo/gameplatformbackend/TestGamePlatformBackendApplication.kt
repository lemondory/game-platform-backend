package com.gwangmo.gameplatformbackend

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
    fromApplication<GamePlatformBackendApplication>().with(TestcontainersConfiguration::class).run(*args)
}
