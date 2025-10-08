package yandex.workshop.blog;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackages = "yandex.workshop.blog")
@PropertySource("classpath:application.properties")
public class BlogApplication {
	public static void main(String[] args){

	}


}
