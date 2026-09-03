package com.example.adreco

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class AdrecoApplication

fun main(args: Array<String>) {
    runApplication<AdrecoApplication>(*args)
}
