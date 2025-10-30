package au.com.acme.wallets

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class WalletsApplication

fun main(args: Array<String>) {
	runApplication<WalletsApplication>(*args)
}
