package yandex.workshop.blog;

import org.apache.catalina.startup.Tomcat;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackages = "yandex.workshop.blog")
@PropertySource("classpath:application.properties")
public class BlogApplication {

	public static void main(String[] args) throws Exception{

		// start embedded Tomcat server
		Tomcat tomcat = new Tomcat();
		tomcat.setPort(8080);
		tomcat.getConnector(); // создаёт коннектор

		tomcat.addWebapp("", new java.io.File("src/main/webapp").getAbsolutePath());

		tomcat.start();
		tomcat.getServer().await();
	}


}
