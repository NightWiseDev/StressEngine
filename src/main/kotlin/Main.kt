package org.example


import kotlinx.coroutines.runBlocking

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() = runBlocking {
    val stressEngine = StressEngine()
    try {
        stressEngine.dos(200)
    } finally {
        stressEngine.client.engine.close()
    }
}