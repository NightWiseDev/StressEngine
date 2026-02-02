package org.example

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.atomic.AtomicInteger

class StressEngine {
    val client = HttpClient(CIO) {
        install(HttpTimeout) {
            requestTimeoutMillis = 5000
        }
    }

    suspend fun dos(ddosCount : Int, maxConcurrent : Int = 50) = coroutineScope {
        val semaphore = Semaphore(maxConcurrent)
        val start = System.currentTimeMillis()
        val success = AtomicInteger(0)
        val errors  = AtomicInteger(0)
        val jobs = (1..ddosCount).map { num ->
            val number = num % 100 + 1
            launch {
                semaphore.withPermit {
                    val url = "https://jsonplaceholder.typicode.com/posts/$number"
                    val response = client.get(url)
                    println("Пингуем!: $response")
                    if (response.status.value in 200..299) {
                        success.incrementAndGet()
                    } else {
                        errors.incrementAndGet()
                    }
                }
            }
        }
        jobs.joinAll()
        val tookMs = System.currentTimeMillis() - start
        val tookSeconds = tookMs.toDouble() / 1000
        println("Успешных запросов   : ${success.get()}")
        println("Ошибочных запросов  : ${errors.get()}")
        println("Время выполнения    : %.2f сек".format(tookSeconds))
        println("Скорость            : %.1f запросов/сек".format(ddosCount / tookSeconds))
    }
}