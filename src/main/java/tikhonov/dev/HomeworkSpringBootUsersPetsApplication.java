package tikhonov.dev;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа приложения. Поднимает контекст Spring Boot и сканирует компоненты в пакете {@code tikhonov.dev}.
 */
@SpringBootApplication
public class HomeworkSpringBootUsersPetsApplication {

	/**
	 * Запускает приложение.
	 *
	 * @param args аргументы командной строки
	 */
	public static void main(String[] args) {
		SpringApplication.run(HomeworkSpringBootUsersPetsApplication.class, args);
	}

}
